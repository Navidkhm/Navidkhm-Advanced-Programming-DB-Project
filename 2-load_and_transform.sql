-- 2-load_and_transform.sql

USE restaurant_db;


DROP TABLE IF EXISTS staging_orders_raw;
DROP TABLE IF EXISTS staging_products_price_raw;

CREATE TABLE staging_orders_raw (
  order_id INT,
  order_date_str VARCHAR(32),
  item_name VARCHAR(255),
  quantity INT,
  product_price DECIMAL(10,2),
  total_products INT
);

CREATE TABLE staging_products_price_raw (
  item_name VARCHAR(255),
  product_price DECIMAL(10,2)
);

-- 1) Load orders CSV
-- You have to replace the file path with your absolute local path.
LOAD DATA LOCAL INFILE '/Users/navid/Desktop/Gisma/Courses/Advancec-programming/Advanced Programming & DB Project/restaurant-2-orders 2.csv'
INTO TABLE staging_orders_raw
FIELDS TERMINATED BY ','
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(@order_id, @order_date_str, @item_name, @quantity, @product_price, @total_products)
SET
  order_id       = NULLIF(@order_id, ''),
  order_date_str = NULLIF(@order_date_str, ''),
  item_name      = NULLIF(@item_name, ''),
  quantity       = NULLIF(@quantity, ''),
  product_price  = NULLIF(@product_price, ''),
  total_products = NULLIF(@total_products, '');

-- 2) Load products-price CSV
LOAD DATA LOCAL INFILE '/Users/navid/Desktop/Gisma/Courses/Advancec-programming/Advanced Programming & DB Project/restaurant-2-products-price.csv'
INTO TABLE staging_products_price_raw
FIELDS TERMINATED BY ','
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(@item_name, @product_price)
SET
  item_name = NULLIF(@item_name, ''),
  product_price = NULLIF(@product_price, '');

-- 3) Build products table from the orders CSV 
INSERT INTO products (name, base_price)
SELECT
  s.item_name,
  MAX(s.product_price) AS base_price
FROM staging_orders_raw s
WHERE s.item_name IS NOT NULL
GROUP BY s.item_name
ON DUPLICATE KEY UPDATE base_price = VALUES(base_price);

-- 4) Insert orders (header)
INSERT INTO orders (order_id, order_datetime, total_products, order_total)
SELECT
  s.order_id,
  STR_TO_DATE(s.order_date_str, '%d/%m/%Y %H:%i') AS order_datetime,
  MAX(s.total_products) AS total_products,
  0 AS order_total
FROM staging_orders_raw s
WHERE s.order_id IS NOT NULL
GROUP BY s.order_id, STR_TO_DATE(s.order_date_str, '%d/%m/%Y %H:%i')
ON DUPLICATE KEY UPDATE
  total_products = VALUES(total_products);

-- 5) Insert order_items (aggregate duplicates inside one order)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT
  s.order_id,
  p.product_id,
  SUM(s.quantity) AS quantity,
  MAX(s.product_price) AS unit_price
FROM staging_orders_raw s
JOIN products p ON p.name = s.item_name
WHERE s.order_id IS NOT NULL
GROUP BY s.order_id, p.product_id;

-- 6) Update orders.order_total from line items
UPDATE orders o
JOIN (
  SELECT order_id, SUM(line_total) AS computed_total
  FROM order_items
  GROUP BY order_id
) x ON x.order_id = o.order_id
SET o.order_total = x.computed_total;
