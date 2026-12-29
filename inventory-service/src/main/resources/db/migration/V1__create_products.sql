CREATE TABLE products (
                          id      BIGSERIAL PRIMARY KEY,
                          name    VARCHAR(150)  NOT NULL,
                          price   NUMERIC(12,2) NOT NULL CHECK (price >= 0),
                          stock   INT           NOT NULL CHECK (stock >= 0),
                          version BIGINT        NOT NULL DEFAULT 0
);