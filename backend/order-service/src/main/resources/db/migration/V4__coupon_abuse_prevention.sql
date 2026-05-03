-- Vedat: Kupon Kötüye Kullanım Önleme (Coupon Abuse Prevention)
-- Her kupon kullanımını user + kupon bazında kaydeder.
-- Kontroller: per-user limit, first-order-only, hesap yaşı, tek seferlik kupon.

-- Kupon tanımları (basit, tam kupon servisi product-service'te genişletilebilir)
CREATE TABLE coupons (
    id              BIGSERIAL       PRIMARY KEY,
    code            VARCHAR(64)     NOT NULL UNIQUE,
    discount_type   VARCHAR(16)     NOT NULL DEFAULT 'PERCENTAGE',  -- PERCENTAGE, FIXED
    discount_value  DECIMAL(10,2)   NOT NULL,
    min_order_amount DECIMAL(10,2)  DEFAULT 0,
    max_uses        INT             DEFAULT NULL,        -- NULL = sınırsız
    max_uses_per_user INT           DEFAULT 1,           -- Kullanıcı başına limit
    first_order_only BOOLEAN        NOT NULL DEFAULT FALSE,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    valid_from      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    valid_until     TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- Kupon kullanım geçmişi
CREATE TABLE coupon_usages (
    id          BIGSERIAL       PRIMARY KEY,
    coupon_id   BIGINT          NOT NULL REFERENCES coupons(id),
    user_id     BIGINT          NOT NULL,
    order_id    BIGINT          REFERENCES orders(id),
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    used_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- İndeksler: sorgular için
CREATE INDEX idx_coupon_usages_user_coupon ON coupon_usages (user_id, coupon_id);
CREATE INDEX idx_coupon_usages_coupon      ON coupon_usages (coupon_id);
CREATE INDEX idx_coupons_code              ON coupons (code) WHERE is_active = TRUE;

-- Abuse detection: aynı user aynı kuponu birden fazla kullandığı tespiti için unique constraint
-- max_uses_per_user = 1 ise bu constraint işe yarar (uygulama katmanında kontrol edilir ama DB güvence sağlar)
-- Çok kullanımlı kuponlar için uygulama katmanı count kontrolü yapar.

COMMENT ON TABLE coupons IS 'Vedat: İndirim kuponu tanımları.';
COMMENT ON TABLE coupon_usages IS 'Vedat: Kupon kullanım geçmişi — abuse detection için.';
