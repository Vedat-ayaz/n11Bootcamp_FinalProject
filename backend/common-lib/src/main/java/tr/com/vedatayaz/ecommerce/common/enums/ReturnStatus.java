package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Urun iadesi (return/geri gonderim) talebinin yasam dongusu.
 * REQUESTED → APPROVED → PRODUCT_RECEIVED → REFUNDED → CLOSED
 *           ↘ REJECTED
 */
public enum ReturnStatus {

    /** Musteri urun iade talebinde bulundu. */
    REQUESTED,

    /** Admin tarafindan onaylandi, kargo bekleniyor. */
    APPROVED,

    /** Reddedildi. */
    REJECTED,

    /** Urun depoya/satici tarafina ulasti. */
    PRODUCT_RECEIVED,

    /** Para iadesi tamamlandi. */
    REFUNDED,

    /** Surecin tamamlandi, kayit kapandi. */
    CLOSED
}
