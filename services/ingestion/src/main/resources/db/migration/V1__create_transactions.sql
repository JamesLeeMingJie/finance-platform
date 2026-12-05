CREATE TABLE transactions (
    id               UUID          PRIMARY KEY,
    idempotency_key  VARCHAR(100)  NOT NULL UNIQUE,
    account_id       VARCHAR(50)   NOT NULL,
    amount           NUMERIC(19,4) NOT NULL,
    currency         VARCHAR(3)    NOT NULL,
    merchant         VARCHAR(200),
    occurred_at      TIMESTAMPTZ   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_transactions_account_time
    ON transactions (account_id, occurred_at);
