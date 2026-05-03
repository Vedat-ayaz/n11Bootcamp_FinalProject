package tr.com.vedatayaz.ecommerce.product.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Vedat: Product-service veritabanı sağlık kontrolü.
 *
 * Basit bir ping sorgusu ile DB bağlantısını ve yanıt süresini ölçer.
 * Yüksek latency (>500ms) → DEGRADED uyarısı.
 */
@Slf4j
@Component("product-db")
@RequiredArgsConstructor
public class VedatProductDbHealthIndicator implements HealthIndicator {

    private static final long LATENCY_WARN_THRESHOLD_MS = 500;

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try {
            long start = System.currentTimeMillis();
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            long latency = System.currentTimeMillis() - start;

            if (result != null && result == 1) {
                Health.Builder builder = latency > LATENCY_WARN_THRESHOLD_MS
                        ? Health.unknown() // DEGRADED — yavaş ama çalışıyor
                        : Health.up();

                return builder
                        .withDetail("latencyMs", latency)
                        .withDetail("status", latency > LATENCY_WARN_THRESHOLD_MS ? "DEGRADED" : "OK")
                        .build();
            }
            return Health.down().withDetail("reason", "unexpected_query_result").build();

        } catch (Exception ex) {
            log.error("Vedat: Product DB health check FAILED — {}", ex.getMessage());
            return Health.down().withDetail("error", ex.getMessage()).build();
        }
    }
}
