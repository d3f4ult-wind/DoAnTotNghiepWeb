# Đặc tả cơ sở dữ liệu (MySQL 8, InnoDB, utf8mb4)

Nguồn sự thật: `app/src/main/resources/db/migration/V1__init_schema.sql` (Flyway). Sơ đồ: `erd.puml` / `erd.png`.

Quy ước: tiền `DECIMAL(15,0)` (VND, không lẻ); số lượng `DECIMAL(12,2)` (gạch/ống có thể bán theo m², mét); trạng thái lưu `VARCHAR` + `CHECK`.

| Bảng | Mục đích | Ghi chú thiết kế |
|---|---|---|
| `app_user` | Tài khoản đăng nhập, mỗi người một tài khoản (D15) | Mật khẩu + PIN băm BCrypt; `role` ADMIN / OWNER / STAFF; `active` (khoá thay cho xoá); `seller_id` → `seller` (UNIQUE, NULL với ADMIN). Thêm ở `V2__roles_and_pin.sql` |
| `app_setting` | Cấu hình dạng key–value | Hiện không dùng khoá nào (`OWNER_PIN_HASH` đã xoá ở V2 – D15); giữ cho cấu hình sau này |
| `seller` | Người bán (Bố, Mẹ, Con gái) | Tên ghi trên đơn. Từ D15: mỗi tài khoản CHỦ / NHÂN VIÊN nối với đúng 1 người bán; đơn tự ghi người bán = người đang dùng |
| `category` | Nhóm hàng | Tùy chỉnh, không gắn cứng 7 nhóm |
| `supplier` | Nhà phân phối | Yêu cầu KH (câu 15) |
| `product` | Sản phẩm + tồn kho hiện tại | `stock_qty` = tồn hiện tại; `low_stock_threshold` riêng từng SP |
| `sales_order` | Đơn bán (header) | Tổng tiền, giảm giá, hình thức & trạng thái thanh toán (nợ/cọc), người bán |
| `sales_order_item` | Dòng hàng của đơn | **Lưu bản chụp** tên, đơn vị, giá niêm yết, giá bán thực, giá nhập tại thời điểm bán → báo cáo/lợi nhuận đúng dù sau này đổi giá |
| `stock_receipt` / `_item` | Phiếu nhập hàng | Nhập → cộng tồn, cập nhật giá nhập |
| `stock_movement` | **Sổ kho** (mọi biến động tồn) | Mỗi lần bán, huỷ, nhập, kiểm kê đều ghi 1 dòng: số thay đổi + tồn sau → truy vết được tồn kho |
| `error_log` | **Nhật ký lỗi hệ thống** (D22) | Mỗi lỗi bất ngờ (HTTP 500) 1 dòng: `error_code` (E-XXXXXX, UNIQUE – mã người dùng thấy), thời gian, người dùng, method + đường dẫn, loại lỗi, thông báo, vết lỗi (`TEXT`), `resolved` / `resolved_at` / `resolved_by`. Không có khoá ngoại (ghi được cả khi chưa đăng nhập). Thêm ở `V3__error_log.sql` |

## Ràng buộc quan trọng
- `CHECK` không âm cho tiền; `quantity > 0` ở dòng đơn / phiếu nhập.
- `sales_order.payment_method IN ('CASH','TRANSFER')`, `payment_status IN ('PAID','PARTIAL','UNPAID')`, `status IN ('COMPLETED','CANCELLED')`.
- `stock_qty` **được phép âm** về mặt CSDL (trường hợp người bán xác nhận bán khi sổ sách lệch); ứng dụng chặn mặc định và cảnh báo.
- Khoá ngoại: `sales_order_item.order_id`, `stock_receipt_item.receipt_id` → `ON DELETE CASCADE`; các khoá ngoại khác `RESTRICT` (không xoá sản phẩm đã có giao dịch – chỉ ẩn bằng `active = false`).

## Tính nhất quán khi bán hàng (D09)
Lưu đơn chạy trong **một transaction**: `SELECT … FOR UPDATE` các dòng `product` (theo thứ tự id để tránh deadlock) → kiểm tra tồn → ghi `sales_order`, `sales_order_item` → trừ `stock_qty` và ghi `stock_movement` → commit. Lỗi bất kỳ bước nào → rollback toàn bộ.
