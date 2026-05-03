CREATE TABLE ai_incident_audit_log (
    id              BIGSERIAL PRIMARY KEY,
    request_id      UUID        NOT NULL DEFAULT gen_random_uuid(),
    requested_by    VARCHAR(255) NOT NULL,
    incident_type   VARCHAR(64)  NOT NULL,
    order_id        VARCHAR(64),
    payment_id      VARCHAR(64),
    correlation_id  VARCHAR(128),
    service_name    VARCHAR(64),
    time_range      VARCHAR(16),
    severity_result VARCHAR(16),
    root_cause      TEXT,
    duration_ms     INTEGER,
    matched_rules   VARCHAR(512),
    ip_address      VARCHAR(64),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ail_created    ON ai_incident_audit_log(created_at DESC);
CREATE INDEX idx_ail_order_id   ON ai_incident_audit_log(order_id);
CREATE INDEX idx_ail_admin      ON ai_incident_audit_log(requested_by);
CREATE INDEX idx_ail_severity   ON ai_incident_audit_log(severity_result);
