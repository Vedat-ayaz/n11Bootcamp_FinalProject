-- Kullanici arayuzundeki kategori adiyla birebir uyum: otomativ.
INSERT INTO categories (name, slug, description, parent_id, is_active)
VALUES
    ('Elektronik', 'elektronik', 'Telefon, bilgisayar ve aksesuar', NULL, TRUE),
    ('Giyim', 'giyim', 'Giyim ve aksesuar', NULL, TRUE),
    ('Ev & Yaşam', 'ev-yasam', 'Mobilya, mutfak, dekorasyon', NULL, TRUE),
    ('Spor', 'spor', 'Spor ekipmanları ve giyim', NULL, TRUE),
    ('Kitap', 'kitap', 'Kitap ve kırtasiye ürünleri', NULL, TRUE),
    ('Kozmetik', 'kozmetik', 'Kişisel bakım ve kozmetik', NULL, TRUE),
    ('Oyuncak', 'oyuncak', 'Oyuncak ve hobi ürünleri', NULL, TRUE),
    ('Otomativ', 'otomativ', 'Araç aksesuar ve bakım ürünleri', NULL, TRUE)
ON CONFLICT (slug) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    parent_id = NULL,
    is_active = TRUE;

UPDATE products
SET category_id = (SELECT id FROM categories WHERE slug = 'otomativ')
WHERE category_id IN (SELECT id FROM categories WHERE slug = 'otomotiv');

UPDATE categories
SET is_active = FALSE
WHERE slug = 'otomotiv';

UPDATE categories
SET is_active = FALSE
WHERE parent_id IS NULL
  AND slug NOT IN (
      'elektronik',
      'giyim',
      'ev-yasam',
      'spor',
      'kitap',
      'kozmetik',
      'oyuncak',
      'otomativ'
  );

UPDATE categories
SET is_active = FALSE
WHERE parent_id IS NOT NULL;
