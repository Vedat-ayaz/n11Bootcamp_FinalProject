package tr.com.vedatayaz.ecommerce.payment.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.enums.OutboxStatus;

import java.time.Instant;
import java.util.List;

public interface VedatOutboxEventRepository extends JpaRepository<VedatOutboxEvent, Long> {

    /**
     * Vedat: Publisher job'u için — PENDING ve FAILED kayıtları al (max_retries aşılmamış).
     * locked_until null veya geçmiş olan kayıtları getir (başka node kilitlememis).
     */
    @Query("""
           SELECT o FROM VedatOutboxEvent o
           WHERE o.status IN ('PENDING', 'FAILED')
             AND o.retryCount < o.maxRetries
             AND (o.lockedUntil IS NULL OR o.lockedUntil < :now)
           ORDER BY o.createdAt ASC
           LIMIT :limit
           """)
    List<VedatOutboxEvent> yayinlanacaklariGetir(@Param("now") Instant now,
                                                  @Param("limit") int limit);

    /**
     * Vedat: Temizleme job'u — eski PUBLISHED kayıtları sil (disk temizliği).
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM VedatOutboxEvent o WHERE o.status = 'PUBLISHED' AND o.publishedAt < :before")
    int eskiYayinlananlariSil(@Param("before") Instant before);

    /** Monitoring endpoint için durum dağılımı. */
    long countByStatus(OutboxStatus status);

    List<VedatOutboxEvent> findByCorrelationId(String correlationId);
}
