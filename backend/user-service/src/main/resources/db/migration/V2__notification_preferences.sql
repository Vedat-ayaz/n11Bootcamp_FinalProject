-- Vedat: Bildirim tercihleri tablosu (Adım 13 ile birlikte kullanılır)
CREATE TABLE notification_preferences (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL UNIQUE,
    email_enabled   BOOLEAN         NOT NULL DEFAULT TRUE,
    sms_enabled     BOOLEAN         NOT NULL DEFAULT FALSE,
    push_enabled    BOOLEAN         NOT NULL DEFAULT TRUE,
    order_updates   BOOLEAN         NOT NULL DEFAULT TRUE,
    promotions      BOOLEAN         NOT NULL DEFAULT TRUE,
    security_alerts BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notif_prefs_user ON notification_preferences (user_id);

COMMENT ON TABLE notification_preferences IS
    'Vedat: Kullanıcı başına bildirim kanalı ve konu tercihleri.';
