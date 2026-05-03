package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: İade (refund) talebinin yasam dongusu.
 * REQUESTED → APPROVED → PROCESSING → COMPLETED
 *           ↘ REJECTED
 *                        ↘ FAILED
 */
public enum RefundStatus {

    /** Musteri iade talebinde bulundu. */
    REQUESTED,

    /** Admin/sistem tarafindan onaylandi, odeme iadesi basliyor. */
    APPROVED,

    /** Reddedildi. */
    REJECTED,

    /** Iyzico iade islemi devam ediyor. */
    PROCESSING,

    /** Iade basariyla tamamlandi, kullaniciya para dondu. */
    COMPLETED,

    /** Iyzico iade islemi basarisiz oldu, manuel mudahale gerekiyor. */
    FAILED
}
