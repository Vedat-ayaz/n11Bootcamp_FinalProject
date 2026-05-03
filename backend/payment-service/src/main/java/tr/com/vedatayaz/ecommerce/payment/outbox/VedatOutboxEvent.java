package tr.com.vedatayaz.ecommerce.payment.outbox;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.common.enums.OutboxStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Vedat: Transactional Outbox Pattern — order-service outbox kaydı.
 *
 * İş akışı:
 *   1. Domain event (ORDER_CREATED vb.) bu tabloya kaydedilir (sipariş ile AYNI TX'de).
 *   2. VedatOutboxPublisherJob her 5 saniyede PENDING kayıtları alır.
 *   3. RabbitMQ'ya başarıyla iletilirse status=PUBLISHED yapılır.
 *   4. Başarısız olursa retry_count artar; max_retries aşılırsa status=DEAD.
 */
@Entity
@Table(name = "outbox_events", indexes = {
        @Index(name = "idx_outbox_status_created", columnList = "status,created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatOutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, updatable = false,
            columnDefinition = "UUID DEFAULT gen_random_uuid()")
    private UUID eventId;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(name = "event_version", nullable = false, length = 8)
    @Builder.Default
    private String eventVersion = "v1";

    /** Hangi aggregate türü: "ORDER", "ORDER_ITEM" vb. */
    @Column(name = "aggregate_type", nullable = false, length = 64)
    private String aggregateType;

    /** Aggregate'in ID değeri (String olarak). */
    @Column(name = "aggregate_id", nullable = false, length = 64)
    private String aggregateId;

    @Column(name = "correlation_id", length = 64)
    private String correlationId;

    /** JSON-serialized VedatEventEnvelope payload. */
    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    @Builder.Default
    private OutboxStatus status = OutboxStatus.PENDING;

    @Column(name = "retry_count", nullable = false)
    @Builder.Default
    private short retryCount = 0;

    @Column(name = "max_retries", nullable = false)
    @Builder.Default
    private short maxRetries = 5;

    @Column(name = "error_message", length = 512)
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Publisher'ın pessimistic lock için kullandığı alan. */
    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "published_at")
    private Instant publishedAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
        if (eventId   == null) eventId   = UUID.randomUUID();
    }

    // ── Domain helpers ────────────────────────────────────────────────────────

    public void publishedOlarak() {
        this.status      = OutboxStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.lockedUntil = null;
    }

    public void basarisizOlarak(String hata) {
        this.retryCount++;
        this.errorMessage = hata != null && hata.length() > 512
                ? hata.substring(0, 512) : hata;
        if (this.retryCount >= this.maxRetries) {
            this.status = OutboxStatus.DEAD;
        } else {
            this.status = OutboxStatus.FAILED;
        }
        this.lockedUntil = null;
    }
}
