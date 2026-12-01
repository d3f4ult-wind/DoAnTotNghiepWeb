-- TÀI KHOẢN DEMO (D15) – chỉ nạp với profile demo (CSDL qlbh_demo). KHÔNG dùng cho cửa hàng thật.
-- Sinh bởi scripts/gen_demo_users.py – KHÔNG sửa tay. Danh sách mật khẩu / PIN: xem chú thích đầu script.

-- Người bán mới cho tài khoản nhân viên (Bố, Mẹ, Con gái đã có từ V900)
INSERT INTO seller (name) VALUES ('Nhân viên A');

INSERT INTO app_user (username, display_name, password_hash, created_at, role, pin_hash, active, seller_id) VALUES ('admin', 'Quản trị viên', '{bcrypt}$2b$10$eno3T9rEJXCJzgfHwbWsPuDlZzGP40iBaP3SkCHI9v9jwjXpVpFnu', NOW(), 'ADMIN', NULL, TRUE, NULL);
INSERT INTO app_user (username, display_name, password_hash, created_at, role, pin_hash, active, seller_id) VALUES ('bo', 'Bố', '{bcrypt}$2b$10$HW9q7N1uabi5qY7EPjQoqO.RDkgYeYftrgYyamEZVA9xkW9esr53O', NOW(), 'OWNER', '{bcrypt}$2b$10$XsfCbgqJQ1r5/KrWeseIv.HZNeb.bc8eiKH5yaOqie8lCHU.nfQte', TRUE, (SELECT id FROM seller WHERE name = 'Bố'));
INSERT INTO app_user (username, display_name, password_hash, created_at, role, pin_hash, active, seller_id) VALUES ('me', 'Mẹ', '{bcrypt}$2b$10$uoJnlROQzYOLulcVdcFWX.82cWfRk2/VIVhXZD0boGgILLvYVuMb2', NOW(), 'OWNER', '{bcrypt}$2b$10$0IZWLLh/I53ZgKP9h2gHu.3LWW9BgHmz1LMInIz39lVMm91AsuHDS', TRUE, (SELECT id FROM seller WHERE name = 'Mẹ'));
INSERT INTO app_user (username, display_name, password_hash, created_at, role, pin_hash, active, seller_id) VALUES ('con', 'Con gái', '{bcrypt}$2b$10$V1gUoCra94sSfHCwoAGC5Oo7ZWx6ff9e1zucCuj.KONHATDCSDkKq', NOW(), 'OWNER', '{bcrypt}$2b$10$Vs9zgU274L6uPmbU8eDrxujWkTMGjR6VapbZWEQwVbwJmvwTyIZ1G', TRUE, (SELECT id FROM seller WHERE name = 'Con gái'));
INSERT INTO app_user (username, display_name, password_hash, created_at, role, pin_hash, active, seller_id) VALUES ('nhanvien', 'Nhân viên A', '{bcrypt}$2b$10$yyKwd6ofQN6wPgr4h4hnTO6tvgyX2.VgOze/EB8fBMxVt6/UoGpde', NOW(), 'STAFF', '{bcrypt}$2b$10$WwoZzn9Lq18z42uYtWOJdehBho4pdA2QAl/xZmIsMR3uHOrUobI2K', TRUE, (SELECT id FROM seller WHERE name = 'Nhân viên A'));
