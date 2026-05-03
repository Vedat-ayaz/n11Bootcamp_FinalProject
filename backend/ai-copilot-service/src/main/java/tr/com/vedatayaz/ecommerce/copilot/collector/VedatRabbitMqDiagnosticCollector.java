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
 * Vedat: RabbitMQ Management API üzerinden queue/DLQ bilgisi toplar.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatRabbitMqDiagnosticCollector {

    private final VedatObservabilityProperties properties;

    public RabbitMqDiagnostic collect() {
        try {
            var props = properties.getRabbitmq();
            String base = props.getManagementUrl();

            // RestTemplate with Basic Auth
            RestTemplate rt = new RestTemplate();
            rt.getInterceptors().add((req, body, exec) -> {
                String creds = props.getUsername() + ":" + props.getPassword();
                String encoded = java.util.Base64.getEncoder()
                        .encodeToString(creds.getBytes());
                req.getHeaders().set("Authorization", "Basic " + encoded);
                return exec.execute(req, body);
            });

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> queues = rt.getForObject(base + "/api/queues", List.class);

            List<QueueInfo> queueInfos = new ArrayList<>();
            List<DlqEntry>  dlqEntries = new ArrayList<>();

            if (queues != null) {
                for (var q : queues) {
                    String name     = (String) q.get("name");
                    Object msgCount = q.get("messages");
                    Object conCount = q.get("consumers");
                    String state    = (String) q.get("state");

                    queueInfos.add(new QueueInfo(
                            name,
                            msgCount instanceof Number n ? n.intValue() : 0,
                            conCount instanceof Number n ? n.intValue() : 0,
                            state != null ? state : "unknown"
                    ));

                    // DLQ naming convention: *.dead or *.dlq
                    if (name != null && (name.endsWith(".dead") || name.endsWith(".dlq") || name.contains("dead-letter"))) {
                        int deadCount = msgCount instanceof Number n ? n.intValue() : 0;
                        for (int i = 0; i < Math.min(deadCount, 5); i++) {
                            dlqEntries.add(new DlqEntry(name, "unknown", null, "unknown", null));
                        }
                    }
                }
            }

            return new RabbitMqDiagnostic(true, queueInfos, dlqEntries);

        } catch (Exception e) {
            log.warn("Vedat: RabbitMQ Management API erişilemedi: {}", e.getMessage());
            return new RabbitMqDiagnostic(false, List.of(), List.of());
        }
    }
}
