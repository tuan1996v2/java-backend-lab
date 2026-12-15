ALTER TABLE users
    ADD COLUMN IF NOT EXISTS staff_code VARCHAR(6) UNIQUE;

ALTER TABLE dining_tables
    ADD COLUMN IF NOT EXISTS bound_device_id   VARCHAR(100) UNIQUE,
    ADD COLUMN IF NOT EXISTS bound_device_name VARCHAR(100),
    ADD COLUMN IF NOT EXISTS device_token      VARCHAR(100),
    ADD COLUMN IF NOT EXISTS bound_by_user_id  BIGINT,
    ADD COLUMN IF NOT EXISTS bound_by_name     VARCHAR(100),
    ADD COLUMN IF NOT EXISTS bound_at          TIMESTAMP;

CREATE TABLE IF NOT EXISTS table_device_logs (
    id                 BIGSERIAL PRIMARY KEY,
    branch_id          BIGINT       NOT NULL DEFAULT 1,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted            BOOLEAN      NOT NULL DEFAULT FALSE,
    table_id           BIGINT       NOT NULL,
    table_code         VARCHAR(30)  NOT NULL,
    action             VARCHAR(30)  NOT NULL,
    device_id          VARCHAR(100),
    device_name        VARCHAR(100),
    previous_device_id VARCHAR(100),
    actor_user_id      BIGINT,
    actor_username     VARCHAR(50),
    actor_name         VARCHAR(100),
    actor_staff_code   VARCHAR(6),
    note               VARCHAR(300)
);
CREATE INDEX IF NOT EXISTS idx_table_device_logs_table_id ON table_device_logs (table_id);
