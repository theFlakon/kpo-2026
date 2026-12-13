-- Схема Orders. Выполняется при каждом старте, поэтому IF NOT EXISTS.

CREATE TABLE IF NOT EXISTS orders (
    id          UUID           PRIMARY KEY,
    user_id     VARCHAR(64)    NOT NULL,
    amount      NUMERIC(15, 2) NOT NULL CHECK (amount > 0),
    description VARCHAR(500)   NOT NULL,
    status      VARCHAR(16)    NOT NULL
        CHECK (status IN ('NEW', 'FINISHED', 'CANCELLED')),
    reason      VARCHAR(255),
    created_at  TIMESTAMPTZ    NOT NULL,
    updated_at  TIMESTAMPTZ    NOT NULL
);
CREATE INDEX IF NOT EXISTS orders_by_user ON orders (user_id, created_at);

-- Transactional Outbox: запросы на оплату, ещё не подтверждённые брокером.
CREATE TABLE IF NOT EXISTS outbox (
    id         UUID        PRIMARY KEY,
    payload    TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    sent_at    TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS outbox_pending
    ON outbox (created_at) WHERE sent_at IS NULL;
