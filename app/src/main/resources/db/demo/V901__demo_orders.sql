-- ĐƠN BÁN MẪU 60 NGÀY GẦN NHẤT – chỉ nạp với profile demo (CSDL qlbh_demo). KHÔNG dùng cho cửa hàng thật.
-- Sinh bởi scripts/gen_demo_orders.py – KHÔNG sửa tay (xem chú thích đầu script).
-- Mỗi đơn: INSERT đơn -> @o = id vừa tạo -> INSERT từng món -> trừ tồn + ghi sổ kho SALE -> sinh mã đơn.

-- Đẩy ngày 'tồn đầu kỳ' về trước 61 ngày để sổ kho đúng thứ tự thời gian
UPDATE stock_movement SET created_at = TIMESTAMP(CURDATE() - INTERVAL 61 DAY, '07:00:00') WHERE movement_type = 'OPENING';
UPDATE product SET created_at = TIMESTAMP(CURDATE() - INTERVAL 61 DAY, '07:00:00'), updated_at = TIMESTAMP(CURDATE() - INTERVAL 61 DAY, '07:00:00');

-- Đơn 60 ngày trước, 13h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 60 DAY, '13:05:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Khách lẻ (nợ)', 570000, 0, 570000, 'CASH', 'PARTIAL', 171000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 60 DAY, '13:05:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 35000, cost_price, 35000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 60 DAY, '13:05:00') FROM product WHERE code = 'SP010';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 245000, cost_price, 490000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 60 DAY, '13:05:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 60 DAY, '13:05:00') FROM product WHERE code = 'SP001';

-- Đơn 59 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '08:39:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Tuấn', 750000, 0, 750000, 'CASH', 'PARTIAL', 225000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '08:39:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 750000, cost_price, 750000 FROM product WHERE code = 'SP031';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP031';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '08:39:00') FROM product WHERE code = 'SP031';

-- Đơn 59 ngày trước, 17h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '17:31:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Hùng (xây dựng)', 905000, 0, 905000, 'CASH', 'PAID', 905000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '17:31:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 59000, cost_price, 59000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '17:31:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 846000, cost_price, 846000 FROM product WHERE code = 'SP027';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP027';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '17:31:00') FROM product WHERE code = 'SP027';

-- Đơn 59 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '19:30:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Tuấn', 180000, 0, 180000, 'CASH', 'PARTIAL', 54000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '19:30:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 59 DAY, '19:30:00') FROM product WHERE code = 'SP039';

-- Đơn 58 ngày trước, 9h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '09:47:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chị Hoa', 214000, 0, 214000, 'CASH', 'PAID', 214000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '09:47:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 119000, cost_price, 119000 FROM product WHERE code = 'SP011';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP011';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '09:47:00') FROM product WHERE code = 'SP011';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '09:47:00') FROM product WHERE code = 'SP032';

-- Đơn 58 ngày trước, 19h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '19:13:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Hùng (xây dựng)', 2300000, 0, 2300000, 'TRANSFER', 'PAID', 2300000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '19:13:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1650000, cost_price, 1650000 FROM product WHERE code = 'SP037';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP037';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '19:13:00') FROM product WHERE code = 'SP037';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP029';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP029';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '19:13:00') FROM product WHERE code = 'SP029';

-- Đơn 58 ngày trước, 21h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '21:26:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chị Hoa', 10000, 0, 10000, 'TRANSFER', 'PARTIAL', 3000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '21:26:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 5000, cost_price, 10000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 58 DAY, '21:26:00') FROM product WHERE code = 'SP005';

-- Đơn 57 ngày trước, 10h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '10:18:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 1045000, 0, 1045000, 'CASH', 'PAID', 1045000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '10:18:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 45000, cost_price, 90000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '10:18:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '10:18:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 890000, cost_price, 890000 FROM product WHERE code = 'SP027';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP027';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '10:18:00') FROM product WHERE code = 'SP027';

-- Đơn 57 ngày trước, 17h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '17:08:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 3490000, 10000, 3480000, 'TRANSFER', 'PAID', 3480000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '17:08:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 2200000, cost_price, 2200000 FROM product WHERE code = 'SP034';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP034';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '17:08:00') FROM product WHERE code = 'SP034';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 320000, cost_price, 640000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '17:08:00') FROM product WHERE code = 'SP041';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP035';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP035';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '17:08:00') FROM product WHERE code = 'SP035';

-- Đơn 57 ngày trước, 20h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '20:50:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 838000, 0, 838000, 'TRANSFER', 'PAID', 838000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '20:50:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 90000, cost_price, 270000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '20:50:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 142000, cost_price, 568000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '20:50:00') FROM product WHERE code = 'SP046';

-- Đơn 57 ngày trước, 21h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '21:01:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Khách lẻ (nợ)', 230000, 0, 230000, 'CASH', 'UNPAID', 0, 'Mua chịu, cuối tháng trả', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '21:01:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP009';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP009';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '21:01:00') FROM product WHERE code = 'SP009';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 35000, cost_price, 35000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 57 DAY, '21:01:00') FROM product WHERE code = 'SP010';

-- Đơn 56 ngày trước, 11h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '11:28:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Dũng (thợ điện)', 209000, 0, 209000, 'TRANSFER', 'PAID', 209000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '11:28:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 43000, cost_price, 129000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '11:28:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 8000, cost_price, 80000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '11:28:00') FROM product WHERE code = 'SP012';

-- Đơn 56 ngày trước, 20h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '20:30:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 65000, 0, 65000, 'TRANSFER', 'PAID', 65000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '20:30:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 56 DAY, '20:30:00') FROM product WHERE code = 'SP016';

-- Đơn 55 ngày trước, 7h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '07:57:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Tuấn', 480000, 0, 480000, 'CASH', 'PAID', 480000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '07:57:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '07:57:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 150000, cost_price, 300000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '07:57:00') FROM product WHERE code = 'SP046';

-- Đơn 55 ngày trước, 12h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '12:09:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Tuấn', 450000, 0, 450000, 'CASH', 'PAID', 450000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '12:09:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 150000, cost_price, 450000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '12:09:00') FROM product WHERE code = 'SP046';

-- Đơn 55 ngày trước, 15h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '15:54:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Khách lẻ (nợ)', 181000, 0, 181000, 'TRANSFER', 'PARTIAL', 54000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '15:54:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 25000, cost_price, 50000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '15:54:00') FROM product WHERE code = 'SP047';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 5000, cost_price, 50000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '15:54:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 8000, cost_price, 16000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '15:54:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP009';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP009';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 55 DAY, '15:54:00') FROM product WHERE code = 'SP009';

