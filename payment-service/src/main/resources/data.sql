INSERT INTO payments
(order_id, amount, payment_status, created_at)
VALUES
(101, 4500.00, 'APPROVED', '2026-12-01 09:30:00');

INSERT INTO payments
(order_id, amount, payment_status, created_at)
VALUES
(102, 7000.00, 'REJECTED', '2026-12-02 11:45:00');

INSERT INTO payments
(order_id, amount, payment_status, created_at)
VALUES
(103, 5000.00, 'APPROVED', '2026-12-03 14:20:00');

INSERT INTO payments
(order_id, amount, payment_status, created_at)
VALUES
(104, 5000.01, 'REJECTED', '2026-12-04 16:10:00');

INSERT INTO payments
(order_id, amount, payment_status, created_at)
VALUES
(105, 1.00, 'APPROVED', '2026-12-05 18:30:00');