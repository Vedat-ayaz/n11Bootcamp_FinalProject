package tr.com.vedatayaz.ecommerce.order.refund;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import tr.com.vedatayaz.ecommerce.common.enums.RefundStatus;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: Para iadesi talebi entity.
 * Kullanıcı DELIVERED siparişi için iade talep eder.
 * payment-service bu domain event'i alarak Iyzico iade API'sini çağırır.
 */
@Entity
@Table(name = "refunds", indexes = {
        @Index(name = "idx_refunds_order_id", columnList = "order_id"),
        @Index(name = "idx_refunds_user_id",  columnList = "user_id"),
        @Index(name = "idx_refunds_status",   columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatRefund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private VedatOrder order;

    @Column(name = "order_number", nullable = false, length = 30)
    private String orderNumber;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Iyzico ödeme ID'si — payment-service'den alınır (ileride Feign call ile). */
    @Column(name = "iyzico_payment_id", length = 128)
    private String iyzicoPaymentId;

    @Column(name = "refund_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "TRY";

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private RefundStatus status = RefundStatus.REQUESTED;

    @Column(name = "reason", nullable = false, length = 128)
    private String reason;

    @Column(name = "description", length = 512)
    private String description;

    /** Iyzico'dan dönen iade işlem ID'si. */
    @Column(name = "iyzico_refund_id", length = 128)
    private String iyzicoRefundId;

    @Column(name = "rejection_reason", length = 256)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "processed_by", length = 128)
    private String processedBy;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

    // ── Domain helpers ────────────────────────────────────────────────────────

    public boolean onaylanabilirMi() {
        return status == RefundStatus.REQUESTED;
    }

    public boolean reddedilebilirMi() {
        return status == RefundStatus.REQUESTED;
    }

    public boolean tamamlanmisMi() {
        return status == RefundStatus.COMPLETED || status == RefundStatus.REJECTED;
    }
}
