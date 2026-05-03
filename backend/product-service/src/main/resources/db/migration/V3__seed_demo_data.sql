-- Vedat: bitirme projesi demo katalog seed'i. N11 referans ile temel kategoriler.
INSERT INTO categories (name, slug, description, is_active) VALUES
    ('Elektronik', 'elektronik', 'Telefon, bilgisayar ve aksesuar', TRUE),
    ('Moda',       'moda',       'Giyim ve aksesuar',                TRUE),
    ('Ev & Yasam', 'ev-yasam',   'Mobilya, mutfak, dekorasyon',      TRUE);

INSERT INTO categories (name, slug, parent_id, is_active) VALUES
    ('Telefon',     'telefon',     (SELECT id FROM categories WHERE slug='elektronik'), TRUE),
    ('Bilgisayar',  'bilgisayar',  (SELECT id FROM categories WHERE slug='elektronik'), TRUE),
    ('Erkek Giyim', 'erkek-giyim', (SELECT id FROM categories WHERE slug='moda'),       TRUE),
    ('Kadin Giyim', 'kadin-giyim', (SELECT id FROM categories WHERE slug='moda'),       TRUE);

INSERT INTO products (name, slug, description, price, stock_quantity, brand, category_id, is_active) VALUES
    ('iPhone 15 Pro 256GB',  'iphone-15-pro-256gb',  'Apple iPhone 15 Pro 256GB Titanyum',  64999.00, 25,  'Apple',      (SELECT id FROM categories WHERE slug='telefon'), TRUE),
    ('Samsung Galaxy S24',   'samsung-galaxy-s24',   'Samsung Galaxy S24 Ultra 512GB',      54999.00, 18,  'Samsung',    (SELECT id FROM categories WHERE slug='telefon'), TRUE),
    ('MacBook Air M3',       'macbook-air-m3',       'Apple MacBook Air M3 13" 16GB 512GB', 49999.00, 12,  'Apple',      (SELECT id FROM categories WHERE slug='bilgisayar'), TRUE),
    ('Lenovo ThinkPad X1',   'lenovo-thinkpad-x1',   'Lenovo ThinkPad X1 Carbon Gen 12',    42999.00,  8,  'Lenovo',     (SELECT id FROM categories WHERE slug='bilgisayar'), TRUE),
    ('Erkek Klasik Gomlek',  'erkek-klasik-gomlek',  'Pamuklu klasik kesim gomlek',           699.00, 100, 'VedatBrand', (SELECT id FROM categories WHERE slug='erkek-giyim'), TRUE),
    ('Kadin Yaz Elbise',     'kadin-yaz-elbise',     'Cicek desenli sifon yaz elbisesi',      899.00,  60, 'VedatBrand', (SELECT id FROM categories WHERE slug='kadin-giyim'), TRUE);
