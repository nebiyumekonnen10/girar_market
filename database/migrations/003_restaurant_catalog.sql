START TRANSACTION;

INSERT INTO categories (name, description)
SELECT 'Restaurant', 'Freshly prepared Ethiopian meals, drinks and sides'
WHERE NOT EXISTS (
    SELECT 1 FROM categories WHERE name = 'Restaurant'
);

SET @restaurant_category = (
    SELECT MIN(category_id)
    FROM categories
    WHERE name = 'Restaurant'
);

INSERT INTO products
(
    name,
    price,
    category_id,
    description,
    subcategory,
    stock,
    featured,
    product_type,
    menu_code
)
VALUES
('Tibs', 14.00, @restaurant_category,
 'Build your own Tibs platter', 'Platters',
 999, 0, 'RESTAURANT', 'PLATTER_TIBS'),

('Vegetarian', 14.00, @restaurant_category,
 'Build your own vegetarian platter', 'Platters',
 999, 0, 'RESTAURANT', 'PLATTER_VEGETARIAN'),

('Meat Combo', 14.00, @restaurant_category,
 'Build your own meat combination', 'Platters',
 999, 0, 'RESTAURANT', 'PLATTER_MEAT_COMBO'),

('Girar Combo', 14.00, @restaurant_category,
 'Build your own Girar combination', 'Platters',
 999, 0, 'RESTAURANT', 'PLATTER_GIRAR_COMBO'),

('Coca-Cola', 3.00, @restaurant_category,
 'Choose your drink size', 'Drinks',
 999, 0, 'RESTAURANT', 'DRINK_COCA_COLA'),

('Sprite', 3.00, @restaurant_category,
 'Choose your drink size', 'Drinks',
 999, 0, 'RESTAURANT', 'DRINK_SPRITE'),

('Fanta', 3.00, @restaurant_category,
 'Choose your drink size', 'Drinks',
 999, 0, 'RESTAURANT', 'DRINK_FANTA'),

('Extra Injera', 2.50, @restaurant_category,
 'Traditional Ethiopian flatbread', 'Sides',
 999, 0, 'RESTAURANT', 'SIDE_EXTRA_INJERA'),

('Sambusa', 4.00, @restaurant_category,
 'Savory pastry', 'Sides',
 999, 0, 'RESTAURANT', 'SIDE_SAMBUSA'),

('House Salad', 4.50, @restaurant_category,
 'Fresh house salad', 'Sides',
 999, 0, 'RESTAURANT', 'SIDE_HOUSE_SALAD'),

('Shiro', 6.00, @restaurant_category,
 'Traditional Ethiopian chickpea stew', 'Sides',
 999, 0, 'RESTAURANT', 'SIDE_SHIRO');

COMMIT;

SELECT product_id, name, price, menu_code
FROM products
WHERE product_type = 'RESTAURANT'
ORDER BY product_id;