-- Vedat: GDPR "Silinme Hakkı" (Right to Erasure) için anonimleştirme alanları
-- Kullanıcı hesap silme isteğinde gerçek silme yerine anonimleştirme yapılır.
-- Sipariş geçmişi v.b. muhasebe verileri 7 yıl saklanma zorunluluğu nedeniyle korunur.

ALTER TABLE user_profiles
    ADD COLUMN anonymized      BOOLEAN  NOT NULL DEFAULT FALSE,
    ADD COLUMN anonymized_at   TIMESTAMP WITH TIME ZONE,
    ADD COLUMN deletion_reason VARCHAR(256);

CREATE INDEX idx_user_profiles_anonymized ON user_profiles (anonymized) WHERE anonymized = TRUE;

-- GDPR silme talepleri logu
CREATE TABLE gdpr_deletion_requests (
    id              BIGSERIAL       PRIMARY KEY,
    user_id         BIGINT          NOT NULL,
    requested_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    processed_at    TIMESTAMP WITH TIME ZONE,
    status          VARCHAR(16)     NOT NULL DEFAULT 'PENDING',  -- PENDING, COMPLETED, REJECTED
    reason          VARCHAR(512),
    processed_by    VARCHAR(64)     -- system veya admin email
);

CREATE INDEX idx_gdpr_requests_user   ON gdpr_deletion_requests (user_id);
CREATE INDEX idx_gdpr_requests_status ON gdpr_deletion_requests (status);

COMMENT ON TABLE gdpr_deletion_requests IS
    'Vedat: GDPR silme talepleri. Talepler işlendikten sonra kullanıcı anonimleştirilir.';
