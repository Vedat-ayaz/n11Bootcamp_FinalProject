-- Vedat: Outbox Pattern - payment-service
-- payment-service'in kendi outbox tablosu (order-service ile ayni DB degil).
-- PAYMENT_COMPLETED ve PAYMENT_FAILED eventleri buradan yayinlanir.

CREATE TABLE outbox_events (
    id              BIGSERIAL       PRIMARY KEY,
    event_id        UUID            NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    event_type      VARCHAR(128)    NOT NULL,
    event_version   VARCHAR(8)      NOT NULL DEFAULT 'v1',
    aggregate_type  VARCHAR(64)     NOT NULL,
    aggregate_id    VARCHAR(64)     NOT NULL,
    correlation_id  VARCHAR(64),
    payload         TEXT            NOT NULL,
    status          VARCHAR(16)     NOT NULL DEFAULT 'PENDING',
    retry_count     SMALLINT        NOT NULL DEFAULT 0,
    max_retries     SMALLINT        NOT NULL DEFAULT 5,
    error_message   VARCHAR(512),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    locked_until    TIMESTAMP WITH TIME ZONE,
    published_at    TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_outbox_status_created  ON outbox_events (status, created_at)
    WHERE status IN ('PENDING', 'FAILED');

CREATE INDEX idx_outbox_published_at    ON outbox_events (published_at)
    WHERE status = 'PUBLISHED';

COMMENT ON TABLE outbox_events IS
    'Vedat Outbox Pattern: payment-service domain eventlerinin transactional inbox tablosu.';
