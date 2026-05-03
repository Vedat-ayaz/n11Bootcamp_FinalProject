-- Vedat: Satıcı profili tablosu (Seller Marketplace)
-- Bir kullanıcı satıcı başvurusunda bulunabilir.
-- Admin onayı: PENDING_APPROVAL → ACTIVE

CREATE TABLE seller_profiles (
    id                  BIGSERIAL       PRIMARY KEY,
    user_id             BIGINT          NOT NULL UNIQUE,        -- users tablosuna FK (mantıksal)
    store_name          VARCHAR(128)    NOT NULL,
    store_slug          VARCHAR(128)    NOT NULL UNIQUE,        -- URL-friendly unique isim
    description         TEXT,
    logo_url            VARCHAR(512),
    contact_email       VARCHAR(256)    NOT NULL,
    contact_phone       VARCHAR(32),
    tax_number          VARCHAR(64)     UNIQUE,                 -- Vergi kimlik numarası
    iban                VARCHAR(34),                            -- Ödeme için IBAN
    status              VARCHAR(32)     NOT NULL DEFAULT 'PENDING_APPROVAL',  -- SellerStatus
    commission_rate     DECIMAL(5,2)    NOT NULL DEFAULT 10.00, -- % komisyon oranı
    rejection_reason    VARCHAR(512),
    approved_at         TIMESTAMP WITH TIME ZONE,
    suspended_at        TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_seller_user     ON seller_profiles (user_id);
CREATE INDEX idx_seller_status   ON seller_profiles (status);
CREATE INDEX idx_seller_slug     ON seller_profiles (store_slug);

COMMENT ON TABLE seller_profiles IS
    'Vedat: Satıcı marketplace profilleri. Admin onayı gerektirir.';
