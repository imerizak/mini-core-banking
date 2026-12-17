CREATE TABLE account_withdrawels
(
    id              UUID           NOT NULL,
    account_id      UUID           NOT NULL,
    idempotency_key VARCHAR(128)   NOT NULL,
    amount          NUMERIC(19, 2) NOT NULL,
    balance_after   NUMERIC(19, 2) NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_account_withdrawels PRIMARY KEY (id),
    CONSTRAINT fk_account_withdrawels_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT uk_account_withdrawels_account_idempotency_key UNIQUE (account_id, idempotency_key),
    CONSTRAINT chk_account_withdrawels_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_account_withdrawels_balance_non_negative CHECK (balance_after >= 0)
);
