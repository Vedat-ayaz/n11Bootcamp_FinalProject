-- Vedat: Payment Reconciliation
-- WAITING_3DS durumunda takılı kalan ödemeleri Iyzico'dan sorgulayıp
-- güncelleme yapmak için gereken tracking kolonları.
--
-- reconciliation_attempt_count : Kaç kez Iyzico'dan sorgulandı
-- next_reconciliation_at       : Bir sonraki sorgulama zamanı (exponential backoff)
-- last_reconciliation_error    : Son sorgulama hatası (monitoring için)
-- html_content                 : Iyzico 3DS form HTML'i (callback öncesi tutulur)
-- MANUAL_REVIEW statüsü        : reconciliation başarısız, manuel müdahale gerek

ALTER TABLE payments
    ADD COLUMN reconciliation_attempt_count  SMALLINT DEFAULT 0,
    ADD COLUMN next_reconciliation_at        TIMESTAMP WITH TIME ZONE,
    ADD COLUMN last_reconciliation_error     VARCHAR(512),
    ADD COLUMN html_content                  TEXT;

-- MANUAL_REVIEW: reconciliation max retry aşıldı
-- (Enum değeri uygulama tarafında eklendi, DB seviyesinde constraint yok)

-- Reconciliation job için index: WAITING_3DS + zamanı geçmiş kayıtlar
CREATE INDEX idx_payments_reconciliation
    ON payments (status, next_reconciliation_at)
    WHERE status = 'WAITING_3DS';

COMMENT ON COLUMN payments.reconciliation_attempt_count IS
    'Iyzico retrieve API kaç kez çağrıldı';
COMMENT ON COLUMN payments.next_reconciliation_at IS
    'Bir sonraki reconciliation zamanı (exponential backoff ile artar)';
