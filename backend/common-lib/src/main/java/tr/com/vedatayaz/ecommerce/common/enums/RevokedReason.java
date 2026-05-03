package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Refresh token'in neden iptal edildigini izler.
 * Refresh Token Rotation + Reuse Detection icin kritik.
 */
public enum RevokedReason {

    /** Kullanici logout yapti. */
    LOGOUT,

    /** Normal rotasyon - yeni token uretildi, eski invalidate edildi. */
    ROTATED,

    /** Ayni refresh token ikinci kez kullanilmaya calisildi → tum family iptal. */
    REUSE_DETECTED,

    /** Token suresi doldu. */
    EXPIRED,

    /** Admin kullanicinin tum oturumlarini sonlandirdi. */
    ADMIN_REVOKED
}
