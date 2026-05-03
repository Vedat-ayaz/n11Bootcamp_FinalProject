-- Vedat: Performance Optimization Indexes

-- Kategori bazlı listeleme ve filtreleme için
CREATE INDEX IF NOT EXISTS idx_products_category_active ON products(category_id, is_active);

-- Marka bazlı filtreleme için
CREATE INDEX IF NOT EXISTS idx_products_brand ON products(brand);

-- Fiyat aralığı sorguları için
CREATE INDEX IF NOT EXISTS idx_products_price ON products(price);

-- Soft delete sorgularını hızlandırmak için
CREATE INDEX IF NOT EXISTS idx_products_deleted ON products(is_deleted);

-- Review tablosunda urun bazli sorgular icin
CREATE INDEX IF NOT EXISTS idx_product_reviews_product ON product_reviews(product_id);
