CREATE TABLE payments (
    id                  BIGSERIAL PRIMARY KEY,
    order_number        VARCHAR(50)    NOT NULL,
    user_id             BIGINT         NOT NULL,
    amount              NUMERIC(12,2)  NOT NULL,
    currency            VARCHAR(10)    NOT NULL DEFAULT 'TRY',
    status              VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    provider            VARCHAR(30)    NOT NULL DEFAULT 'IYZICO',

    -- Iyzico fields
    iyzico_payment_id   VARCHAR(100),
    iyzico_token        VARCHAR(500),
    iyzico_conversation_id VARCHAR(100),
    iyzico_error_code   VARCHAR(50),
    iyzico_error_message TEXT,

    -- 3DS callback
    callback_token      VARCHAR(500) UNIQUE,

    failure_reason      TEXT,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_order_number ON payments(order_number);
CREATE INDEX idx_payments_user_id      ON payments(user_id);
CREATE INDEX idx_payments_status       ON payments(status);
CREATE INDEX idx_payments_iyzico_token ON payments(iyzico_token);