-- Đơn 54 ngày trước, 15h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '15:38:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Dũng (thợ điện)', 270000, 0, 270000, 'CASH', 'PAID', 270000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '15:38:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 90000, cost_price, 270000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '15:38:00') FROM product WHERE code = 'SP032';

-- Đơn 54 ngày trước, 16h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '16:38:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 763000, 0, 763000, 'TRANSFER', 'PARTIAL', 229000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '16:38:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 62000, cost_price, 186000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '16:38:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 233000, cost_price, 466000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '16:38:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '16:38:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 33000, cost_price, 66000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 54 DAY, '16:38:00') FROM product WHERE code = 'SP010';

-- Đơn 53 ngày trước, 10h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '10:18:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 100000, 0, 100000, 'CASH', 'PAID', 100000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '10:18:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 25000, cost_price, 100000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '10:18:00') FROM product WHERE code = 'SP047';

-- Đơn 53 ngày trước, 17h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '17:48:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 72000, 0, 72000, 'CASH', 'PAID', 72000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '17:48:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 24000, cost_price, 72000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '17:48:00') FROM product WHERE code = 'SP047';

-- Đơn 53 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '18:11:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Tuấn', 960000, 0, 960000, 'CASH', 'PAID', 960000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '18:11:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '18:11:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '18:11:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '18:11:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 320000, cost_price, 640000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 53 DAY, '18:11:00') FROM product WHERE code = 'SP041';

-- Đơn 52 ngày trước, 7h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '07:24:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 226000, 0, 226000, 'CASH', 'PAID', 226000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '07:24:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 65000, cost_price, 130000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '07:24:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 48000, cost_price, 96000 FROM product WHERE code = 'SP006';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP006';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '07:24:00') FROM product WHERE code = 'SP006';

-- Đơn 52 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '18:40:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 290000, 0, 290000, 'CASH', 'PAID', 290000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '18:40:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '18:40:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 155000, cost_price, 155000 FROM product WHERE code = 'SP003';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP003';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '18:40:00') FROM product WHERE code = 'SP003';

-- Đơn 52 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '19:20:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 2480000, 0, 2480000, 'CASH', 'PAID', 2480000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '19:20:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 850000, cost_price, 850000 FROM product WHERE code = 'SP036';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP036';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '19:20:00') FROM product WHERE code = 'SP036';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 245000, cost_price, 980000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '19:20:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP007';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP007';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 52 DAY, '19:20:00') FROM product WHERE code = 'SP007';

-- Đơn 51 ngày trước, 14h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 51 DAY, '14:33:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chị Hoa', 40000, 0, 40000, 'CASH', 'PAID', 40000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 51 DAY, '14:33:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 51 DAY, '14:33:00') FROM product WHERE code = 'SP012';

-- Đơn 51 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 51 DAY, '19:44:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 50000, 0, 50000, 'CASH', 'PAID', 50000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 51 DAY, '19:44:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 5000, cost_price, 50000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 51 DAY, '19:44:00') FROM product WHERE code = 'SP005';

-- Đơn 50 ngày trước, 12h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '12:50:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Dũng (thợ điện)', 820000, 0, 820000, 'TRANSFER', 'PAID', 820000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '12:50:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 820000, cost_price, 820000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '12:50:00') FROM product WHERE code = 'SP008';

-- Đơn 50 ngày trước, 13h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '13:17:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 1663000, 0, 1663000, 'TRANSFER', 'PAID', 1663000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '13:17:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 62000, cost_price, 124000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '13:17:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 779000, cost_price, 779000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '13:17:00') FROM product WHERE code = 'SP008';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '13:17:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 180000, cost_price, 720000 FROM product WHERE code = 'SP044';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP044';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '13:17:00') FROM product WHERE code = 'SP044';

-- Đơn 50 ngày trước, 15h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '15:36:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 86000, 0, 86000, 'CASH', 'PAID', 86000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '15:36:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 43000, cost_price, 86000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '15:36:00') FROM product WHERE code = 'SP001';

-- Đơn 50 ngày trước, 18h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '18:40:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Dũng (thợ điện)', 210000, 0, 210000, 'CASH', 'PAID', 210000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '18:40:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '18:40:00') FROM product WHERE code = 'SP004';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 50 DAY, '18:40:00') FROM product WHERE code = 'SP016';

-- Đơn 49 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '08:15:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 257000, 0, 257000, 'TRANSFER', 'PAID', 257000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '08:15:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '08:15:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP009';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP009';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '08:15:00') FROM product WHERE code = 'SP009';

-- Đơn 49 ngày trước, 9h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '09:19:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Tuấn', 387000, 0, 387000, 'TRANSFER', 'PAID', 387000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '09:19:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 95000, cost_price, 285000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '09:19:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 48000, cost_price, 96000 FROM product WHERE code = 'SP006';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP006';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '09:19:00') FROM product WHERE code = 'SP006';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 3000, cost_price, 6000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '09:19:00') FROM product WHERE code = 'SP004';

-- Đơn 49 ngày trước, 12h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '12:00:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Dũng (thợ điện)', 225000, 0, 225000, 'TRANSFER', 'PAID', 225000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '12:00:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '12:00:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '12:00:00') FROM product WHERE code = 'SP039';

-- Đơn 49 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '19:52:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Tuấn', 922000, 0, 922000, 'CASH', 'PAID', 922000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '19:52:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 618000, cost_price, 618000 FROM product WHERE code = 'SP007';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP007';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '19:52:00') FROM product WHERE code = 'SP007';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP028';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP028';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 49 DAY, '19:52:00') FROM product WHERE code = 'SP028';

-- Đơn 48 ngày trước, 16h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 48 DAY, '16:46:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 62000, 0, 62000, 'TRANSFER', 'PAID', 62000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 48 DAY, '16:46:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 48 DAY, '16:46:00') FROM product WHERE code = 'SP002';

-- Đơn 48 ngày trước, 17h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 48 DAY, '17:54:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chị Hoa', 62000, 0, 62000, 'CASH', 'PAID', 62000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 48 DAY, '17:54:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 48 DAY, '17:54:00') FROM product WHERE code = 'SP002';

-- Đơn 47 ngày trước, 10h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '10:34:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chị Hoa', 1348000, 0, 1348000, 'CASH', 'PAID', 1348000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '10:34:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 46000, cost_price, 46000 FROM product WHERE code = 'SP006';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP006';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '10:34:00') FROM product WHERE code = 'SP006';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 43000, cost_price, 86000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '10:34:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 304000, cost_price, 1216000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '10:34:00') FROM product WHERE code = 'SP041';

-- Đơn 47 ngày trước, 12h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '12:17:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 135000, 0, 135000, 'CASH', 'PAID', 135000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '12:17:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '12:17:00') FROM product WHERE code = 'SP015';

-- Đơn 47 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '18:16:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 15000, 0, 15000, 'CASH', 'PAID', 15000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '18:16:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '18:16:00') FROM product WHERE code = 'SP004';

