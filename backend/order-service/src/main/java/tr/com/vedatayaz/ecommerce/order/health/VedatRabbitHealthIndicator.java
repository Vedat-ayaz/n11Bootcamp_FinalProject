package tr.com.vedatayaz.ecommerce.order.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Vedat: RabbitMQ bağlantı sağlık kontrolü.
 *
 * ConnectionFactory üzerinden bağlantı testi yapar.
 * Outbox publisher job'u için kritik → DOWN ise alert tetiklenir.
 */
@Slf4j
@Component("rabbitmq-custom")
@RequiredArgsConstructor
public class VedatRabbitHealthIndicator implements HealthIndicator {

    private final ConnectionFactory connectionFactory;

    @Override
    public Health health() {
        try {
            long start = System.currentTimeMillis();

            try (com.rabbitmq.client.Connection conn =
                         connectionFactory.createConnection().getDelegate()) {

                boolean open = conn.isOpen();
                long latency = System.currentTimeMillis() - start;

                if (open) {
                    return Health.up()
                            .withDetail("host", connectionFactory.getHost())
                            .withDetail("port", connectionFactory.getPort())
                            .withDetail("virtualHost", connectionFactory.getVirtualHost())
                            .withDetail("latencyMs", latency)
                            .build();
                }
                return Health.down().withDetail("reason", "connection_not_open").build();
            }
        } catch (Exception ex) {
            log.warn("Vedat: RabbitMQ health check FAILED — {}", ex.getMessage());
            return Health.down()
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
