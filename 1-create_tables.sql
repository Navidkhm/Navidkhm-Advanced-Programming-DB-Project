-- 1-create_tables.sql

-- DROP TABLE order_items;
-- DROP TABLE orders;
-- DROP TABLE products;

CREATE DATABASE IF NOT EXISTS restaurant_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE restaurant_db;

-- Products master
CREATE TABLE IF NOT EXISTS products (
  product_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  base_price DECIMAL(10,2) NOT NULL,
  CONSTRAINT uq_products_name UNIQUE (name),
  CONSTRAINT chk_products_price CHECK (base_price >= 0)
);

-- Orders header
CREATE TABLE IF NOT EXISTS orders (
  order_id INT PRIMARY KEY,
  order_datetime DATETIME NOT NULL,
  total_products INT NULL,
  order_total DECIMAL(12,2) NOT NULL DEFAULT 0,
  status VARCHAR(30) NOT NULL DEFAULT 'Pending',
  CONSTRAINT chk_orders_total_products CHECK (total_products IS NULL OR total_products >= 0),
  CONSTRAINT chk_orders_total CHECK (order_total >= 0)
);

-- Order line items
CREATE TABLE IF NOT EXISTS order_items (
  order_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  quantity INT NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  line_total DECIMAL(12,2) AS (quantity * unit_price) STORED,

  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
    REFERENCES orders(order_id)
    ON DELETE CASCADE,

  CONSTRAINT fk_order_items_product FOREIGN KEY (product_id)
    REFERENCES products(product_id),

  CONSTRAINT chk_order_items_qty CHECK (quantity > 0),
  CONSTRAINT chk_order_items_price CHECK (unit_price >= 0)
);

-- Helpful indexes
CREATE INDEX idx_orders_datetime ON orders(order_datetime);
CREATE INDEX idx_order_items_order_id ON order_items(order_id);
CREATE INDEX idx_order_items_product_id ON order_items(product_id);
