package tr.com.vedatayaz.ecommerce.notification.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Vedat: Slack Webhook sağlık kontrolü.
 *
 * Webhook URL'e GET isteği atar (POST değil — yanlışlıkla bildirim gitmez).
 * Slack webhook URL'leri HEAD/GET'e 405 ya da redirect döner → bağlantı testi için yeterli.
 *
 * vedat.slack.webhook-url boşsa → UNKNOWN döner (optional).
 */
@Slf4j
@Component("slack")
public class VedatSlackHealthIndicator implements HealthIndicator {

    @Value("${vedat.slack.webhook-url:}")
    private String webhookUrl;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    @Override
    public Health health() {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return Health.unknown()
                    .withDetail("note", "Slack webhook URL tanımlı değil")
                    .build();
        }

        try {
            long start = System.currentTimeMillis();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(webhookUrl))
                    .method("HEAD", HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(3))
                    .build();

            HttpResponse<Void> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.discarding());

            long latency = System.currentTimeMillis() - start;
            int status = response.statusCode();

            // 405 (Method Not Allowed) → URL mevcut, webhook geçerli
            // 200 veya 3xx → de UP
            if (status == 200 || status == 405 || (status >= 300 && status < 400)) {
                return Health.up()
                        .withDetail("httpStatus", status)
                        .withDetail("latencyMs", latency)
                        .build();
            }

            return Health.down()
                    .withDetail("httpStatus", status)
                    .build();

        } catch (Exception ex) {
            log.warn("Vedat: Slack health check FAILED — {}", ex.getMessage());
            return Health.down()
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
