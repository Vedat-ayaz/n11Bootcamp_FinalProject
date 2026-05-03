-- Insert User Profile for user_id = 2
INSERT INTO user_profiles (user_id, email, phone, birth_date, gender)
SELECT 2, 'seller@vedat-ecommerce.com', '5551234567', '1990-01-01', 'MALE'
WHERE NOT EXISTS (
	SELECT 1 FROM user_profiles WHERE user_id = 2
);

-- Insert Seller Profile for user_id = 2 (Approved)
INSERT INTO seller_profiles (user_id, store_name, store_slug, description, contact_email, contact_phone, status, commission_rate, approved_at)
SELECT 2, 'Test Satici Magazasi', 'test-satici-magazasi', 'Bu bir test saticisidir.', 'seller@vedat-ecommerce.com', '5551234567', 'ACTIVE', 10.00, NOW()
WHERE NOT EXISTS (
	SELECT 1 FROM seller_profiles WHERE user_id = 2 OR store_slug = 'test-satici-magazasi'
);
