-- Vedat: order_items tablosuna seller_id ve commission_rate kolonları eklendi.
-- VedatOrderItem entity ile schema uyumu sağlanıyor (ddl-auto: validate).
ALTER TABLE order_items
    ADD COLUMN IF NOT EXISTS seller_id       BIGINT,
    ADD COLUMN IF NOT EXISTS commission_rate NUMERIC(5, 2);

CREATE INDEX IF NOT EXISTS idx_order_items_seller ON order_items (seller_id);
