-- V2: PHÂN QUYỀN THEO VAI TRÒ + ĐỔI NGƯỜI BẰNG PIN (quyết định D15 trong docs/decisions.md)
--
-- Trước (D01): một tài khoản chung cho cả quán + "PIN chủ" để mở khoá báo cáo.
-- Sau (D15):   mỗi người một tài khoản, có vai trò:
--   ADMIN  – sinh viên (người giữ server/CSDL): chỉ quản lý tài khoản, không bán hàng / xem doanh thu
--   OWNER  – chủ cửa hàng (bố, mẹ, chị con gái): toàn quyền nghiệp vụ + báo cáo
--   STAFF  – nhân viên (người ngoài nếu quán thuê): bán hàng, nhập hàng, xem kho
-- Mỗi người (trừ ADMIN) có PIN 4–6 số để "đổi người" nhanh trên máy dùng chung tại quán.
--
-- Bảng seller (người bán) VẪN GIỮ: mỗi tài khoản OWNER/STAFF gắn với đúng 1 dòng seller (cột seller_id),
-- đơn hàng vẫn ghi seller_id như cũ -> không phải sửa bảng đơn hàng và dữ liệu cũ.
-- Tài khoản có sẵn từ trước (D01) mặc định thành ADMIN.

ALTER TABLE app_user
    ADD COLUMN display_name VARCHAR(50) NULL AFTER username,
    ADD COLUMN role         VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    ADD COLUMN pin_hash     VARCHAR(100) NULL,
    ADD COLUMN active       BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN seller_id    BIGINT NULL;

-- Tên hiển thị của tài khoản cũ = tên đăng nhập, rồi mới đặt NOT NULL
UPDATE app_user SET display_name = username WHERE display_name IS NULL;
ALTER TABLE app_user MODIFY display_name VARCHAR(50) NOT NULL;

ALTER TABLE app_user
    ADD CONSTRAINT uk_app_user_seller UNIQUE (seller_id),
    ADD CONSTRAINT fk_app_user_seller FOREIGN KEY (seller_id) REFERENCES seller (id),
    ADD CONSTRAINT ck_app_user_role CHECK (role IN ('ADMIN', 'OWNER', 'STAFF'));

-- PIN chủ cửa hàng kiểu cũ (D01) không còn dùng
DELETE FROM app_setting WHERE setting_key = 'OWNER_PIN_HASH';
