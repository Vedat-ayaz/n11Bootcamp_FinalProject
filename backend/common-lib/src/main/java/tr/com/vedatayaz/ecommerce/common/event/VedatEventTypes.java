package tr.com.vedatayaz.ecommerce.common.event;

/**
 * Vedat: RabbitMQ uzerinde dolasacak event tiplerinin merkezi listesi.
 * Magic string yerine sabit kullaniyoruz (clean code).
 */
public final class VedatEventTypes {

    public static final String USER_REGISTERED      = "vedat.user.registered";

    public static final String ORDER_CREATED        = "vedat.order.created";
    public static final String ORDER_CANCELLED      = "vedat.order.cancelled";

    public static final String PAYMENT_COMPLETED    = "vedat.payment.completed";
    public static final String PAYMENT_FAILED       = "vedat.payment.failed";

    public static final String STOCK_RESERVED       = "vedat.stock.reserved";
    public static final String STOCK_RELEASED       = "vedat.stock.released";
    public static final String LOW_STOCK            = "vedat.stock.low";

    public static final String EMAIL_NOTIFICATION   = "vedat.notification.email";
    public static final String SLACK_NOTIFICATION   = "vedat.notification.slack";

    // Order lifecycle
    public static final String ORDER_CONFIRMED      = "vedat.order.confirmed";

    // Payment reconciliation
    public static final String PAYMENT_RECONCILED   = "vedat.payment.reconciled";

    // Refund
    public static final String REFUND_REQUESTED     = "vedat.refund.requested";
    public static final String REFUND_APPROVED      = "vedat.refund.approved";
    public static final String REFUND_REJECTED      = "vedat.refund.rejected";
    public static final String REFUND_COMPLETED     = "vedat.refund.completed";

    // Return
    public static final String RETURN_REQUESTED     = "vedat.return.requested";
    public static final String RETURN_APPROVED      = "vedat.return.approved";

    // Seller Marketplace
    public static final String SELLER_APPROVED      = "vedat.seller.approved";

    // Commission
    public static final String COMMISSION_CALCULATED = "vedat.commission.calculated";

    private VedatEventTypes() {}
}
