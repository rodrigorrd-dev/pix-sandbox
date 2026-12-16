--liquibase formatted sql
--changeset dict-gateway:001-dict
CREATE TABLE dict_entry (
    key            TEXT PRIMARY KEY,
    key_type       TEXT NOT NULL,
    cid            TEXT NOT NULL,
    ispb           TEXT NOT NULL,
    branch         TEXT NOT NULL,
    account_number TEXT NOT NULL,
    account_type   TEXT NOT NULL,
    owner_document TEXT NOT NULL,   -- dados FICTÍCIOS: o DICT real é do BC
    owner_name     TEXT NOT NULL,
    registered_at  TIMESTAMPTZ NOT NULL
);
CREATE TABLE funds_recovery (
    id            TEXT PRIMARY KEY,
    end_to_end_id TEXT NOT NULL,
    cancelled     BOOLEAN NOT NULL DEFAULT FALSE
);
