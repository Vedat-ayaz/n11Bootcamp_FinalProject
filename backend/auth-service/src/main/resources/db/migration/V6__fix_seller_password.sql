-- Vedat Bitirme Projesi: Seller hesabi sifre hash duzeltme
-- Sifre: VedatAdmin123!
-- BCrypt hash (Calisan admin hashi): $2a$10$Vr73eJZB2wof96cSVf3jHev.BTSPaa1jJppLm9Fjn001W/IyUX55q

UPDATE users 
SET password_hash = '$2a$10$Vr73eJZB2wof96cSVf3jHev.BTSPaa1jJppLm9Fjn001W/IyUX55q',
    updated_at = CURRENT_TIMESTAMP
WHERE email = 'seller@vedat-ecommerce.com';
