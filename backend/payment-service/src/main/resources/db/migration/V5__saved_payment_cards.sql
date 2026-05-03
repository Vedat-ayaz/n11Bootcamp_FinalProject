CREATE TABLE saved_payment_cards (
    id                    BIGSERIAL PRIMARY KEY,
    user_id               BIGINT        NOT NULL,
    alias                 VARCHAR(80)   NOT NULL,
    card_holder_name      VARCHAR(255)  NOT NULL,
    encrypted_card_number TEXT          NOT NULL,
    expire_month          VARCHAR(2)    NOT NULL,
    expire_year           VARCHAR(2)    NOT NULL,
    card_brand            VARCHAR(40),
    last_four             VARCHAR(4)    NOT NULL,
    is_default            BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_saved_payment_cards_user_id ON saved_payment_cards(user_id);
CREATE UNIQUE INDEX uq_saved_payment_cards_user_alias ON saved_payment_cards(user_id, lower(alias));
