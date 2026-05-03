CREATE TABLE orders (
    id              BIGSERIAL PRIMARY KEY,
    order_number    VARCHAR(50)    NOT NULL UNIQUE,
    user_id         BIGINT         NOT NULL,
    user_email      VARCHAR(255)   NOT NULL,
    status          VARCHAR(30)    NOT NULL DEFAULT 'PENDING_PAYMENT',
    coupon_code     VARCHAR(50),
    subtotal        NUMERIC(12,2)  NOT NULL,
    discount_amount NUMERIC(12,2)  NOT NULL DEFAULT 0,
    total_amount    NUMERIC(12,2)  NOT NULL,
    shipping_fee    NUMERIC(12,2)  NOT NULL DEFAULT 0,
    notes           TEXT,

    -- snapshot: teslimat adresi
    shipping_full_name    VARCHAR(255),
    shipping_phone        VARCHAR(20),
    shipping_address_line VARCHAR(500),
    shipping_city         VARCHAR(100),
    shipping_district     VARCHAR(100),
    shipping_zip_code     VARCHAR(20),
    shipping_country      VARCHAR(100) DEFAULT 'Türkiye',

    cancelled_reason  TEXT,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE order_items (
    id             BIGSERIAL PRIMARY KEY,
    order_id       BIGINT         NOT NULL REFERENCES orders(id),
    product_id     BIGINT         NOT NULL,
    product_name   VARCHAR(500)   NOT NULL,
    product_sku    VARCHAR(100),
    unit_price     NUMERIC(12,2)  NOT NULL,
    quantity       INT            NOT NULL CHECK (quantity > 0),
    total_price    NUMERIC(12,2)  NOT NULL
);

CREATE TABLE order_status_history (
    id          BIGSERIAL PRIMARY KEY,
    order_id    BIGINT       NOT NULL REFERENCES orders(id),
    from_status VARCHAR(30),
    to_status   VARCHAR(30)  NOT NULL,
    reason      TEXT,
    changed_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    changed_by  VARCHAR(255)
);

CREATE INDEX idx_orders_user_id       ON orders(user_id);
CREATE INDEX idx_orders_status        ON orders(status);
CREATE INDEX idx_orders_created_at    ON orders(created_at DESC);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product  ON order_items(product_id);
