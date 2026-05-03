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
 * Vedat: Eureka ve Actuator üzerinden servis health bilgisi toplar.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatServiceHealthCollector {

    private final RestTemplate internalRestTemplate;
    private final VedatObservabilityProperties properties;

    private static final List<String> CRITICAL_SERVICES = List.of(
            "ORDER-SERVICE", "PAYMENT-SERVICE", "INVENTORY-SERVICE",
            "NOTIFICATION-SERVICE", "API-GATEWAY"
    );

    public ServiceHealthSnapshot collect() {
        List<ServiceStatus> statuses = new ArrayList<>();

        try {
            String eurekaUrl = properties.getEureka().getUrl() + "/eureka/apps";
            @SuppressWarnings("unchecked")
            Map<String, Object> response = internalRestTemplate.getForObject(eurekaUrl, Map.class);
            statuses.addAll(parseEurekaApps(response));
        } catch (Exception e) {
            log.warn("Vedat: Eureka sorgusu başarısız: {}", e.getMessage());
            statuses.add(new ServiceStatus("eureka", "UNKNOWN", "Erişilemiyor: " + e.getMessage()));
        }

        // Also add RabbitMQ health
        statuses.add(checkRabbitMq());

        return new ServiceHealthSnapshot(statuses);
    }

    @SuppressWarnings("unchecked")
    private List<ServiceStatus> parseEurekaApps(Map<String, Object> response) {
        List<ServiceStatus> result = new ArrayList<>();
        if (response == null) return result;
        try {
            Map<String, Object> apps = (Map<String, Object>) response.get("applications");
            List<Map<String, Object>> appList = (List<Map<String, Object>>) apps.get("application");
            if (appList == null) return result;

            for (var app : appList) {
                String name     = (String) app.get("name");
                Object instances = app.get("instance");

                boolean anyUp = false;
                if (instances instanceof List<?> list) {
                    anyUp = list.stream().anyMatch(i -> {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> inst = (Map<String, Object>) i;
                        return "UP".equals(inst.get("status"));
                    });
                } else if (instances instanceof Map<?,?> inst) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> i = (Map<String, Object>) inst;
                    anyUp = "UP".equals(i.get("status"));
                }
                result.add(new ServiceStatus(name.toLowerCase(), anyUp ? "UP" : "DOWN", null));
            }
        } catch (Exception e) {
            log.warn("Vedat: Eureka parse hatası: {}", e.getMessage());
        }
        return result;
    }

    private ServiceStatus checkRabbitMq() {
        try {
            var props = properties.getRabbitmq();
            RestTemplate rt = new RestTemplate();
            rt.getInterceptors().add((req, body, exec) -> {
                String creds = props.getUsername() + ":" + props.getPassword();
                req.getHeaders().set("Authorization", "Basic " +
                        java.util.Base64.getEncoder().encodeToString(creds.getBytes()));
                return exec.execute(req, body);
            });
            rt.getForObject(props.getManagementUrl() + "/api/overview", Map.class);
            return new ServiceStatus("rabbitmq", "UP", null);
        } catch (Exception e) {
            return new ServiceStatus("rabbitmq", "DOWN", "Management API erişilemiyor");
        }
    }
}
