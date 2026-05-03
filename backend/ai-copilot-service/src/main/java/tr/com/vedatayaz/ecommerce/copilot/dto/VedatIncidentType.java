package tr.com.vedatayaz.ecommerce.copilot.dto;

public enum VedatIncidentType {
    PAYMENT_NOT_CONFIRMED,
    ORDER_STUCK,
    STOCK_RESERVATION_PROBLEM,
    NOTIFICATION_NOT_SENT,
    RABBITMQ_EVENT_FAILED,
    SLOW_CHECKOUT
}
