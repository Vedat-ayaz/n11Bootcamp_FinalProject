-- Vedat Bitirme Projesi: Seller hesabi sifre guncelleme
-- Sifre: VedatAdmin123!
-- BCrypt hash: $2a$10$XzVa3dD0gFmSgK0xvP0Wee.rYPTyBg9rJgD3gZA5pLTcoPq7mYXIK

DO $$
DECLARE
    v_user_id BIGINT;
    v_role_user_id BIGINT;
    v_role_seller_id BIGINT;
BEGIN
    -- 1. Kullaniciyi bul veya olustur
    IF EXISTS (SELECT 1 FROM users WHERE email = 'seller@vedat-ecommerce.com') THEN
        UPDATE users 
        SET password_hash = '$2a$10$XzVa3dD0gFmSgK0xvP0Wee.rYPTyBg9rJgD3gZA5pLTcoPq7mYXIK',
            updated_at = CURRENT_TIMESTAMP
        WHERE email = 'seller@vedat-ecommerce.com'
        RETURNING id INTO v_user_id;
    ELSE
        INSERT INTO users (email, password_hash, first_name, last_name, is_active)
        VALUES ('seller@vedat-ecommerce.com',
                '$2a$10$XzVa3dD0gFmSgK0xvP0Wee.rYPTyBg9rJgD3gZA5pLTcoPq7mYXIK',
                'Test', 'Seller', TRUE)
        RETURNING id INTO v_user_id;
    END IF;

    -- 2. Rol ID'lerini al
    SELECT id INTO v_role_user_id FROM roles WHERE name = 'ROLE_USER';
    SELECT id INTO v_role_seller_id FROM roles WHERE name = 'ROLE_SELLER';

    -- 3. Rolleri ata (Eger yoksa)
    IF v_role_user_id IS NOT NULL THEN
        INSERT INTO user_roles (user_id, role_id)
        VALUES (v_user_id, v_role_user_id)
        ON CONFLICT DO NOTHING;
    END IF;

    IF v_role_seller_id IS NOT NULL THEN
        INSERT INTO user_roles (user_id, role_id)
        VALUES (v_user_id, v_role_seller_id)
        ON CONFLICT DO NOTHING;
    END IF;

END $$;
