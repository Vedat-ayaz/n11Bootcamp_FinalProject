-- Urunler yalnizca 8 ana katalog kategorisine bagli olacak.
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

UPDATE categories
SET is_active = TRUE
WHERE parent_id IS NULL
  AND slug IN (
      'elektronik',
      'giyim',
      'ev-yasam',
      'spor',
      'kitap',
      'kozmetik',
      'oyuncak',
      'otomotiv'
  );
