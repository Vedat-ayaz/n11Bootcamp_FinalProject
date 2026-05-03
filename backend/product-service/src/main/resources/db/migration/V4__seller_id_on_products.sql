-- Vedat: Ürünlere satıcı ID alanı ekleniyor (Seller Marketplace)
-- seller_id = NULL → platform ürünü (admin ekledi)
-- seller_id = X    → satıcı X'in ürünü

ALTER TABLE products
    ADD COLUMN seller_id BIGINT DEFAULT NULL;  -- user-service seller_profiles.user_id

CREATE INDEX idx_products_seller ON products (seller_id) WHERE seller_id IS NOT NULL;

COMMENT ON COLUMN products.seller_id IS
    'Vedat: Bu ürünü listeleyen satıcının user_id değeri. NULL → platform ürünü.';