-- Đơn 47 ngày trước, 21h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '21:48:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 155000, 0, 155000, 'CASH', 'PAID', 155000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '21:48:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '21:48:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '21:48:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 25000, cost_price, 50000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 47 DAY, '21:48:00') FROM product WHERE code = 'SP047';

-- Đơn 46 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 46 DAY, '08:26:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Tuấn', 890000, 0, 890000, 'CASH', 'PAID', 890000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 46 DAY, '08:26:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 890000, cost_price, 890000 FROM product WHERE code = 'SP027';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP027';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 46 DAY, '08:26:00') FROM product WHERE code = 'SP027';

-- Đơn 45 ngày trước, 19h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 512000, 0, 512000, 'TRANSFER', 'PAID', 512000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 150000, cost_price, 450000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00') FROM product WHERE code = 'SP002';
-- Đơn này bị huỷ sau đó -> hoàn kho
UPDATE product SET stock_qty = stock_qty + 3 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'CANCEL_SALE', 3, stock_qty, 'SALES_ORDER', @o, CONCAT('Huỷ ', (SELECT code FROM sales_order WHERE id = @o)), TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00') + INTERVAL 1 HOUR FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty + 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'CANCEL_SALE', 1, stock_qty, 'SALES_ORDER', @o, CONCAT('Huỷ ', (SELECT code FROM sales_order WHERE id = @o)), TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00') + INTERVAL 1 HOUR FROM product WHERE code = 'SP002';
UPDATE sales_order SET status = 'CANCELLED', cancelled_at = TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '19:44:00') + INTERVAL 1 HOUR WHERE id = @o;

-- Đơn 45 ngày trước, 21h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '21:29:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 329000, 0, 329000, 'CASH', 'PAID', 329000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '21:29:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 142000, cost_price, 284000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '21:29:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 45 DAY, '21:29:00') FROM product WHERE code = 'SP001';

-- Đơn 44 ngày trước, 9h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '09:35:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Hùng (xây dựng)', 290000, 0, 290000, 'TRANSFER', 'PARTIAL', 87000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '09:35:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 155000, cost_price, 155000 FROM product WHERE code = 'SP003';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP003';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '09:35:00') FROM product WHERE code = 'SP003';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '09:35:00') FROM product WHERE code = 'SP001';

-- Đơn 44 ngày trước, 10h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '10:51:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Tuấn', 1105000, 0, 1105000, 'CASH', 'PAID', 1105000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '10:51:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '10:51:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '10:51:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 820000, cost_price, 820000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '10:51:00') FROM product WHERE code = 'SP008';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 90000, cost_price, 180000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '10:51:00') FROM product WHERE code = 'SP032';

-- Đơn 44 ngày trước, 15h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '15:52:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Dũng (thợ điện)', 745000, 0, 745000, 'CASH', 'PAID', 745000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '15:52:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '15:52:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '15:52:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP017';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP017';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '15:52:00') FROM product WHERE code = 'SP017';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 3000, cost_price, 30000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '15:52:00') FROM product WHERE code = 'SP004';

-- Đơn 44 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '18:50:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 845000, 0, 845000, 'CASH', 'PAID', 845000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '18:50:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '18:50:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 820000, cost_price, 820000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 44 DAY, '18:50:00') FROM product WHERE code = 'SP008';

-- Đơn 43 ngày trước, 9h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '09:10:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 215000, 0, 215000, 'CASH', 'PAID', 215000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '09:10:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '09:10:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 35000, cost_price, 35000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '09:10:00') FROM product WHERE code = 'SP010';

-- Đơn 43 ngày trước, 15h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '15:13:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 138000, 0, 138000, 'CASH', 'PAID', 138000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '15:13:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 45000, cost_price, 90000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '15:13:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 48000, cost_price, 48000 FROM product WHERE code = 'SP006';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP006';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '15:13:00') FROM product WHERE code = 'SP006';

-- Đơn 43 ngày trước, 21h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '21:33:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 715000, 0, 715000, 'CASH', 'PAID', 715000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '21:33:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 45000, cost_price, 90000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '21:33:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 150000, cost_price, 600000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '21:33:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 43 DAY, '21:33:00') FROM product WHERE code = 'SP005';

-- Đơn 42 ngày trước, 9h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 42 DAY, '09:59:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Khách lẻ (nợ)', 1120000, 10000, 1110000, 'CASH', 'PARTIAL', 333000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 42 DAY, '09:59:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 560000, cost_price, 1120000 FROM product WHERE code = 'SP042';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP042';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 42 DAY, '09:59:00') FROM product WHERE code = 'SP042';

-- Đơn 42 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 42 DAY, '19:26:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Khách lẻ (nợ)', 135000, 0, 135000, 'TRANSFER', 'PARTIAL', 40000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 42 DAY, '19:26:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 42 DAY, '19:26:00') FROM product WHERE code = 'SP015';

-- Đơn 41 ngày trước, 10h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '10:09:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 839000, 0, 839000, 'CASH', 'PAID', 839000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '10:09:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '10:09:00') FROM product WHERE code = 'SP004';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 35000, cost_price, 35000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '10:09:00') FROM product WHERE code = 'SP010';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 618000, cost_price, 618000 FROM product WHERE code = 'SP017';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP017';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '10:09:00') FROM product WHERE code = 'SP017';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 171000, cost_price, 171000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '10:09:00') FROM product WHERE code = 'SP039';

-- Đơn 41 ngày trước, 15h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '15:02:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 160000, 0, 160000, 'TRANSFER', 'PAID', 160000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '15:02:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '15:02:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 41 DAY, '15:02:00') FROM product WHERE code = 'SP005';

-- Đơn 40 ngày trước, 8h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '08:15:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 95000, 0, 95000, 'CASH', 'PAID', 95000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '08:15:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '08:15:00') FROM product WHERE code = 'SP032';

-- Đơn 40 ngày trước, 10h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '10:29:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Cô Lan', 75000, 0, 75000, 'CASH', 'PAID', 75000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '10:29:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 25000, cost_price, 75000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '10:29:00') FROM product WHERE code = 'SP047';

-- Đơn 40 ngày trước, 11h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '11:27:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chị Hoa', 320000, 0, 320000, 'TRANSFER', 'PAID', 320000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '11:27:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 320000, cost_price, 320000 FROM product WHERE code = 'SP028';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP028';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '11:27:00') FROM product WHERE code = 'SP028';

-- Đơn 40 ngày trước, 12h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '12:51:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 830000, 0, 830000, 'CASH', 'PAID', 830000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '12:51:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP035';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP035';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '12:51:00') FROM product WHERE code = 'SP035';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 40 DAY, '12:51:00') FROM product WHERE code = 'SP039';

