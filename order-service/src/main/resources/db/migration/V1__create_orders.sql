CREATE TABLE orders (
                        id           BIGSERIAL PRIMARY KEY,
                        customer_id  BIGINT        NOT NULL,
                        status       VARCHAR(20)   NOT NULL,
                        total        NUMERIC(12,2) NOT NULL CHECK (total >= 0),
                        created_time TIMESTAMPTZ   NOT NULL DEFAULT now()
);