USE restaurant_db;

-- CREATE (Order + Items)
START TRANSACTION;

INSERT INTO orders (order_id, order_datetime, total_products, order_total, status)
VALUES (90001, NOW(), 3, 22.00, 'Pending');

INSERT INTO order_items (order_id, product_id, quantity, unit_price)
VALUES
  (90001, 1, 2, 9.50),  
  (90001, 2, 1, 3.00); 

COMMIT;

-- READ (Order header)
SELECT * FROM orders
WHERE order_id = 90001;

-- READ (Order with items)
SELECT
  o.order_id,
  o.order_datetime,
  o.status,
  p.name AS product_name,
  oi.quantity,
  oi.unit_price,
  oi.line_total
FROM orders o
JOIN order_items oi ON o.order_id = oi.order_id
JOIN products p ON p.product_id = oi.product_id
WHERE o.order_id = 90001;

-- UPDATE (status change)
UPDATE orders
SET status = 'Completed'
WHERE order_id = 90001;


-- DELETE (Order)
DELETE FROM orders
WHERE order_id = 90001;

