CREATE TABLE products
(
    id          UUID PRIMARY KEY,
    sku         VARCHAR(50) UNIQUE NOT NULL,
    name        VARCHAR(150)       NOT NULL,
    description TEXT,
    price       NUMERIC(12, 2)     NOT NULL CHECK (price > 0),
    created_at  TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ
);

CREATE TABLE stock
(
    product_id UUID PRIMARY KEY,
    quantity   INTEGER NOT NULL DEFAULT 0 CHECK ( quantity >= 0 ),
    version    BIGINT NOT NULL DEFAULT 0
        CONSTRAINT fk_product_id FOREIGN KEY (product_id)
                   REFERENCES products(id)
);