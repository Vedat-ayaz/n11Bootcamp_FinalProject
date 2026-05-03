-- Magaza ve admin panelinin ayni root kategori sozlugunu kullanmasi icin.
UPDATE categories
SET name = 'Giyim',
    slug = 'giyim',
    description = COALESCE(description, 'Giyim ve aksesuar')
WHERE slug = 'moda';

UPDATE categories
SET name = 'Ev & Yaşam'
WHERE slug = 'ev-yasam';

INSERT INTO categories (name, slug, description, is_active)
VALUES
    ('Elektronik', 'elektronik', 'Telefon, bilgisayar ve aksesuar', TRUE),
    ('Giyim', 'giyim', 'Giyim ve aksesuar', TRUE),
    ('Ev & Yaşam', 'ev-yasam', 'Mobilya, mutfak, dekorasyon', TRUE),
    ('Spor', 'spor', 'Spor ekipmanları ve giyim', TRUE),
    ('Kitap', 'kitap', 'Kitap ve kırtasiye ürünleri', TRUE),
    ('Kozmetik', 'kozmetik', 'Kişisel bakım ve kozmetik', TRUE),
    ('Oyuncak', 'oyuncak', 'Oyuncak ve hobi ürünleri', TRUE),
    ('Otomotiv', 'otomotiv', 'Araç aksesuar ve bakım ürünleri', TRUE)
ON CONFLICT (slug) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    is_active = TRUE;
