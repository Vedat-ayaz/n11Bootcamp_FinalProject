package tr.com.vedatayaz.ecommerce.inventory.outbox;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.com.vedatayaz.ecommerce.common.enums.OutboxStatus;

import java.time.Instant;
import java.util.List;

public interface VedatOutboxEventRepository extends JpaRepository<VedatOutboxEvent, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT e FROM VedatOutboxEvent e
           WHERE e.status IN ('PENDING', 'FAILED')
             AND (e.lockedUntil IS NULL OR e.lockedUntil <= :now)
           ORDER BY e.createdAt ASC
           """)
    List<VedatOutboxEvent> lockBekleyenleriGetir(@Param("now") Instant now, org.springframework.data.domain.Pageable pageable);

    List<VedatOutboxEvent> findByStatus(OutboxStatus status);

    List<VedatOutboxEvent> findByCorrelationId(String correlationId);
}