-- Đơn 39 ngày trước, 15h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 39 DAY, '15:40:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Hùng (xây dựng)', 208000, 0, 208000, 'CASH', 'PAID', 208000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 39 DAY, '15:40:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 24000, cost_price, 48000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 39 DAY, '15:40:00') FROM product WHERE code = 'SP047';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 39 DAY, '15:40:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 39 DAY, '15:40:00') FROM product WHERE code = 'SP005';

-- Đơn 38 ngày trước, 12h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '12:21:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Dũng (thợ điện)', 830000, 0, 830000, 'CASH', 'PAID', 830000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '12:21:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP007';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP007';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '12:21:00') FROM product WHERE code = 'SP007';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 90000, cost_price, 180000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '12:21:00') FROM product WHERE code = 'SP032';

-- Đơn 38 ngày trước, 15h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '15:45:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 1030000, 0, 1030000, 'CASH', 'PAID', 1030000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '15:45:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '15:45:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 850000, cost_price, 850000 FROM product WHERE code = 'SP036';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP036';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 38 DAY, '15:45:00') FROM product WHERE code = 'SP036';

-- Đơn 37 ngày trước, 11h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '11:19:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 830000, 0, 830000, 'CASH', 'PAID', 830000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '11:19:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '11:19:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP035';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP035';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '11:19:00') FROM product WHERE code = 'SP035';

-- Đơn 37 ngày trước, 12h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '12:36:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chị Hoa', 2557000, 0, 2557000, 'TRANSFER', 'PAID', 2557000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '12:36:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 560000, cost_price, 560000 FROM product WHERE code = 'SP042';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP042';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '12:36:00') FROM product WHERE code = 'SP042';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1650000, cost_price, 1650000 FROM product WHERE code = 'SP037';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP037';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '12:36:00') FROM product WHERE code = 'SP037';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 43000, cost_price, 43000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '12:36:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP021';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP021';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '12:36:00') FROM product WHERE code = 'SP021';

-- Đơn 37 ngày trước, 18h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '18:11:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Hùng (xây dựng)', 238000, 0, 238000, 'CASH', 'PAID', 238000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '18:11:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 43000, cost_price, 43000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '18:11:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP009';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP009';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 37 DAY, '18:11:00') FROM product WHERE code = 'SP009';

-- Đơn 36 ngày trước, 8h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '08:20:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 124000, 0, 124000, 'CASH', 'PAID', 124000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '08:20:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 62000, cost_price, 124000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '08:20:00') FROM product WHERE code = 'SP002';

-- Đơn 36 ngày trước, 11h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '11:53:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Cô Lan', 580000, 0, 580000, 'CASH', 'PARTIAL', 174000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '11:53:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 90000, cost_price, 90000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '11:53:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 245000, cost_price, 490000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '11:53:00') FROM product WHERE code = 'SP043';

-- Đơn 36 ngày trước, 12h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '12:33:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 9580000, 0, 9580000, 'CASH', 'PAID', 9580000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '12:33:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 8900000, cost_price, 8900000 FROM product WHERE code = 'SP022';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP022';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '12:33:00') FROM product WHERE code = 'SP022';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '12:33:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 618000, cost_price, 618000 FROM product WHERE code = 'SP029';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP029';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 36 DAY, '12:33:00') FROM product WHERE code = 'SP029';

-- Đơn 35 ngày trước, 15h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '15:27:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 3035000, 10000, 3025000, 'CASH', 'PAID', 3025000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '15:27:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1650000, cost_price, 1650000 FROM product WHERE code = 'SP037';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP037';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '15:27:00') FROM product WHERE code = 'SP037';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 95000, cost_price, 285000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '15:27:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 150000, cost_price, 450000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '15:27:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP017';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP017';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '15:27:00') FROM product WHERE code = 'SP017';

-- Đơn 35 ngày trước, 17h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '17:31:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chị Hoa', 6985000, 0, 6985000, 'CASH', 'UNPAID', 0, 'Mua chịu, cuối tháng trả', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '17:31:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 320000, cost_price, 960000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '17:31:00') FROM product WHERE code = 'SP041';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 5900000, cost_price, 5900000 FROM product WHERE code = 'SP013';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP013';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '17:31:00') FROM product WHERE code = 'SP013';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 125000, cost_price, 125000 FROM product WHERE code = 'SP011';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP011';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '17:31:00') FROM product WHERE code = 'SP011';

-- Đơn 35 ngày trước, 20h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '20:06:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Dũng (thợ điện)', 1218000, 0, 1218000, 'CASH', 'PAID', 1218000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '20:06:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 142000, cost_price, 568000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '20:06:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP017';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP017';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 35 DAY, '20:06:00') FROM product WHERE code = 'SP017';

-- Đơn 34 ngày trước, 17h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 34 DAY, '17:52:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Tuấn', 65000, 0, 65000, 'TRANSFER', 'PAID', 65000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 34 DAY, '17:52:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP009';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP009';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 34 DAY, '17:52:00') FROM product WHERE code = 'SP009';

-- Đơn 33 ngày trước, 12h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '12:29:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 490000, 0, 490000, 'CASH', 'PAID', 490000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '12:29:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 245000, cost_price, 490000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '12:29:00') FROM product WHERE code = 'SP043';

-- Đơn 33 ngày trước, 13h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '13:56:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 731000, 0, 731000, 'CASH', 'PAID', 731000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '13:56:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 150000, cost_price, 450000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '13:56:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 62000, cost_price, 186000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '13:56:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '13:56:00') FROM product WHERE code = 'SP032';

-- Đơn 33 ngày trước, 17h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '17:16:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 1065000, 0, 1065000, 'CASH', 'PAID', 1065000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '17:16:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 245000, cost_price, 980000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '17:16:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '17:16:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '17:16:00') FROM product WHERE code = 'SP012';

-- Đơn 33 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '18:50:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 1436000, 0, 1436000, 'CASH', 'PAID', 1436000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '18:50:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 62000, cost_price, 186000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '18:50:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1250000, cost_price, 1250000 FROM product WHERE code = 'SP019';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP019';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 33 DAY, '18:50:00') FROM product WHERE code = 'SP019';

-- Đơn 32 ngày trước, 13h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '13:40:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chị Hoa', 785000, 0, 785000, 'TRANSFER', 'PAID', 785000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '13:40:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 320000, cost_price, 640000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '13:40:00') FROM product WHERE code = 'SP041';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 5000, cost_price, 50000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '13:40:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '13:40:00') FROM product WHERE code = 'SP032';

-- Đơn 32 ngày trước, 16h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '16:28:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 3140000, 0, 3140000, 'CASH', 'PAID', 3140000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '16:28:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 245000, cost_price, 490000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '16:28:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 2650000, cost_price, 2650000 FROM product WHERE code = 'SP024';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP024';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '16:28:00') FROM product WHERE code = 'SP024';

