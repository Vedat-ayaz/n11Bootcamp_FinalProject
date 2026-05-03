package tr.com.vedatayaz.ecommerce.common.enums;

/**
 * Vedat: Uygulama genelinde kullanılan feature flag anahtarları.
 * Redis'te "feature:flag:{name()}" key ile saklanır.
 * Değer "true" veya "false" string olarak tutulur.
 */
public enum VedatFeatureFlag {

    /** Tüm yeni siparişleri durdurur (maintenance/incident). */
    ORDER_CREATION_ENABLED,

    /** Ödeme endpoint'lerini açar/kapatır. */
    PAYMENT_ENABLED,

    /** Yeni kullanıcı kaydını açar/kapatır. */
    USER_REGISTRATION_ENABLED,

    /** Sepet işlemlerini açar/kapatır. */
    CART_ENABLED,

    /** Ürün listelemeyi açar/kapatır. */
    PRODUCT_LISTING_ENABLED,

    /** Genel bakım modu — tüm servisleri 503 döndürür. */
    MAINTENANCE_MODE,

    /** Satıcı başvurularını açar/kapatır. */
    SELLER_REGISTRATION_ENABLED,

    /** İndirim kupon kullanımını açar/kapatır. */
    COUPON_USAGE_ENABLED,

    /** Bildirim gönderimini açar/kapatır. */
    NOTIFICATION_ENABLED,

    /** A/B test: Yeni ödeme akışını etkinleştirir. */
    NEW_CHECKOUT_FLOW_ENABLED
}
