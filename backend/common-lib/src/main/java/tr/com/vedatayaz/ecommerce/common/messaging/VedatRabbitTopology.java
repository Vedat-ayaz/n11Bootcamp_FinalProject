package tr.com.vedatayaz.ecommerce.common.messaging;

/**
 * Vedat: tum servislerin ortak kullandigi RabbitMQ topology sabitleri.
 * Topic exchange + routing key bazli yayilim modeli.
 */
public final class VedatRabbitTopology {

    public static final String EXCHANGE_EVENTS = "vedat.ecommerce.events";

    // Notification servisinin dinleyecegi queue'lar
    public static final String QUEUE_NOTIFICATION_EMAIL = "vedat.notification.email.q";
    public static final String QUEUE_NOTIFICATION_SLACK = "vedat.notification.slack.q";

    // Inventory servisinin dinleyecegi queue (rezervasyon iptal vb.)
    public static final String QUEUE_INVENTORY_PAYMENT  = "vedat.inventory.payment.q";

    // Order servisinin outbox publisher'i icin
    public static final String QUEUE_ORDER_OUTBOX         = "vedat.order.outbox.q";

    // Payment servisinin outbox publisher'i icin
    public static final String QUEUE_PAYMENT_OUTBOX       = "vedat.payment.outbox.q";

    // Refund event'lerini dinleyen queue'lar
    public static final String QUEUE_REFUND_PAYMENT       = "vedat.refund.payment.q";
    public static final String QUEUE_REFUND_NOTIFICATION  = "vedat.refund.notification.q";

    // Return event'lerini dinleyen queue'lar
    public static final String QUEUE_RETURN_NOTIFICATION  = "vedat.return.notification.q";

    // Seller event queue'lar
    public static final String QUEUE_SELLER_NOTIFICATION  = "vedat.seller.notification.q";

    // Commission event queue
    public static final String QUEUE_COMMISSION_ORDER     = "vedat.commission.order.q";

    // DLQ (Dead Letter Queue) - hepsi buraya duser
    public static final String QUEUE_DLQ                  = "vedat.dlq";
    public static final String EXCHANGE_DLQ               = "vedat.dlx";

    // Routing key'ler — mevcut
    public static final String RK_ORDER_CREATED       = "vedat.order.created";
    public static final String RK_ORDER_CANCELLED     = "vedat.order.cancelled";
    public static final String RK_PAYMENT_COMPLETED   = "vedat.payment.completed";
    public static final String RK_PAYMENT_FAILED      = "vedat.payment.failed";
    public static final String RK_STOCK_LOW           = "vedat.stock.low";
    public static final String RK_USER_REGISTERED     = "vedat.user.registered";

    // Routing key'ler — yeni
    public static final String RK_ORDER_CONFIRMED     = "vedat.order.confirmed";
    public static final String RK_PAYMENT_RECONCILED  = "vedat.payment.reconciled";
    public static final String RK_REFUND_REQUESTED    = "vedat.refund.requested";
    public static final String RK_REFUND_APPROVED     = "vedat.refund.approved";
    public static final String RK_REFUND_REJECTED     = "vedat.refund.rejected";
    public static final String RK_REFUND_COMPLETED    = "vedat.refund.completed";
    public static final String RK_RETURN_REQUESTED    = "vedat.return.requested";
    public static final String RK_RETURN_APPROVED     = "vedat.return.approved";
    public static final String RK_SELLER_APPROVED     = "vedat.seller.approved";
    public static final String RK_COMMISSION_CALCULATED = "vedat.commission.calculated";

    private VedatRabbitTopology() {}
}
