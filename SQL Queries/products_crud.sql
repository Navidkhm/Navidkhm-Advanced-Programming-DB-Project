USE restaurant_db;

-- CREATE
INSERT INTO products (name, base_price)
VALUES ('Chicken Curry sql injected', 9.50);


-- READ (all products)
SELECT * FROM products;

-- READ (single product)
SELECT * FROM products
WHERE product_id = 1;

-- UPDATE (change price)
UPDATE products
SET base_price = 10.00
WHERE product_id = 1;

-- DELETE (delete an unused product because of foreign key we cannot just delete a product so I create an unused one)
INSERT INTO products (name, base_price)
VALUES ('Temp Product To Delete', 1.00)
ON DUPLICATE KEY UPDATE base_price = VALUES(base_price);

DELETE FROM products
WHERE name = 'Temp Product To Delete';

