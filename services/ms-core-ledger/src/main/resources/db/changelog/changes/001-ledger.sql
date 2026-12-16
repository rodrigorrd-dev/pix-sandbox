--liquibase formatted sql
--changeset core-ledger:001-ledger
CREATE TABLE account (
    id          UUID PRIMARY KEY,
    holder_name TEXT NOT NULL,
    balance     NUMERIC(15,2) NOT NULL CHECK (balance >= 0),
    held        NUMERIC(15,2) NOT NULL DEFAULT 0 CHECK (held >= 0),
    active      BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE reservation (
    idempotency_key TEXT PRIMARY KEY,
    ledger_ref      TEXT NOT NULL,
    account_id      UUID NOT NULL REFERENCES account (id),
    amount          NUMERIC(15,2) NOT NULL CHECK (amount > 0),
    purpose         TEXT,
    status          TEXT NOT NULL
);
CREATE TABLE posting (
    id         BIGSERIAL PRIMARY KEY,
    account_id UUID NOT NULL REFERENCES account (id),
    amount     NUMERIC(15,2) NOT NULL,
    direction  TEXT NOT NULL,
    reference  TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    UNIQUE (reference, direction)
);
