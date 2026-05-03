package tr.com.vedatayaz.ecommerce.payment.health;

import com.iyzipay.Options;
import com.iyzipay.request.RetrievePaymentRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Vedat: Iyzico API sağlık kontrolü.
 *
 * GET /actuator/health → "iyzico" bileşeni dahil edilir.
 * Kontrol: Geçersiz conversationId ile retrieve isteği atar,
 * HTTP iletişimi başarılıysa "iyzico" UP döner.
 * (Gerçek istek gibi davranmadan bağlantı testi yapar.)
 */
@Slf4j
@Component("iyzico")
@RequiredArgsConstructor
public class VedatIyzicoHealthIndicator implements HealthIndicator {

    private final Options iyzicoOptions;

    @Override
    public Health health() {
        try {
            long start = System.currentTimeMillis();

            // Dummy retrieve isteği — Iyzico SDK HTTP bağlantısını test eder.
            // "3000" conversationId mevcut değil → errorCode döner ama bağlantı başarılı.
            RetrievePaymentRequest req = new RetrievePaymentRequest();
            req.setPaymentId("health-check-probe");
            req.setConversationId("vedat-health-" + System.currentTimeMillis());

            com.iyzipay.model.Payment payment =
                    com.iyzipay.model.Payment.retrieve(req, iyzicoOptions);

            long latency = System.currentTimeMillis() - start;

            // HTTP iletişimi başarılıysa (hata kodu olsa bile) → UP
            if (payment != null) {
                return Health.up()
                        .withDetail("latencyMs", latency)
                        .withDetail("baseUrl", iyzicoOptions.getBaseUrl())
                        .build();
            }
            return Health.down().withDetail("reason", "null_response").build();

        } catch (Exception ex) {
            log.warn("Vedat: Iyzico health check FAILED — {}", ex.getMessage());
            return Health.down()
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
