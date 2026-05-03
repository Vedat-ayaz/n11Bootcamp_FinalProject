-- Vedat: Idempotency Keys tablosu (duplicate siparişleri engellemek için)
CREATE TABLE idempotency_keys (
    id BIGSERIAL PRIMARY KEY,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    request_path VARCHAR(256) NOT NULL,
    request_method VARCHAR(10) NOT NULL,
    user_id BIGINT,
    status VARCHAR(16) NOT NULL DEFAULT 'PROCESSING',
    response_status INTEGER,
    response_body TEXT,
    error_message VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL
);

-- Süresi geçmiş kayıtları temizlemek için index
CREATE INDEX idx_idempotency_expires ON idempotency_keys(expires_at);
