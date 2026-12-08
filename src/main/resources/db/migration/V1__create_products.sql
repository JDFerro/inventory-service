-- Product catalog. Stock is NOT stored here: it is derived from stock_movements,
-- so a product can exist (and be sold, priced, described) before any stock is received.

CREATE TABLE products (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku         VARCHAR(64)    NOT NULL,
    name        VARCHAR(150)   NOT NULL,
    description VARCHAR(1000),
    unit_price  NUMERIC(12, 2) NOT NULL,
    active      BOOLEAN        NOT NULL DEFAULT TRUE,
    version     BIGINT         NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    CONSTRAINT uq_products_sku UNIQUE (sku),
    CONSTRAINT ck_products_unit_price_positive CHECK (unit_price > 0),
    CONSTRAINT ck_products_name_not_blank CHECK (length(btrim(name)) > 0)
);

CREATE INDEX idx_products_name ON products (lower(name));
