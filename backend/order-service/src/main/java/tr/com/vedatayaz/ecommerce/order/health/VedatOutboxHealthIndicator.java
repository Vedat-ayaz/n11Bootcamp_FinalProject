package tr.com.vedatayaz.ecommerce.order.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Vedat: Outbox sağlık kontrolü.
 *
 * DEAD/FAILED durumundaki mesaj sayısını izler.
 * - 0 DEAD, FAILED < 10     → UP
 * - FAILED >= 10 veya DEAD > 0 → DOWN (alert)
 *
 * Bu gösterge outbox publisher job'unun sağlıklı çalışıp çalışmadığını gösterir.
 */
@Slf4j
@Component("outbox")
@RequiredArgsConstructor
public class VedatOutboxHealthIndicator implements HealthIndicator {

    private static final int MAX_FAILED_THRESHOLD = 10;

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Health health() {
        try {
            Integer deadCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM outbox_events WHERE status = 'DEAD'", Integer.class);
            Integer failedCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM outbox_events WHERE status = 'FAILED'", Integer.class);
            Integer pendingCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM outbox_events WHERE status = 'PENDING'", Integer.class);

            deadCount   = deadCount   != null ? deadCount   : 0;
            failedCount = failedCount != null ? failedCount : 0;
            pendingCount = pendingCount != null ? pendingCount : 0;

            if (deadCount > 0 || failedCount >= MAX_FAILED_THRESHOLD) {
                log.warn("Vedat: Outbox health DOWN — dead={}, failed={}", deadCount, failedCount);
                return Health.down()
                        .withDetail("dead", deadCount)
                        .withDetail("failed", failedCount)
                        .withDetail("pending", pendingCount)
                        .build();
            }

            return Health.up()
                    .withDetail("dead", deadCount)
                    .withDetail("failed", failedCount)
                    .withDetail("pending", pendingCount)
                    .build();

        } catch (Exception ex) {
            log.error("Vedat: Outbox health check FAILED — {}", ex.getMessage());
            return Health.down().withDetail("error", ex.getMessage()).build();
        }
    }
}
