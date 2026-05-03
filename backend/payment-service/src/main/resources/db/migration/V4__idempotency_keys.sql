-- Vedat: Idempotency Key tablosu (payment-service)
-- Ödeme endpoint'lerine gelen tekrarlı istekleri tespit etmek için.
-- İstek: X-Idempotency-Key header değeri idempotency_keys tablosuna kaydedilir.
-- Aynı key ile tekrar istek gelirse → cached response döner (409 değil, 200).

CREATE TABLE idempotency_keys (
    id              BIGSERIAL       PRIMARY KEY,
    idempotency_key VARCHAR(128)    NOT NULL UNIQUE,
    request_path    VARCHAR(256)    NOT NULL,
    request_method  VARCHAR(10)     NOT NULL,
    user_id         BIGINT,
    status          VARCHAR(16)     NOT NULL DEFAULT 'PROCESSING',  -- IdempotencyStatus
    response_status INT,            -- HTTP status code (200, 201 vb.)
    response_body   TEXT,           -- JSON response body (cache)
    error_message   VARCHAR(512),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMP WITH TIME ZONE NOT NULL
                    DEFAULT NOW() + INTERVAL '24 hours'
);

-- Günlük temizlik için index
CREATE INDEX idx_idempotency_expires ON idempotency_keys (expires_at)
    WHERE status != 'PROCESSING';

-- Kullanıcı bazlı sorgular için
CREATE INDEX idx_idempotency_user_path ON idempotency_keys (user_id, request_path);

COMMENT ON TABLE idempotency_keys IS
    'Vedat: Duplicate ödeme isteklerini önler. X-Idempotency-Key header ile tetiklenir.';
