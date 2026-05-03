package tr.com.vedatayaz.ecommerce.notification.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * Vedat: SMTP Mail sunucu sağlık kontrolü.
 *
 * Session üzerinden bağlantı testi yapar.
 * Gerçek mail göndermez — sadece SMTP handshake kontrol eder.
 */
@Slf4j
@Component("mail")
@RequiredArgsConstructor
public class VedatMailHealthIndicator implements HealthIndicator {

    private final JavaMailSender mailSender;

    @Override
    public Health health() {
        try {
            long start = System.currentTimeMillis();

            // JavaMailSender bağlantısını test et
            // getSession() + testConnection() SMTP'ye bağlanır ama mail göndermez
            if (mailSender instanceof org.springframework.mail.javamail.JavaMailSenderImpl senderImpl) {
                senderImpl.testConnection();
                long latency = System.currentTimeMillis() - start;

                return Health.up()
                        .withDetail("host", senderImpl.getHost())
                        .withDetail("port", senderImpl.getPort())
                        .withDetail("latencyMs", latency)
                        .build();
            }

            // JavaMailSenderImpl değilse basit UP döndür
            return Health.up().withDetail("note", "non-standard-sender").build();

        } catch (Exception ex) {
            log.warn("Vedat: Mail health check FAILED — {}", ex.getMessage());
            return Health.down()
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
