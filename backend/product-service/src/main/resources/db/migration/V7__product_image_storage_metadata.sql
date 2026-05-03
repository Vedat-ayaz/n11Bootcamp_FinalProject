ALTER TABLE product_images
    ADD COLUMN storage_key VARCHAR(500),
    ADD COLUMN content_type VARCHAR(120),
    ADD COLUMN size_bytes BIGINT;

CREATE INDEX idx_product_images_storage_key ON product_images(storage_key);
