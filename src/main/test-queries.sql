SELECT
    o.id AS order_id,
    o.order_date,
    o.quantity,
    c.first_name,
    c.last_name,
    c.email,
    os.status_name
FROM orders o
JOIN customer c ON o.customer_id = c.id
JOIN order_status os ON o.status_id = os.id
ORDER BY o.order_date DESC;


SELECT
    c.first_name,
    c.last_name,
    os.status_name,
    COUNT(o.id) AS total_orders
FROM orders o
JOIN customer c ON o.customer_id = c.id
JOIN order_status os ON o.status_id = os.id
GROUP BY c.first_name, c.last_name, os.status_name
ORDER BY total_orders DESC;


SELECT
    c.first_name,
    c.last_name,
    COUNT(o.id) AS october_orders
FROM customer c
LEFT JOIN orders o ON c.id = o.customer_id
WHERE o.order_date >= '2025-10-01' AND o.order_date < '2025-11-01'
GROUP BY c.first_name, c.last_name
ORDER BY october_orders DESC;


SELECT
    o.id AS order_id,
    o.product_id,
    o.quantity,
    os.status_name
FROM orders o
JOIN order_status os ON o.status_id = os.id
WHERE o.quantity > 0 AND os.status_name = 'Delivered'
ORDER BY o.order_date DESC;


SELECT DISTINCT
    c.first_name,
    c.last_name,
    c.email
FROM customer c
JOIN orders o ON c.id = o.customer_id
JOIN order_status os ON o.status_id = os.id
WHERE os.status_name = 'Pending';



UPDATE orders
SET status_id = (SELECT id FROM order_status WHERE status_name = 'Shipped')
WHERE order_date = '2025-10-01' AND status_id != (SELECT id FROM order_status WHERE status_name = 'Shipped');


UPDATE customer
SET phone = '555-0201'
WHERE id = 1;


UPDATE orders
SET quantity = quantity + 10
WHERE status_id = (SELECT id FROM order_status WHERE status_name = 'Processing');


DELETE FROM orders
WHERE quantity < 1;


DELETE FROM customer
WHERE id = 5;
