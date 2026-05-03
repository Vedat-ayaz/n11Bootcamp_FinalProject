CREATE TABLE IF NOT EXISTS product_reviews (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    user_id BIGINT,
    user_name VARCHAR(255) NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_review_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE INDEX idx_product_reviews_product_id ON product_reviews(product_id);

-- Insert fake reviews for product 1 (iPhone 15 Pro)
INSERT INTO product_reviews (product_id, user_id, user_name, rating, comment, created_at) VALUES 
(1, 101, 'Ahmet Yılmaz', 5, 'Kamerası gerçekten muazzam. Hızından çok memnunum.', CURRENT_TIMESTAMP - INTERVAL '15 days'),
(1, 102, 'Ayşe Kaya', 4, 'Telefon çok iyi ama şarjı beklediğimden hızlı bitiyor.', CURRENT_TIMESTAMP - INTERVAL '10 days'),
(1, 103, 'Mehmet Demir', 5, 'Apple kalitesi tartışılmaz. Kargo da çok hızlıydı.', CURRENT_TIMESTAMP - INTERVAL '5 days');

-- Insert fake reviews for product 2 (Samsung Galaxy S24)
INSERT INTO product_reviews (product_id, user_id, user_name, rating, comment, created_at) VALUES 
(2, 104, 'Fatma Çelik', 5, 'Ekran kalitesi harika. Samsung yine yapmış yapacağını.', CURRENT_TIMESTAMP - INTERVAL '20 days'),
(2, 105, 'Ali Şahin', 4, 'Fiyat performans olarak başarılı bir cihaz.', CURRENT_TIMESTAMP - INTERVAL '12 days');

-- Insert fake reviews for product 3 (MacBook Air M3)
INSERT INTO product_reviews (product_id, user_id, user_name, rating, comment, created_at) VALUES 
(3, 106, 'Burak Öztürk', 5, 'Yazılım geliştirme için biçilmiş kaftan. Şarjı efsane gidiyor.', CURRENT_TIMESTAMP - INTERVAL '30 days'),
(3, 107, 'Zeynep Yıldız', 5, 'Çok hafif ve inanılmaz hızlı. Kesinlikle tavsiye ederim.', CURRENT_TIMESTAMP - INTERVAL '2 days');

-- Insert fake reviews for product 4 (Sony WH-1000XM5)
INSERT INTO product_reviews (product_id, user_id, user_name, rating, comment, created_at) VALUES 
(4, 108, 'Caner Aslan', 4, 'Gürültü engelleme mükemmel fakat kafamı biraz sıkıyor.', CURRENT_TIMESTAMP - INTERVAL '8 days');

-- Insert fake reviews for product 5 (Erkek Klasik Gömlek)
INSERT INTO product_reviews (product_id, user_id, user_name, rating, comment, created_at) VALUES 
(5, 109, 'Kemal Koç', 3, 'Kumaşı güzel ama kalıbı dar geldi. Bir beden büyük alınmalı.', CURRENT_TIMESTAMP - INTERVAL '1 month'),
(5, 110, 'Emre Bulut', 5, 'Tam istediğim gibi, kumaşı çok kaliteli.', CURRENT_TIMESTAMP - INTERVAL '3 days');

-- Insert fake reviews for product 6 (Kadın Yaz Elbise)
INSERT INTO product_reviews (product_id, user_id, user_name, rating, comment, created_at) VALUES 
(6, 111, 'Selin Aydın', 5, 'Rengi fotoğraftakiyle aynı, çok şık duruyor.', CURRENT_TIMESTAMP - INTERVAL '14 days');
