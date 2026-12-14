CREATE TABLE categories (
    id          BIGSERIAL PRIMARY KEY,
    branch_id   BIGINT       NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    deleted     BOOLEAN      NOT NULL DEFAULT FALSE,
    name        VARCHAR(100) NOT NULL,
    sort_order  INTEGER      NOT NULL DEFAULT 0,
    active      BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE menu_items (
    id              BIGSERIAL PRIMARY KEY,
    branch_id       BIGINT         NOT NULL,
    created_at      TIMESTAMP      NOT NULL,
    updated_at      TIMESTAMP      NOT NULL,
    deleted         BOOLEAN        NOT NULL DEFAULT FALSE,
    category_id     BIGINT         NOT NULL REFERENCES categories(id),
    code            VARCHAR(50)    NOT NULL UNIQUE,
    name            VARCHAR(200)   NOT NULL,
    name_normalized VARCHAR(200)   NOT NULL,
    price           NUMERIC(12, 2) NOT NULL,
    image_url       VARCHAR(500),
    description     VARCHAR(500),
    status          VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE'
);
CREATE INDEX idx_menu_items_branch_name ON menu_items (branch_id, name_normalized);

CREATE TABLE dining_tables (
    id          BIGSERIAL PRIMARY KEY,
    branch_id   BIGINT       NOT NULL,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,
    deleted     BOOLEAN      NOT NULL DEFAULT FALSE,
    code        VARCHAR(30)  NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    area        VARCHAR(50)  NOT NULL,
    capacity    INTEGER      NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE'
);

CREATE TABLE orders (
    id           BIGSERIAL PRIMARY KEY,
    branch_id    BIGINT         NOT NULL,
    created_at   TIMESTAMP      NOT NULL,
    updated_at   TIMESTAMP      NOT NULL,
    deleted      BOOLEAN        NOT NULL DEFAULT FALSE,
    order_code   VARCHAR(30)    NOT NULL UNIQUE,
    table_id     BIGINT         NOT NULL,
    status       VARCHAR(20)    NOT NULL DEFAULT 'OPEN',
    total_amount NUMERIC(12, 2) NOT NULL DEFAULT 0
);
CREATE INDEX idx_orders_table_id ON orders (table_id);

CREATE TABLE order_items (
    id             BIGSERIAL PRIMARY KEY,
    branch_id      BIGINT         NOT NULL,
    created_at     TIMESTAMP      NOT NULL,
    updated_at     TIMESTAMP      NOT NULL,
    deleted        BOOLEAN        NOT NULL DEFAULT FALSE,
    order_id       BIGINT         NOT NULL,
    menu_item_id   BIGINT         NOT NULL,
    item_name      VARCHAR(200)   NOT NULL,
    unit_price     NUMERIC(12, 2) NOT NULL,
    quantity       INTEGER        NOT NULL,
    line_total     NUMERIC(12, 2) NOT NULL,
    note           VARCHAR(300),
    kitchen_status VARCHAR(20)    NOT NULL DEFAULT 'PENDING'
);
CREATE INDEX idx_order_items_order_id ON order_items (order_id);

CREATE TABLE payments (
    id              BIGSERIAL PRIMARY KEY,
    branch_id       BIGINT         NOT NULL,
    created_at      TIMESTAMP      NOT NULL,
    updated_at      TIMESTAMP      NOT NULL,
    deleted         BOOLEAN        NOT NULL DEFAULT FALSE,
    order_id        BIGINT         NOT NULL UNIQUE,
    subtotal        NUMERIC(12, 2) NOT NULL,
    vat_amount      NUMERIC(12, 2) NOT NULL,
    discount_amount NUMERIC(12, 2) NOT NULL,
    final_amount    NUMERIC(12, 2) NOT NULL,
    method          VARCHAR(20)    NOT NULL
);

CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    branch_id  BIGINT       NOT NULL,
    created_at TIMESTAMP    NOT NULL,
    updated_at TIMESTAMP    NOT NULL,
    deleted    BOOLEAN      NOT NULL DEFAULT FALSE,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    full_name  VARCHAR(100) NOT NULL,
    role       VARCHAR(20)  NOT NULL,
    active     BOOLEAN      NOT NULL DEFAULT TRUE
);
