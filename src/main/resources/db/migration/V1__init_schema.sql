CREATE TABLE account_balance (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id VARCHAR(255)   NOT NULL,
    currency   VARCHAR(3)     NOT NULL,
    amount     DECIMAL(19, 4) NOT NULL DEFAULT 0,
    CONSTRAINT uq_account_currency UNIQUE (account_id, currency)
);
