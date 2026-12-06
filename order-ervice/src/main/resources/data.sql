INSERT INTO users (username, password_hash, role) VALUES
('alice', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'CUSTOMER'),
('bob', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'CUSTOMER'),
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN');

INSERT INTO orders (customer_username, product_name, quantity, amount, status, payment_id, created_at, updated_at, version) VALUES
('alice', 'Mechanical Keyboard', 1, 2500.00, 'CONFIRMED', 1001, DATEADD('MINUTE', -30, CURRENT_TIMESTAMP), DATEADD('MINUTE', -30, CURRENT_TIMESTAMP), 0),
('alice', '4K Monitor', 1, 12000.00, 'PAYMENT_REJECTED', 1002, DATEADD('MINUTE', -25, CURRENT_TIMESTAMP), DATEADD('MINUTE', -25, CURRENT_TIMESTAMP), 0),
('bob', 'USB-C Hub', 2, 1800.00, 'PAYMENT_PENDING', NULL, DATEADD('MINUTE', -20, CURRENT_TIMESTAMP), DATEADD('MINUTE', -20, CURRENT_TIMESTAMP), 0);
