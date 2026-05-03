-- Vedat: Outbox Pattern - order-service
-- Transactional Outbox: domain olaylar once bu tabloya yazilir,
-- ardindan bir @Scheduled publisher RabbitMQ'ya iletir.
-- Bu yaklasim "at-least-once delivery" garantisi saglar.
--
-- Kullanim: VedatOrderOutboxEntity.java + VedatOutboxPublisherJob.java

CREATE TABLE outbox_events (
    id              BIGSERIAL       PRIMARY KEY,
    event_id        UUID            NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    event_type      VARCHAR(128)    NOT NULL,
    event_version   VARCHAR(8)      NOT NULL DEFAULT 'v1',
    aggregate_type  VARCHAR(64)     NOT NULL,        -- 'ORDER', 'PAYMENT' vs.
    aggregate_id    VARCHAR(64)     NOT NULL,        -- order ID veya UUID'si
    correlation_id  VARCHAR(64),
    payload         TEXT            NOT NULL,        -- JSON (VedatEventEnvelope<T>)
    status          VARCHAR(16)     NOT NULL DEFAULT 'PENDING',  -- OutboxStatus enum
    retry_count     SMALLINT        NOT NULL DEFAULT 0,
    max_retries     SMALLINT        NOT NULL DEFAULT 5,
    error_message   VARCHAR(512),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    locked_until    TIMESTAMP WITH TIME ZONE,       -- Optimistic locking icin
    published_at    TIMESTAMP WITH TIME ZONE
);

-- Publisher job'u icin performans index'i
CREATE INDEX idx_outbox_status_created  ON outbox_events (status, created_at)
    WHERE status IN ('PENDING', 'FAILED');

-- Tamamlanan kayitlari temizlemek icin
CREATE INDEX idx_outbox_published_at    ON outbox_events (published_at)
    WHERE status = 'PUBLISHED';

COMMENT ON TABLE outbox_events IS
    'Vedat Outbox Pattern: order-service domain eventlerinin transactional inbox tablosu.';
