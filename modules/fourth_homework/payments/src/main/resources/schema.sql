-- Схема Payments. Выполняется при каждом старте, поэтому IF NOT EXISTS.

-- Счёт: у пользователя не больше одного (первичный ключ — user_id).
-- version — номер версии для Compare-and-Swap, а CHECK — последний рубеж:
-- даже ошибка в коде не запишет отрицательный баланс.
CREATE TABLE IF NOT EXISTS accounts (
    user_id VARCHAR(64)    PRIMARY KEY,
    balance NUMERIC(15, 2) NOT NULL CHECK (balance >= 0),
    version BIGINT         NOT NULL
);

-- Transactional Inbox: повтор сообщения с тем же message_id не вставится.
CREATE TABLE IF NOT EXISTS inbox (
    message_id   UUID           PRIMARY KEY,
    order_id     UUID           NOT NULL,
    user_id      VARCHAR(64)    NOT NULL,
    amount       NUMERIC(15, 2) NOT NULL,
    received_at  TIMESTAMPTZ    NOT NULL,
    processed_at TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS inbox_pending
    ON inbox (received_at) WHERE processed_at IS NULL;

-- Итог оплаты: одна запись на заказ — деньги списываются не больше раза.
CREATE TABLE IF NOT EXISTS payments (
    order_id     UUID           PRIMARY KEY,
    user_id      VARCHAR(64)    NOT NULL,
    amount       NUMERIC(15, 2) NOT NULL,
    success      BOOLEAN        NOT NULL,
    reason       VARCHAR(255),
    processed_at TIMESTAMPTZ    NOT NULL
);

-- Transactional Outbox: события для Orders, ещё не подтверждённые брокером.
CREATE TABLE IF NOT EXISTS outbox (
    id         UUID        PRIMARY KEY,
    payload    TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    sent_at    TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS outbox_pending
    ON outbox (created_at) WHERE sent_at IS NULL;
