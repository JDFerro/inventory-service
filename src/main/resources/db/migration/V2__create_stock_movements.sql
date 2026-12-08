-- Stock movements: an append-only record of every quantity entered or removed for a product.
-- Each row stores the POSITIVE quantity of that movement; its type decides whether it adds
-- (RECEIPT, ADJUSTMENT_INCREASE) or removes (ISSUE, ADJUSTMENT_DECREASE) stock.
-- Current stock = sum of the additions minus sum of the removals. Rows are never updated or
-- deleted, which gives a full audit trail and lets stock be increased at any time without
-- touching the product row.

CREATE TABLE stock_movements (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id    BIGINT       NOT NULL,
    movement_type VARCHAR(30)  NOT NULL,
    quantity      INTEGER      NOT NULL,
    reason        VARCHAR(255),
    reference     VARCHAR(100),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_stock_movements_product
        FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT,
    CONSTRAINT ck_stock_movements_type
        CHECK (movement_type IN ('RECEIPT', 'ISSUE', 'ADJUSTMENT_INCREASE', 'ADJUSTMENT_DECREASE')),
    CONSTRAINT ck_stock_movements_quantity_positive CHECK (quantity > 0)
);

CREATE INDEX idx_stock_movements_product_created ON stock_movements (product_id, created_at DESC);
