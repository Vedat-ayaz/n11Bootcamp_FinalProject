-- Vedat: Bildirim gönderim logu tablosu
-- Her gönderim girişimi (başarılı veya başarısız) kaydedilir.
-- Template versiyonu da saklanır — A/B test ve audit trail için.

CREATE TABLE notification_logs (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT,                                     -- NULL: sistem bildirimleri
    recipient       VARCHAR(256)    NOT NULL,                    -- email adresi veya telefon
    channel         VARCHAR(16)     NOT NULL,                    -- EMAIL, SMS, PUSH
    topic           VARCHAR(64)     NOT NULL,                    -- ORDER_UPDATES, PROMOTIONS, SECURITY_ALERTS
    template_name   VARCHAR(128)    NOT NULL,                    -- e.g. "order-confirmed"
    template_version VARCHAR(16)   NOT NULL DEFAULT 'v1',        -- e.g. "v1", "v2"
    subject         VARCHAR(512),                                -- Email konusu
    status          VARCHAR(16)     NOT NULL DEFAULT 'PENDING',  -- NotificationLogStatus
    error_message   VARCHAR(1024),
    correlation_id  VARCHAR(64),                                 -- Trace correlation
    event_type      VARCHAR(128),                                -- Kaynak event tipi
    sent_at         TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notif_logs_user      ON notification_logs (user_id);
CREATE INDEX idx_notif_logs_status    ON notification_logs (status);
CREATE INDEX idx_notif_logs_created   ON notification_logs (created_at DESC);
CREATE INDEX idx_notif_logs_correlation ON notification_logs (correlation_id);

COMMENT ON TABLE notification_logs IS
    'Vedat: Tüm bildirim gönderim kayıtları. Template versiyonu ile audit trail sağlar.';
