-- Girar Market
-- Migration 001: Online order status tracking
-- Select the intended database before executing.
-- Back up the database before applying this migration.
-- Execute only once per database.
-- Existing orders will initially receive NEW.
-- Review historical orders separately before POS activation.

ALTER TABLE orders
    ADD COLUMN status VARCHAR(20)
        NOT NULL DEFAULT 'NEW',

    ADD COLUMN status_updated_at DATETIME
        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    ADD COLUMN status_updated_by INT
        NULL DEFAULT NULL,

    ADD CONSTRAINT chk_order_status
        CHECK (status IN (
            'NEW',
            'ACCEPTED',
            'PREPARING',
            'READY',
            'COMPLETED'
        )),

    ADD CONSTRAINT fk_order_status_updated_by
        FOREIGN KEY (status_updated_by)
        REFERENCES users(user_id),

    ADD INDEX idx_orders_status (status);