-- Đơn 32 ngày trước, 20h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '20:27:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Cô Lan', 996000, 0, 996000, 'TRANSFER', 'PAID', 996000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '20:27:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP035';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP035';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '20:27:00') FROM product WHERE code = 'SP035';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 142000, cost_price, 284000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '20:27:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 32 DAY, '20:27:00') FROM product WHERE code = 'SP002';

-- Đơn 31 ngày trước, 9h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '09:53:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chị Hoa', 385000, 0, 385000, 'CASH', 'PAID', 385000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '09:53:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '09:53:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 180000, cost_price, 360000 FROM product WHERE code = 'SP044';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP044';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '09:53:00') FROM product WHERE code = 'SP044';

-- Đơn 31 ngày trước, 13h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '13:22:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 808000, 0, 808000, 'CASH', 'PAID', 808000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '13:22:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 808000, cost_price, 808000 FROM product WHERE code = 'SP036';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP036';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 31 DAY, '13:22:00') FROM product WHERE code = 'SP036';

-- Đơn 30 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '08:03:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 479000, 0, 479000, 'TRANSFER', 'PAID', 479000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '08:03:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 125000, cost_price, 125000 FROM product WHERE code = 'SP011';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP011';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '08:03:00') FROM product WHERE code = 'SP011';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 25000, cost_price, 50000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '08:03:00') FROM product WHERE code = 'SP047';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP021';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP021';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '08:03:00') FROM product WHERE code = 'SP021';

-- Đơn 30 ngày trước, 10h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:40:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Tuấn', 821000, 0, 821000, 'CASH', 'UNPAID', 0, 'Mua chịu, cuối tháng trả', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:40:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP029';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP029';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:40:00') FROM product WHERE code = 'SP029';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 171000, cost_price, 171000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '10:40:00') FROM product WHERE code = 'SP039';

-- Đơn 30 ngày trước, 18h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '18:49:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 1050000, 0, 1050000, 'CASH', 'PAID', 1050000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '18:49:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 35000, cost_price, 70000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '18:49:00') FROM product WHERE code = 'SP010';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 245000, cost_price, 980000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 30 DAY, '18:49:00') FROM product WHERE code = 'SP043';

-- Đơn 29 ngày trước, 16h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '16:51:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 211000, 0, 211000, 'CASH', 'PAID', 211000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '16:51:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '16:51:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 62000, cost_price, 186000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '16:51:00') FROM product WHERE code = 'SP002';

-- Đơn 29 ngày trước, 19h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '19:02:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 282000, 0, 282000, 'TRANSFER', 'UNPAID', 0, 'Mua chịu, cuối tháng trả', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '19:02:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '19:02:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '19:02:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 29 DAY, '19:02:00') FROM product WHERE code = 'SP005';

-- Đơn 28 ngày trước, 17h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '17:30:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 900000, 0, 900000, 'CASH', 'PAID', 900000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '17:30:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 8000, cost_price, 80000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '17:30:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 820000, cost_price, 820000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '17:30:00') FROM product WHERE code = 'SP008';

-- Đơn 28 ngày trước, 20h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '20:32:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chị Hoa', 1553000, 0, 1553000, 'CASH', 'PAID', 1553000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '20:32:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '20:32:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 808000, cost_price, 808000 FROM product WHERE code = 'SP036';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP036';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '20:32:00') FROM product WHERE code = 'SP036';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP029';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP029';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 28 DAY, '20:32:00') FROM product WHERE code = 'SP029';

-- Đơn 27 ngày trước, 7h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '07:28:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 1190000, 0, 1190000, 'CASH', 'PAID', 1190000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '07:28:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP029';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP029';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '07:28:00') FROM product WHERE code = 'SP029';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 180000, cost_price, 360000 FROM product WHERE code = 'SP044';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP044';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '07:28:00') FROM product WHERE code = 'SP044';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '07:28:00') FROM product WHERE code = 'SP039';

-- Đơn 27 ngày trước, 13h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '13:34:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 349000, 0, 349000, 'CASH', 'PAID', 349000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '13:34:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '13:34:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '13:34:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 62000, cost_price, 124000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '13:34:00') FROM product WHERE code = 'SP002';

-- Đơn 27 ngày trước, 17h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '17:21:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Cô Lan', 623000, 0, 623000, 'CASH', 'PAID', 623000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '17:21:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP021';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP021';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '17:21:00') FROM product WHERE code = 'SP021';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '17:21:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 62000, cost_price, 124000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 27 DAY, '17:21:00') FROM product WHERE code = 'SP002';

-- Đơn 26 ngày trước, 11h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '11:26:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 379000, 0, 379000, 'CASH', 'PAID', 379000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '11:26:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 25000, cost_price, 75000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '11:26:00') FROM product WHERE code = 'SP047';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '11:26:00') FROM product WHERE code = 'SP041';

-- Đơn 26 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '19:07:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 1124000, 10000, 1114000, 'CASH', 'PAID', 1114000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '19:07:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 48000, cost_price, 144000 FROM product WHERE code = 'SP006';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP006';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '19:07:00') FROM product WHERE code = 'SP006';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 245000, cost_price, 980000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '19:07:00') FROM product WHERE code = 'SP043';

-- Đơn 26 ngày trước, 20h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '20:56:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 11309000, 0, 11309000, 'TRANSFER', 'PAID', 11309000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '20:56:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 150000, cost_price, 150000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '20:56:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 10925000, cost_price, 10925000 FROM product WHERE code = 'SP023';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP023';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '20:56:00') FROM product WHERE code = 'SP023';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 43000, cost_price, 129000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '20:56:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 35000, cost_price, 105000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 26 DAY, '20:56:00') FROM product WHERE code = 'SP010';

-- Đơn 25 ngày trước, 17h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 25 DAY, '17:44:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Hùng (xây dựng)', 9790000, 0, 9790000, 'CASH', 'PAID', 9790000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 25 DAY, '17:44:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 8900000, cost_price, 8900000 FROM product WHERE code = 'SP022';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP022';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 25 DAY, '17:44:00') FROM product WHERE code = 'SP022';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 890000, cost_price, 890000 FROM product WHERE code = 'SP027';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP027';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 25 DAY, '17:44:00') FROM product WHERE code = 'SP027';

-- Đơn 24 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '08:10:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 130000, 0, 130000, 'CASH', 'PAID', 130000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '08:10:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 65000, cost_price, 130000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '08:10:00') FROM product WHERE code = 'SP016';

