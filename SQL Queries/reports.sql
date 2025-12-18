USE restaurant_db;

-- Top products by quantity
SELECT
  p.name,
  SUM(oi.quantity) AS qty_sold,
  SUM(oi.quantity * oi.unit_price) AS revenue
FROM order_items oi
JOIN products p ON p.product_id = oi.product_id
GROUP BY p.product_id, p.name
ORDER BY qty_sold DESC
LIMIT 10;

-- Top products by revenue
SELECT
  p.name,
  SUM(oi.quantity * oi.unit_price) AS revenue
FROM order_items oi
JOIN products p ON p.product_id = oi.product_id
GROUP BY p.product_id, p.name
ORDER BY revenue DESC
LIMIT 10;

-- Revenue by day
SELECT
  DATE(o.order_datetime) AS day,
  SUM(o.order_total) AS revenue
FROM orders o
WHERE DATE(o.order_datetime)
  BETWEEN '2019-01-01' AND '2025-12-31'
GROUP BY DATE(o.order_datetime)
ORDER BY day;
