CREATE TABLE IF NOT EXISTS ingredients (
    id            BIGSERIAL PRIMARY KEY,
    branch_id     BIGINT         NOT NULL DEFAULT 1,
    created_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       BOOLEAN        NOT NULL DEFAULT FALSE,
    code          VARCHAR(30)    NOT NULL UNIQUE,
    name          VARCHAR(150)   NOT NULL,
    unit          VARCHAR(30)    NOT NULL,
    quantity      NUMERIC(12, 2) NOT NULL DEFAULT 0,
    min_threshold NUMERIC(12, 2) NOT NULL DEFAULT 0,
    cost_price    NUMERIC(12, 2) NOT NULL DEFAULT 0
);