-- Đơn 24 ngày trước, 11h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '11:22:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 1317000, 10000, 1307000, 'CASH', 'PAID', 1307000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '11:22:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 560000, cost_price, 1120000 FROM product WHERE code = 'SP042';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP042';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '11:22:00') FROM product WHERE code = 'SP042';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '11:22:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 62000, cost_price, 62000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '11:22:00') FROM product WHERE code = 'SP016';

-- Đơn 24 ngày trước, 15h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '15:06:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 339000, 0, 339000, 'CASH', 'PAID', 339000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '15:06:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '15:06:00') FROM product WHERE code = 'SP041';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 35000, cost_price, 35000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 24 DAY, '15:06:00') FROM product WHERE code = 'SP010';

-- Đơn 23 ngày trước, 12h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '12:26:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 110000, 0, 110000, 'CASH', 'PAID', 110000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '12:26:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 45000, cost_price, 45000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '12:26:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '12:26:00') FROM product WHERE code = 'SP016';

-- Đơn 23 ngày trước, 16h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '16:25:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 490000, 0, 490000, 'CASH', 'PAID', 490000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '16:25:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '16:25:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '16:25:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 95000, cost_price, 285000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '16:25:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 25000, cost_price, 100000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '16:25:00') FROM product WHERE code = 'SP047';

-- Đơn 23 ngày trước, 18h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '18:43:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 4850000, 0, 4850000, 'CASH', 'PAID', 4850000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '18:43:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 2200000, cost_price, 2200000 FROM product WHERE code = 'SP034';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP034';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '18:43:00') FROM product WHERE code = 'SP034';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 2650000, cost_price, 2650000 FROM product WHERE code = 'SP024';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP024';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 23 DAY, '18:43:00') FROM product WHERE code = 'SP024';

-- Đơn 22 ngày trước, 10h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '10:58:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 2520000, 10000, 2510000, 'CASH', 'PAID', 2510000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '10:58:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 890000, cost_price, 890000 FROM product WHERE code = 'SP027';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP027';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '10:58:00') FROM product WHERE code = 'SP027';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 245000, cost_price, 980000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '10:58:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP035';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP035';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '10:58:00') FROM product WHERE code = 'SP035';

-- Đơn 22 ngày trước, 19h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '19:42:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Hùng (xây dựng)', 4281000, 0, 4281000, 'CASH', 'PAID', 4281000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '19:42:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 3800000, cost_price, 3800000 FROM product WHERE code = 'SP033';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP033';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '19:42:00') FROM product WHERE code = 'SP033';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 142000, cost_price, 426000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '19:42:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '19:42:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 3000, cost_price, 30000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 22 DAY, '19:42:00') FROM product WHERE code = 'SP004';

-- Đơn 21 ngày trước, 10h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 21 DAY, '10:25:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Tuấn', 195000, 0, 195000, 'CASH', 'UNPAID', 0, 'Mua chịu, cuối tháng trả', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 21 DAY, '10:25:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 21 DAY, '10:25:00') FROM product WHERE code = 'SP016';

-- Đơn 20 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '19:21:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 342000, 0, 342000, 'CASH', 'PARTIAL', 103000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '19:21:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 171000, cost_price, 342000 FROM product WHERE code = 'SP044';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP044';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 20 DAY, '19:21:00') FROM product WHERE code = 'SP044';

-- Đơn 19 ngày trước, 8h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 19 DAY, '08:44:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Hùng (xây dựng)', 30000, 0, 30000, 'CASH', 'UNPAID', 0, 'Mua chịu, cuối tháng trả', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 19 DAY, '08:44:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 3000, cost_price, 30000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 19 DAY, '08:44:00') FROM product WHERE code = 'SP004';

-- Đơn 18 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '08:52:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 515000, 0, 515000, 'CASH', 'PAID', 515000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '08:52:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 65000, cost_price, 195000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '08:52:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 320000, cost_price, 320000 FROM product WHERE code = 'SP021';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP021';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '08:52:00') FROM product WHERE code = 'SP021';

-- Đơn 18 ngày trước, 13h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '13:56:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 865000, 0, 865000, 'CASH', 'PAID', 865000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '13:56:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 35000, cost_price, 35000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '13:56:00') FROM product WHERE code = 'SP010';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '13:56:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP007';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP007';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '13:56:00') FROM product WHERE code = 'SP007';

-- Đơn 18 ngày trước, 17h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '17:19:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 295000, 0, 295000, 'CASH', 'PAID', 295000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '17:19:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 245000, cost_price, 245000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '17:19:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 25000, cost_price, 50000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '17:19:00') FROM product WHERE code = 'SP047';

-- Đơn 18 ngày trước, 20h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '20:35:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Dũng (thợ điện)', 1077000, 0, 1077000, 'CASH', 'PAID', 1077000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '20:35:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 65000, cost_price, 130000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '20:35:00') FROM product WHERE code = 'SP016';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 233000, cost_price, 932000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '20:35:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 18 DAY, '20:35:00') FROM product WHERE code = 'SP004';

-- Đơn 17 ngày trước, 17h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 17 DAY, '17:27:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Tuấn', 400000, 0, 400000, 'CASH', 'PAID', 400000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 17 DAY, '17:27:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 43000, cost_price, 43000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 17 DAY, '17:27:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 17 DAY, '17:27:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 59000, cost_price, 177000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 17 DAY, '17:27:00') FROM product WHERE code = 'SP002';

-- Đơn 16 ngày trước, 8h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '08:39:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 410000, 0, 410000, 'TRANSFER', 'PAID', 410000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '08:39:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 45000, cost_price, 90000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '08:39:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 320000, cost_price, 320000 FROM product WHERE code = 'SP021';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP021';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '08:39:00') FROM product WHERE code = 'SP021';

-- Đơn 16 ngày trước, 12h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '12:21:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 1095000, 0, 1095000, 'CASH', 'PAID', 1095000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '12:21:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 320000, cost_price, 960000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '12:21:00') FROM product WHERE code = 'SP041';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '12:21:00') FROM product WHERE code = 'SP015';

-- Đơn 16 ngày trước, 15h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '15:28:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Chú Bình', 1825000, 10000, 1815000, 'TRANSFER', 'PAID', 1815000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '15:28:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '15:28:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1650000, cost_price, 1650000 FROM product WHERE code = 'SP037';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP037';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '15:28:00') FROM product WHERE code = 'SP037';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 16 DAY, '15:28:00') FROM product WHERE code = 'SP015';

-- Đơn 15 ngày trước, 14h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '14:17:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Dũng (thợ điện)', 633000, 0, 633000, 'CASH', 'PARTIAL', 190000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '14:17:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 618000, cost_price, 618000 FROM product WHERE code = 'SP017';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP017';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '14:17:00') FROM product WHERE code = 'SP017';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '14:17:00') FROM product WHERE code = 'SP004';

