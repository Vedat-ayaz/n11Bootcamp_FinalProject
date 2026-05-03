-- Vedat: Refund (Para İadesi) ve Return (Ürün İadesi) domain tabloları
-- order-service'in sorumluluk alanında — sipariş ile aynı bounded context.

-- ============================================================
-- REFUND: Para iadesi talebi
-- ============================================================
CREATE TABLE refunds (
    id              BIGSERIAL       PRIMARY KEY,
    order_id        BIGINT          NOT NULL REFERENCES orders(id),
    order_number    VARCHAR(30)     NOT NULL,
    user_id         BIGINT          NOT NULL,
    iyzico_payment_id VARCHAR(128),
    refund_amount   NUMERIC(12, 2)  NOT NULL,
    currency        VARCHAR(3)      NOT NULL DEFAULT 'TRY',
    status          VARCHAR(20)     NOT NULL DEFAULT 'REQUESTED',
    reason          VARCHAR(128)    NOT NULL,
    description     VARCHAR(512),
    iyzico_refund_id VARCHAR(128),
    rejection_reason VARCHAR(256),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    processed_at    TIMESTAMP WITH TIME ZONE,
    processed_by    VARCHAR(128)
);

CREATE INDEX idx_refunds_order_id  ON refunds(order_id);
CREATE INDEX idx_refunds_user_id   ON refunds(user_id);
CREATE INDEX idx_refunds_status    ON refunds(status);

-- ============================================================
-- RETURN: Ürün iade (geri gönderim) talebi
-- ============================================================
CREATE TABLE returns (
    id              BIGSERIAL       PRIMARY KEY,
    order_id        BIGINT          NOT NULL REFERENCES orders(id),
    order_number    VARCHAR(30)     NOT NULL,
    user_id         BIGINT          NOT NULL,
    order_item_id   BIGINT          NOT NULL REFERENCES order_items(id),
    product_id      BIGINT          NOT NULL,
    product_name    VARCHAR(256)    NOT NULL,
    quantity        INT             NOT NULL CHECK (quantity > 0),
    status          VARCHAR(25)     NOT NULL DEFAULT 'REQUESTED',
    reason          VARCHAR(64)     NOT NULL,
    description     VARCHAR(512),
    return_cargo_code   VARCHAR(64),
    return_instructions VARCHAR(256),
    rejection_reason    VARCHAR(256),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    approved_at     TIMESTAMP WITH TIME ZONE,
    received_at     TIMESTAMP WITH TIME ZONE,
    closed_at       TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_returns_order_id ON returns(order_id);
CREATE INDEX idx_returns_user_id  ON returns(user_id);
CREATE INDEX idx_returns_status   ON returns(status);

COMMENT ON TABLE refunds IS 'Vedat: Para iadesi talepleri — Iyzico iade API ile entegre.';
COMMENT ON TABLE returns  IS 'Vedat: Ürün iade/geri gönderim talepleri.';
