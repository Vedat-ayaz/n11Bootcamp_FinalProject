package tr.com.vedatayaz.ecommerce.copilot.collector;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Vedat: Observability sistemi URL konfigürasyonları.
 */
@Data
@ConfigurationProperties(prefix = "vedat.diagnostic")
public class VedatObservabilityProperties {

    private LokiProperties loki = new LokiProperties();
    private JaegerProperties jaeger = new JaegerProperties();
    private RabbitMqProperties rabbitmq = new RabbitMqProperties();
    private EurekaProperties eureka = new EurekaProperties();

    @Data
    public static class LokiProperties {
        private String url = "http://localhost:3100";
    }

    @Data
    public static class JaegerProperties {
        private String url = "http://localhost:16686";
    }

    @Data
    public static class RabbitMqProperties {
        private String managementUrl = "http://localhost:15672";
        private String username = "vedat";
        private String password = "vedat123";
    }

    @Data
    public static class EurekaProperties {
        private String url = "http://localhost:8761";
    }
}