-- Đơn 15 ngày trước, 21h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '21:58:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 1665000, 10000, 1655000, 'CASH', 'PAID', 1655000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '21:58:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 890000, cost_price, 890000 FROM product WHERE code = 'SP027';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP027';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '21:58:00') FROM product WHERE code = 'SP027';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '21:58:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 320000, cost_price, 640000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 15 DAY, '21:58:00') FROM product WHERE code = 'SP041';

-- Đơn 14 ngày trước, 15h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 14 DAY, '15:08:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 150000, 0, 150000, 'CASH', 'PAID', 150000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 14 DAY, '15:08:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 14 DAY, '15:08:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 14 DAY, '15:08:00') FROM product WHERE code = 'SP004';

-- Đơn 13 ngày trước, 21h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 13 DAY, '21:59:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 234000, 0, 234000, 'CASH', 'PAID', 234000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 13 DAY, '21:59:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 171000, cost_price, 171000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 13 DAY, '21:59:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 24000, cost_price, 48000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 13 DAY, '21:59:00') FROM product WHERE code = 'SP047';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 13 DAY, '21:59:00') FROM product WHERE code = 'SP004';

-- Đơn 12 ngày trước, 12h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '12:41:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 25000, 0, 25000, 'TRANSFER', 'PAID', 25000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '12:41:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '12:41:00') FROM product WHERE code = 'SP005';
-- Đơn này bị huỷ sau đó -> hoàn kho
UPDATE product SET stock_qty = stock_qty + 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'CANCEL_SALE', 5, stock_qty, 'SALES_ORDER', @o, CONCAT('Huỷ ', (SELECT code FROM sales_order WHERE id = @o)), TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '12:41:00') + INTERVAL 1 HOUR FROM product WHERE code = 'SP005';
UPDATE sales_order SET status = 'CANCELLED', cancelled_at = TIMESTAMP(CURDATE() - INTERVAL 12 DAY, '12:41:00') + INTERVAL 1 HOUR WHERE id = @o;

-- Đơn 11 ngày trước, 11h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 11 DAY, '11:41:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 10000, 0, 10000, 'TRANSFER', 'PAID', 10000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 11 DAY, '11:41:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 5000, cost_price, 10000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 11 DAY, '11:41:00') FROM product WHERE code = 'SP005';

-- Đơn 10 ngày trước, 19h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '19:53:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 59000, 0, 59000, 'CASH', 'PAID', 59000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '19:53:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 59000, cost_price, 59000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 10 DAY, '19:53:00') FROM product WHERE code = 'SP002';

-- Đơn 9 ngày trước, 8h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '08:11:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chú Bình', 135000, 0, 135000, 'TRANSFER', 'PAID', 135000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '08:11:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '08:11:00') FROM product WHERE code = 'SP001';

-- Đơn 9 ngày trước, 9h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '09:07:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Hùng (xây dựng)', 954000, 0, 954000, 'CASH', 'PAID', 954000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '09:07:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP029';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP029';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '09:07:00') FROM product WHERE code = 'SP029';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 304000, cost_price, 304000 FROM product WHERE code = 'SP021';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP021';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '09:07:00') FROM product WHERE code = 'SP021';

-- Đơn 9 ngày trước, 14h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '14:15:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Hùng (xây dựng)', 830000, 0, 830000, 'CASH', 'PAID', 830000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '14:15:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '14:15:00') FROM product WHERE code = 'SP039';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP007';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP007';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '14:15:00') FROM product WHERE code = 'SP007';

-- Đơn 9 ngày trước, 17h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '17:01:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Khách lẻ (nợ)', 1566000, 0, 1566000, 'TRANSFER', 'PARTIAL', 470000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '17:01:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 62000, cost_price, 186000 FROM product WHERE code = 'SP002';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP002';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '17:01:00') FROM product WHERE code = 'SP002';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1250000, cost_price, 1250000 FROM product WHERE code = 'SP019';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP019';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '17:01:00') FROM product WHERE code = 'SP019';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 65000, cost_price, 130000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 9 DAY, '17:01:00') FROM product WHERE code = 'SP016';

-- Đơn 8 ngày trước, 13h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '13:54:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Khách lẻ (nợ)', 15000, 0, 15000, 'CASH', 'PARTIAL', 4000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '13:54:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 3000, cost_price, 15000 FROM product WHERE code = 'SP004';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP004';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '13:54:00') FROM product WHERE code = 'SP004';

-- Đơn 8 ngày trước, 14h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '14:00:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Khách lẻ (nợ)', 2715000, 10000, 2705000, 'CASH', 'PARTIAL', 812000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '14:00:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 2650000, cost_price, 2650000 FROM product WHERE code = 'SP024';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP024';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '14:00:00') FROM product WHERE code = 'SP024';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 65000, cost_price, 65000 FROM product WHERE code = 'SP016';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP016';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '14:00:00') FROM product WHERE code = 'SP016';

-- Đơn 8 ngày trước, 15h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '15:45:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 1920000, 0, 1920000, 'TRANSFER', 'PAID', 1920000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '15:45:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1650000, cost_price, 1650000 FROM product WHERE code = 'SP037';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP037';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '15:45:00') FROM product WHERE code = 'SP037';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '15:45:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '15:45:00') FROM product WHERE code = 'SP001';

-- Đơn 8 ngày trước, 20h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '20:38:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 661000, 0, 661000, 'TRANSFER', 'PAID', 661000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '20:38:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 43000, cost_price, 43000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '20:38:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 618000, cost_price, 618000 FROM product WHERE code = 'SP017';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP017';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 8 DAY, '20:38:00') FROM product WHERE code = 'SP017';

-- Đơn 7 ngày trước, 13h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:02:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 1855000, 10000, 1845000, 'TRANSFER', 'PAID', 1845000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:02:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1250000, cost_price, 1250000 FROM product WHERE code = 'SP019';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP019';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:02:00') FROM product WHERE code = 'SP019';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:02:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 245000, cost_price, 490000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:02:00') FROM product WHERE code = 'SP043';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 25000, cost_price, 75000 FROM product WHERE code = 'SP047';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP047';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '13:02:00') FROM product WHERE code = 'SP047';

-- Đơn 7 ngày trước, 16h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '16:54:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 135000, 0, 135000, 'CASH', 'PAID', 135000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '16:54:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 45000, cost_price, 135000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 7 DAY, '16:54:00') FROM product WHERE code = 'SP015';

-- Đơn 6 ngày trước, 14h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '14:23:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Tuấn', 690000, 0, 690000, 'CASH', 'PARTIAL', 207000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '14:23:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 5000, cost_price, 50000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '14:23:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 320000, cost_price, 640000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '14:23:00') FROM product WHERE code = 'SP041';

