INSERT INTO category (name, description) VALUES
('饮料', '各种饮品'),
('零食', '休闲食品');

INSERT INTO product (name, stock, category_id) VALUES
('可乐', 100, 1),
('薯片', 50, 2),
('雪碧', 80, 1);

INSERT INTO outbound_record (product_id, quantity, out_time, operator) VALUES
(1, 10, '2025-04-01 10:00:00', '张三'),
(1, 5, '2025-04-02 11:30:00', '李四'),
(2, 8, '2025-04-03 09:15:00', '张三');
