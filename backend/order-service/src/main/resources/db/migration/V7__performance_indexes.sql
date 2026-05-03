-- Vedat: Order Service Performance Indexes

-- Kullanıcının sipariş geçmişini hızlı getirmek için
CREATE INDEX IF NOT EXISTS idx_orders_user_id ON orders(user_id, created_at DESC);

-- Admin panelindeki durum bazlı filtreleme için
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);

-- Sipariş numarasıyla aramayı hızlandırmak için (zaten unique olabilir ama emin olalım)
CREATE INDEX IF NOT EXISTS idx_orders_order_number ON orders(order_number);

-- Sipariş kalemlerinde urun bazli raporlar icin
CREATE INDEX IF NOT EXISTS idx_order_items_product ON order_items(product_id);

-- Iade taleplerini listelemek icin
CREATE INDEX IF NOT EXISTS idx_refunds_status ON refunds(status);
