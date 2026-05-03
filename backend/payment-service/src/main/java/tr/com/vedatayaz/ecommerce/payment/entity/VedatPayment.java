package tr.com.vedatayaz.ecommerce.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false)
    private String orderNumber;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "TRY";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VedatPaymentStatus status = VedatPaymentStatus.PENDING;

    @Column(nullable = false)
    @Builder.Default
    private String provider = "IYZICO";

    @Column(name = "iyzico_payment_id")
    private String iyzicoPaymentId;

    @Column(name = "iyzico_token")
    private String iyzicoToken;

    @Column(name = "iyzico_conversation_id")
    private String iyzicoConversationId;

    @Column(name = "iyzico_error_code")
    private String iyzicoErrorCode;

    @Column(name = "iyzico_error_message")
    private String iyzicoErrorMessage;

    @Column(name = "callback_token", unique = true)
    private String callbackToken;

    @Column(name = "failure_reason")
    private String failureReason;

    /** Iyzico 3DS HTML formu — callback öncesi render edilir. */
    @Column(name = "html_content", columnDefinition = "TEXT")
    private String htmlContent;

    // ---- Reconciliation alanları (V3) ----

    @Column(name = "reconciliation_attempt_count")
    @Builder.Default
    private short reconciliationAttemptCount = 0;

    @Column(name = "next_reconciliation_at")
    private Instant nextReconciliationAt;

    @Column(name = "last_reconciliation_error", length = 512)
    private String lastReconciliationError;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public boolean basarili() {
        return status == VedatPaymentStatus.SUCCESS;
    }

    public boolean basarisiz() {
        return status == VedatPaymentStatus.FAILED || status == VedatPaymentStatus.CANCELLED;
    }
}
