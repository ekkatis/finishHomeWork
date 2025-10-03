INSERT INTO order_status (status_name)
VALUES
('Pending'),
('Shipped'),
('Delivered'),
('Canceled'),
('Returned'),
('Processing'),
('On Hold'),
('Completed'),
('Refunded'),
('Awaiting Payment'),
('Partially Shipped'),
('Out of Stock'),
('Awaiting Confirmation'),
('Backordered'),
('In Transit'),
('Delivered to Carrier'),
('In Progress'),
('Not Processed'),
('Awaiting Shipment'),
('Failed');

SELECT * FROM order_status;