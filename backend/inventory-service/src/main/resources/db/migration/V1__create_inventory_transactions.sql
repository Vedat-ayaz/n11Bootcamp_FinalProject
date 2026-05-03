-- Vedat: stok hareketi audit log
CREATE TABLE inventory_transactions (
    id              BIGSERIAL PRIMARY KEY,
    product_id      BIGINT       NOT NULL,
    type            VARCHAR(40)  NOT NULL,
    quantity        INTEGER      NOT NULL,
    reason          VARCHAR(200),
    reference_type  VARCHAR(40),   -- ORDER, ADMIN, RETURN, ...
    reference_id    BIGINT,        -- orderId, refundId, ...
    correlation_id  VARCHAR(64),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_inv_tx_product   ON inventory_transactions(product_id);
CREATE INDEX idx_inv_tx_reference ON inventory_transactions(reference_type, reference_id);
CREATE INDEX idx_inv_tx_type      ON inventory_transactions(type);
