package tr.com.vedatayaz.ecommerce.order.entity;

public enum VedatOrderStatus {
    PENDING_PAYMENT,
    PAYMENT_PROCESSING,
    PAYMENT_FAILED,
    CONFIRMED,
    PREPARING,
    SHIPPED,
    DELIVERED,
    CANCELLED,
    REFUNDED;

    public boolean odemeOnayiIcinGecerli() {
        return this == PENDING_PAYMENT || this == PAYMENT_PROCESSING;
    }

    public boolean iptalEdileblir() {
        return this == PENDING_PAYMENT || this == PAYMENT_PROCESSING || this == CONFIRMED || this == PREPARING;
    }

    public boolean tamamlandi() {
        return this == DELIVERED || this == CANCELLED || this == REFUNDED;
    }
}
