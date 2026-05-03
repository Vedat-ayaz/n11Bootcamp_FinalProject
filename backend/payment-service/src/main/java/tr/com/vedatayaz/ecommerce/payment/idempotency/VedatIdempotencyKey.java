package tr.com.vedatayaz.ecommerce.payment.idempotency;

import jakarta.persistence.*;
import lombok.*;
import tr.com.vedatayaz.ecommerce.common.enums.IdempotencyStatus;

import java.time.Instant;

/**
 * Vedat: Idempotency Key entity.
 * X-Idempotency-Key header ile gelen her unique key burada saklanır.
 * PROCESSING → COMPLETED / FAILED
 *
 * Kullanım:
 *   1. İstek gelir, key yoksa PROCESSING ile kaydedilir.
 *   2. İşlem tamamlanınca response_body cache'lenir → COMPLETED.
 *   3. Aynı key tekrar gelirse → cache'deki response döner.
 *   4. PROCESSING devam ediyorsa → 409 Conflict döner.
 */
@Entity
@Table(name = "idempotency_keys", indexes = {
        @Index(name = "idx_idempotency_expires", columnList = "expires_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatIdempotencyKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 128)
    private String idempotencyKey;

    @Column(name = "request_path", nullable = false, length = 256)
    private String requestPath;

    @Column(name = "request_method", nullable = false, length = 10)
    private String requestMethod;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    @Builder.Default
    private IdempotencyStatus status = IdempotencyStatus.PROCESSING;

    @Column(name = "response_status")
    private Integer responseStatus;

    @Column(name = "response_body", columnDefinition = "TEXT")
    private String responseBody;

    @Column(name = "error_message", length = 512)
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
        if (expiresAt  == null) expiresAt  = Instant.now().plusSeconds(24 * 3600);
    }

    public boolean suresiGectiMi() {
        return expiresAt.isBefore(Instant.now());
    }

    public boolean tamamlandiMi() {
        return status == IdempotencyStatus.COMPLETED;
    }

    public boolean islemDevamEdiyorMu() {
        return status == IdempotencyStatus.PROCESSING;
    }
}
