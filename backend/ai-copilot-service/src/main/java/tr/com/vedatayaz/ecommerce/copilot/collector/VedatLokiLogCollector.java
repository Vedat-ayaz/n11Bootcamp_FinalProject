package tr.com.vedatayaz.ecommerce.copilot.collector;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Vedat: Loki HTTP API'yi sorgulayarak correlation ID'ye göre log toplar.
 * Loki LogQL: {app="order-service"} |= "correlationId=abc123"
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatLokiLogCollector {

    private final RestTemplate internalRestTemplate;
    private final VedatObservabilityProperties properties;

    public List<LogEntry> collectByCorrelationId(String correlationId, String timeRange) {
        if (correlationId == null || correlationId.isBlank()) {
            return List.of();
        }
        try {
            long now   = Instant.now().getEpochSecond();
            long start = now - parseTimeRangeToSeconds(timeRange);

            String query = "{job=~\".+\"} |= `" + correlationId + "`";
            String url   = properties.getLoki().getUrl()
                    + "/loki/api/v1/query_range?query={query}&start={start}&end={end}&limit=50&direction=forward";

            @SuppressWarnings("unchecked")
            Map<String, Object> response = internalRestTemplate.getForObject(
                    url, Map.class, query, start + "000000000", now + "000000000");

            return parseLokiResponse(response);
        } catch (Exception e) {
            log.warn("Vedat: Loki sorgusu başarısız (correlationId={}): {}", correlationId, e.getMessage());
            return List.of();
        }
    }

    @SuppressWarnings("unchecked")
    private List<LogEntry> parseLokiResponse(Map<String, Object> response) {
        List<LogEntry> result = new ArrayList<>();
        if (response == null) return result;

        try {
            Map<String, Object> data    = (Map<String, Object>) response.get("data");
            List<Map<String, Object>> streams = (List<Map<String, Object>>) data.get("result");

            for (var stream : streams) {
                Map<String, String> labels = (Map<String, String>) stream.get("stream");
                String serviceName = labels.getOrDefault("app", labels.getOrDefault("service_name", "unknown"));
                List<List<String>> values  = (List<List<String>>) stream.get("values");

                for (var pair : values) {
                    String ts  = pair.get(0);
                    String msg = VedatSensitiveMasker.mask(pair.get(1));
                    String level = extractLevel(msg);

                    result.add(new LogEntry(
                            serviceName,
                            level,
                            Instant.ofEpochSecond(Long.parseLong(ts.substring(0, 10))),
                            msg,
                            null
                    ));
                }
            }
        } catch (Exception e) {
            log.warn("Vedat: Loki parse hatası: {}", e.getMessage());
        }
        return result;
    }

    private String extractLevel(String msg) {
        String upper = msg.toUpperCase();
        if (upper.contains("ERROR"))   return "ERROR";
        if (upper.contains("WARN"))    return "WARN";
        if (upper.contains("DEBUG"))   return "DEBUG";
        return "INFO";
    }

    private long parseTimeRangeToSeconds(String range) {
        if (range == null) return 3600;
        return switch (range.toLowerCase()) {
            case "15m" -> 900;
            case "30m" -> 1800;
            case "1h"  -> 3600;
            case "3h"  -> 10800;
            case "24h" -> 86400;
            default    -> 3600;
        };
    }
}
