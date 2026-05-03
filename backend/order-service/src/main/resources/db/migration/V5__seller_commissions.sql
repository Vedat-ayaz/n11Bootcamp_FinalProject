-- Vedat: Satıcı komisyon tablosu
-- Her sipariş kalemi için satıcı bazında komisyon hesaplanır.
-- Komisyon tutarı = order_item.total_price * commission_rate / 100
-- Satıcı kazancı = order_item.total_price - commission_amount

CREATE TABLE seller_commissions (
    id                  BIGSERIAL       PRIMARY KEY,
    order_id            BIGINT          NOT NULL REFERENCES orders(id),
    order_item_id       BIGINT          NOT NULL,               -- order_items.id (mantıksal FK)
    seller_id           BIGINT          NOT NULL,               -- user-service seller user_id
    product_id          BIGINT          NOT NULL,
    item_total          DECIMAL(12,2)   NOT NULL,               -- Sipariş kaleminin toplam tutarı
    commission_rate     DECIMAL(5,2)    NOT NULL,               -- Uygulanan komisyon oranı (%)
    commission_amount   DECIMAL(12,2)   NOT NULL,               -- Komisyon tutarı
    seller_earning      DECIMAL(12,2)   NOT NULL,               -- Satıcı kazancı
    status              VARCHAR(32)     NOT NULL DEFAULT 'PENDING',  -- CommissionStatus
    paid_at             TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_commissions_seller  ON seller_commissions (seller_id);
CREATE INDEX idx_commissions_order   ON seller_commissions (order_id);
CREATE INDEX idx_commissions_status  ON seller_commissions (status);

COMMENT ON TABLE seller_commissions IS
    'Vedat: Sipariş başına satıcı komisyon kayıtları.';
