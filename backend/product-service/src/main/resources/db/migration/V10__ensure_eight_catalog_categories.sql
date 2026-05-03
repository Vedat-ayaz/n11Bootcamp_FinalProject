-- Katalogda ve admin urun formunda yalnizca bu 8 ana kategori kullanilir.
INSERT INTO categories (name, slug, description, parent_id, is_active)
VALUES
    ('Elektronik', 'elektronik', 'Telefon, bilgisayar ve aksesuar', NULL, TRUE),
    ('Giyim', 'giyim', 'Giyim ve aksesuar', NULL, TRUE),
    ('Ev & Yaşam', 'ev-yasam', 'Mobilya, mutfak, dekorasyon', NULL, TRUE),
    ('Spor', 'spor', 'Spor ekipmanları ve giyim', NULL, TRUE),
    ('Kitap', 'kitap', 'Kitap ve kırtasiye ürünleri', NULL, TRUE),
    ('Kozmetik', 'kozmetik', 'Kişisel bakım ve kozmetik', NULL, TRUE),
    ('Oyuncak', 'oyuncak', 'Oyuncak ve hobi ürünleri', NULL, TRUE),
    ('Otomotiv', 'otomotiv', 'Araç aksesuar ve bakım ürünleri', NULL, TRUE)
ON CONFLICT (slug) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    parent_id = NULL,
    is_active = TRUE;

UPDATE products
SET category_id = (SELECT id FROM categories WHERE slug = 'giyim')
WHERE category_id IN (SELECT id FROM categories WHERE slug = 'moda');

UPDATE products
SET category_id = (SELECT id FROM categories WHERE slug = 'otomotiv')
WHERE category_id IN (SELECT id FROM categories WHERE slug = 'otomativ');

UPDATE categories
SET is_active = FALSE
WHERE slug IN ('moda', 'otomativ');

UPDATE products p
SET category_id = c.parent_id
FROM categories c
WHERE p.category_id = c.id
  AND c.parent_id IS NOT NULL;

UPDATE categories
SET is_active = FALSE
WHERE parent_id IS NOT NULL;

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
      'otomotiv'
  );
