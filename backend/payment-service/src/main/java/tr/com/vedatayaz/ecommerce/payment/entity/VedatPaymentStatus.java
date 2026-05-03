package tr.com.vedatayaz.ecommerce.payment.entity;

public enum VedatPaymentStatus {
    PENDING,
    WAITING_3DS,
    SUCCESS,
    FAILED,
    CANCELLED,
    REFUNDED,
    /** Vedat: Reconciliation max retry aşıldı, manuel inceleme gerekiyor. */
    MANUAL_REVIEW
}
