package tr.com.vedatayaz.ecommerce.copilot.collector;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Vedat: Jaeger HTTP API'den trace bilgisi çeker.
 * Jaeger UI port 16686, API /api/traces
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatJaegerTraceCollector {

    private final RestTemplate internalRestTemplate;
    private final VedatObservabilityProperties properties;

    public TraceDiagnostic collect(String correlationId, String timeRange) {
        if (correlationId == null || correlationId.isBlank()) return null;
        try {
            long nowMicros   = System.currentTimeMillis() * 1000;
            long rangeSec    = parseTimeRangeToSeconds(timeRange);
            long startMicros = nowMicros - rangeSec * 1_000_000L;

            String url = properties.getJaeger().getUrl()
                    + "/api/traces?tags={tag}&lookback=custom&start={start}&end={end}&limit=5&service=all";

            String tag = "{\"correlationId\":\"" + correlationId + "\"}";

            @SuppressWarnings("unchecked")
            Map<String, Object> response = internalRestTemplate.getForObject(
                    url, Map.class, tag, startMicros, nowMicros);

            return parseJaegerResponse(response);
        } catch (Exception e) {
            log.warn("Vedat: Jaeger trace sorgusu başarısız (correlationId={}): {}", correlationId, e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private TraceDiagnostic parseJaegerResponse(Map<String, Object> response) {
        if (response == null) return null;
        try {
            List<Map<String, Object>> data = (List<Map<String, Object>>) response.get("data");
            if (data == null || data.isEmpty()) return null;

            var trace = data.getFirst();
            String traceId = (String) trace.get("traceID");
            List<Map<String, Object>> spans = (List<Map<String, Object>>) trace.get("spans");

            List<SpanEntry> spanEntries = new ArrayList<>();
            long totalMs = 0;
            String slowestService = null;
            long slowestMs = 0;
            boolean hasError = false;
            String errorService = null;
            String errorMessage = null;

            if (spans != null) {
                for (var span : spans) {
                    long dur = ((Number) span.getOrDefault("duration", 0)).longValue() / 1000;
                    String opName = (String) span.get("operationName");
                    totalMs = Math.max(totalMs, dur);

                    // Extract service name from process
                    String service = extractServiceFromSpan(span, trace);
                    boolean spanError = hasSpanError(span);
                    String spanErrMsg = spanError ? extractErrorMsg(span) : null;

                    spanEntries.add(new SpanEntry(service, opName, dur, spanError, spanErrMsg));

                    if (dur > slowestMs) {
                        slowestMs = dur;
                        slowestService = service;
                    }
                    if (spanError && !hasError) {
                        hasError = true;
                        errorService = service;
                        errorMessage = spanErrMsg;
                    }
                }
            }

            return new TraceDiagnostic(traceId, totalMs, spanEntries,
                    slowestService, slowestMs, hasError, errorService, errorMessage);
        } catch (Exception e) {
            log.warn("Vedat: Jaeger parse hatası: {}", e.getMessage());
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private String extractServiceFromSpan(Map<String, Object> span, Map<String, Object> trace) {
        try {
            String processId = (String) span.get("processID");
            Map<String, Object> processes = (Map<String, Object>) trace.get("processes");
            if (processes != null && processId != null) {
                Map<String, Object> proc = (Map<String, Object>) processes.get(processId);
                if (proc != null) return (String) proc.get("serviceName");
            }
        } catch (Exception ignored) {}
        return "unknown";
    }

    @SuppressWarnings("unchecked")
    private boolean hasSpanError(Map<String, Object> span) {
        List<Map<String, Object>> tags = (List<Map<String, Object>>) span.get("tags");
        if (tags == null) return false;
        return tags.stream().anyMatch(t -> "error".equals(t.get("key")) && Boolean.TRUE.equals(t.get("value")));
    }

    @SuppressWarnings("unchecked")
    private String extractErrorMsg(Map<String, Object> span) {
        List<Map<String, Object>> logs = (List<Map<String, Object>>) span.get("logs");
        if (logs == null || logs.isEmpty()) return "Error span";
        try {
            List<Map<String, Object>> fields = (List<Map<String, Object>>) logs.getFirst().get("fields");
            if (fields == null) return "Error span";
            return fields.stream()
                    .filter(f -> "message".equals(f.get("key")) || "error.message".equals(f.get("key")))
                    .map(f -> (String) f.get("value"))
                    .findFirst().orElse("Error span");
        } catch (Exception e) {
            return "Error span";
        }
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
