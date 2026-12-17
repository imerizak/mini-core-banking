CREATE TABLE accounts
(
    id         UUID           NOT NULL,
    iban       VARCHAR(34)    NOT NULL,
    owner_name VARCHAR(255)   NOT NULL,
    status     VARCHAR(16)    NOT NULL,
    balance    NUMERIC(19, 2) NOT NULL,
    currency   VARCHAR(3)     NOT NULL,
    version    BIGINT         NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT pk_accounts PRIMARY KEY (id),
    CONSTRAINT uk_accounts_iban UNIQUE (iban),
    CONSTRAINT chk_accounts_balance_non_negative CHECK (balance >= 0),
    CONSTRAINT chk_accounts_status CHECK (status IN ('OPEN', 'FROZEN', 'CLOSED'))
);