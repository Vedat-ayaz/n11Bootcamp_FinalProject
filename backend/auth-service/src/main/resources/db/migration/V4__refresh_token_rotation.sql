-- Vedat: Refresh Token Rotation (RFC 6819 + Reuse Detection)
-- V4: refresh_tokens tablosuna token family tracking kolonlari ekleniyor
--
-- token_family_id  : Ayni giris oturumuna ait tum token'larin ortak UUID'si.
--                   Reuse detection'da tum family revoke edilir.
-- replaced_by_token: Rotasyon sirasinda bu token'in yerine gelen token degeri.
--                   Zinciri takip etmek icin kullanilir.
-- revoked_at       : Token'in ne zaman iptal edildiginin kesin zamani.
-- revoked_reason   : Neden iptal edildi (enum string).
-- ip_address       : Token'in uretildigi istemci IP (audit/guvnlik).
-- user_agent       : Token'in uretildigi tarayici/uygulama bilgisi.

ALTER TABLE refresh_tokens
    ADD COLUMN token_family_id   VARCHAR(36)  NOT NULL DEFAULT gen_random_uuid()::varchar,
    ADD COLUMN replaced_by_token VARCHAR(1024),
    ADD COLUMN revoked_at        TIMESTAMP WITH TIME ZONE,
    ADD COLUMN revoked_reason    VARCHAR(32),
    ADD COLUMN ip_address        VARCHAR(45),
    ADD COLUMN user_agent        VARCHAR(512);

-- Mevcut revoked=true kayitlara LOGOUT sebebi ver (migration uyumu)
UPDATE refresh_tokens
SET    revoked_reason = 'LOGOUT',
       revoked_at     = NOW()
WHERE  revoked = true;

-- Family bazli sorgular icin index
CREATE INDEX idx_refresh_tokens_family ON refresh_tokens (token_family_id);

-- Temizlik job'u icin compound index
CREATE INDEX idx_refresh_tokens_expires_revoked ON refresh_tokens (expires_at, revoked);
