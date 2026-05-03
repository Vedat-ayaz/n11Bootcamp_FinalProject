package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Satıcı komisyon ödeme durumu.
 */
public enum CommissionStatus {

    /** Sipariş verildi, ödeme henüz onaylanmadı. */
    PENDING,

    /** Ödeme onaylandı, komisyon tutarı kesinleşti. */
    CONFIRMED,

    /** Komisyon satıcıya ödenecek havuza alındı. */
    READY_TO_PAY,

    /** Ödeme gerçekleştirildi. */
    PAID,

    /** İade nedeniyle iptal edildi. */
    CANCELLED
}