-- Đơn 6 ngày trước, 16h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '16:31:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 1580000, 10000, 1570000, 'TRANSFER', 'PAID', 1570000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '16:31:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 150000, cost_price, 300000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '16:31:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 4, sale_price, 320000, cost_price, 1280000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 4 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -4, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 6 DAY, '16:31:00') FROM product WHERE code = 'SP041';

-- Đơn 5 ngày trước, 16h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '16:46:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Khách lẻ (nợ)', 180000, 0, 180000, 'CASH', 'PARTIAL', 54000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '16:46:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '16:46:00') FROM product WHERE code = 'SP039';

-- Đơn 5 ngày trước, 18h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '18:30:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Chị Hoa', 1333000, 0, 1333000, 'CASH', 'PAID', 1333000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '18:30:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 142000, cost_price, 284000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '18:30:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 90000, cost_price, 270000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '18:30:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 779000, cost_price, 779000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '18:30:00') FROM product WHERE code = 'SP008';

-- Đơn 5 ngày trước, 19h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '19:59:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 1010000, 10000, 1000000, 'TRANSFER', 'PAID', 1000000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '19:59:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 820000, cost_price, 820000 FROM product WHERE code = 'SP008';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP008';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '19:59:00') FROM product WHERE code = 'SP008';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 95000, cost_price, 190000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 5 DAY, '19:59:00') FROM product WHERE code = 'SP032';

-- Đơn 4 ngày trước, 8h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '08:34:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Tuấn', 650000, 0, 650000, 'TRANSFER', 'PAID', 650000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '08:34:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 650000, cost_price, 650000 FROM product WHERE code = 'SP035';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP035';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '08:34:00') FROM product WHERE code = 'SP035';

-- Đơn 4 ngày trước, 13h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '13:30:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Anh Dũng (thợ điện)', 90000, 0, 90000, 'CASH', 'PARTIAL', 27000, 'Khách đặt cọc, hẹn trả nốt', 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '13:30:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 45000, cost_price, 90000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '13:30:00') FROM product WHERE code = 'SP015';

-- Đơn 4 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '18:19:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Cô Lan', 105000, 0, 105000, 'CASH', 'PAID', 105000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '18:19:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 5000, cost_price, 10000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '18:19:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 4 DAY, '18:19:00') FROM product WHERE code = 'SP032';

-- Đơn 3 ngày trước, 21h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '21:36:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), NULL, 450000, 0, 450000, 'CASH', 'PAID', 450000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '21:36:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 65000, cost_price, 130000 FROM product WHERE code = 'SP009';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP009';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '21:36:00') FROM product WHERE code = 'SP009';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 320000, cost_price, 320000 FROM product WHERE code = 'SP028';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP028';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 3 DAY, '21:36:00') FROM product WHERE code = 'SP028';

-- Đơn 2 ngày trước, 10h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:41:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Anh Tuấn', 674000, 0, 674000, 'CASH', 'PAID', 674000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:41:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 43000, cost_price, 129000 FROM product WHERE code = 'SP015';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP015';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:41:00') FROM product WHERE code = 'SP015';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 10, sale_price, 8000, cost_price, 80000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 10 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -10, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:41:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 3, sale_price, 95000, cost_price, 285000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 3 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -3, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:41:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '10:41:00') FROM product WHERE code = 'SP039';

-- Đơn 2 ngày trước, 19h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '19:33:00'), (SELECT id FROM seller WHERE name = 'Bố'), NULL, 180000, 0, 180000, 'TRANSFER', 'PAID', 180000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '19:33:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 180000, cost_price, 180000 FROM product WHERE code = 'SP039';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP039';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 2 DAY, '19:33:00') FROM product WHERE code = 'SP039';

-- Đơn 1 ngày trước, 14h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '14:46:00'), (SELECT id FROM seller WHERE name = 'Con gái'), 'Chú Bình', 479000, 0, 479000, 'CASH', 'PAID', 479000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '14:46:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 142000, cost_price, 284000 FROM product WHERE code = 'SP046';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP046';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '14:46:00') FROM product WHERE code = 'SP046';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 125000, cost_price, 125000 FROM product WHERE code = 'SP011';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP011';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '14:46:00') FROM product WHERE code = 'SP011';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 35000, cost_price, 70000 FROM product WHERE code = 'SP010';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP010';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '14:46:00') FROM product WHERE code = 'SP010';

-- Đơn 1 ngày trước, 15h – Con gái
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:03:00'), (SELECT id FROM seller WHERE name = 'Con gái'), NULL, 810000, 0, 810000, 'CASH', 'PAID', 810000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:03:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 320000, cost_price, 320000 FROM product WHERE code = 'SP041';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP041';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:03:00') FROM product WHERE code = 'SP041';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 245000, cost_price, 490000 FROM product WHERE code = 'SP043';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP043';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '15:03:00') FROM product WHERE code = 'SP043';

-- Đơn 1 ngày trước, 16h – Bố
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:04:00'), (SELECT id FROM seller WHERE name = 'Bố'), 'Cô Lan', 1813000, 0, 1813000, 'CASH', 'PAID', 1813000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:04:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 8000, cost_price, 40000 FROM product WHERE code = 'SP012';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP012';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:04:00') FROM product WHERE code = 'SP012';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 90000, cost_price, 180000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:04:00') FROM product WHERE code = 'SP032';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 5, sale_price, 5000, cost_price, 25000 FROM product WHERE code = 'SP005';
UPDATE product SET stock_qty = stock_qty - 5 WHERE code = 'SP005';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -5, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:04:00') FROM product WHERE code = 'SP005';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 1568000, cost_price, 1568000 FROM product WHERE code = 'SP037';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP037';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '16:04:00') FROM product WHERE code = 'SP037';

-- Đơn 1 ngày trước, 18h – Mẹ
INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES (TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '18:25:00'), (SELECT id FROM seller WHERE name = 'Mẹ'), 'Anh Dũng (thợ điện)', 185000, 0, 185000, 'CASH', 'PAID', 185000, NULL, 'COMPLETED', TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '18:25:00'), NULL);
SET @o = LAST_INSERT_ID();
UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 2, sale_price, 45000, cost_price, 90000 FROM product WHERE code = 'SP001';
UPDATE product SET stock_qty = stock_qty - 2 WHERE code = 'SP001';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -2, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '18:25:00') FROM product WHERE code = 'SP001';
INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) SELECT @o, id, name, unit, 1, sale_price, 95000, cost_price, 95000 FROM product WHERE code = 'SP032';
UPDATE product SET stock_qty = stock_qty - 1 WHERE code = 'SP032';
INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) SELECT id, 'SALE', -1, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), TIMESTAMP(CURDATE() - INTERVAL 1 DAY, '18:25:00') FROM product WHERE code = 'SP032';

