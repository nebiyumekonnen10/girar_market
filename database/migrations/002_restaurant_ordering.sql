-- Restaurant ordering support.
-- Apply once after 001_order_status.sql.
-- Back up the target database before execution.

ALTER TABLE products
    ADD COLUMN product_type VARCHAR(20) NOT NULL DEFAULT 'GROCERY',
    ADD COLUMN menu_code VARCHAR(50) NULL,
    ADD CONSTRAINT uq_product_menu_code UNIQUE (menu_code),
    ADD CONSTRAINT chk_product_type
        CHECK (product_type IN ('GROCERY', 'RESTAURANT'));

ALTER TABLE shopping_cart
    ADD COLUMN variant_key VARCHAR(64) NOT NULL DEFAULT '',
    ADD COLUMN customization TEXT NULL,
    ADD COLUMN custom_unit_price DECIMAL(10,2) NULL,
    ADD CONSTRAINT uq_cart_user_product_variant
        UNIQUE (user_id, product_id, variant_key);

ALTER TABLE shopping_cart
    DROP INDEX uq_cart_user_product;

ALTER TABLE order_line_items
    ADD COLUMN customization TEXT NULL;