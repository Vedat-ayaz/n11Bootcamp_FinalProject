-- Vedat: kupon sistemi
CREATE TABLE coupons (
    id                 BIGSERIAL PRIMARY KEY,
    code               VARCHAR(40)  NOT NULL UNIQUE,
    discount_type      VARCHAR(20)  NOT NULL,
    discount_value     NUMERIC(12,2) NOT NULL CHECK (discount_value > 0),
    min_order_amount   NUMERIC(12,2) NOT NULL DEFAULT 0,
    usage_limit        INTEGER,
    used_count         INTEGER      NOT NULL DEFAULT 0,
    expires_at         TIMESTAMPTZ  NOT NULL,
    active             BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMPTZ
);

CREATE INDEX idx_coupons_code   ON coupons(code);
CREATE INDEX idx_coupons_active ON coupons(active, expires_at);

-- Demo kuponlar
INSERT INTO coupons (code, discount_type, discount_value, min_order_amount, usage_limit, expires_at) VALUES
    ('N11BOOTCAMP20', 'PERCENTAGE',   20.00,   500.00, 100, CURRENT_TIMESTAMP + INTERVAL '6 months'),
    ('VEDAT100',      'FIXED_AMOUNT', 100.00, 1000.00, 500, CURRENT_TIMESTAMP + INTERVAL '6 months'),
    ('HOSGELDIN10',   'PERCENTAGE',   10.00,   200.00, NULL, CURRENT_TIMESTAMP + INTERVAL '12 months');
