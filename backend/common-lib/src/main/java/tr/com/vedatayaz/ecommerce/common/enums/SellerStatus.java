package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Seller Marketplace - satici hesabinin durumu.
 * PENDING_APPROVAL → ACTIVE
 *                ↘ REJECTED
 * ACTIVE → SUSPENDED
 */
public enum SellerStatus {

    /** Basvuru yapildi, admin onayı bekleniyor. */
    PENDING_APPROVAL,

    /** Onaylandi, aktif satici. */
    ACTIVE,

    /** Askiya alindi (kural ihlali, eksik belge vb). */
    SUSPENDED,

    /** Basvuru reddedildi. */
    REJECTED
}
