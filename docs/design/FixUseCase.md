# Hướng dẫn sửa Use Case (`docs/design/usecase.drawio`)

> Đối chiếu bản vẽ của SV (5 trang: auth, product, inventory, order, report) với các quyết định đã chốt ngày 29/11/2026 (D15–D18 trong `docs/decisions.md`) và yêu cầu trong `docs/requirements.md`.
> Mỗi mục ghi: **Bỏ** / **Sửa** / **Thêm** + lý do ngắn. Sửa xong trang nào thì tick ☑ trang đó.

---

## 0. Sửa chung cho cả 5 trang

### 0.1. Actor (tác nhân)
| Hiện tại | Sửa thành | Lý do |
|---|---|---|
| `user`, `admin` | **Quản trị viên (Admin)** – sinh viên, chỉ quản lý tài khoản | D15 |
| | **Chủ cửa hàng** – bố, mẹ, chị con gái | D15 |
| | **Nhân viên** – người ngoài nếu quán thuê | D15 |
| `sms gateway` | **Bỏ** | Không có OTP SMS (D15) |

- Vẽ quan hệ **tổng quát hoá** (mũi tên tam giác rỗng) **Chủ cửa hàng → Nhân viên**: Chủ làm được mọi việc của Nhân viên, cộng thêm quyền riêng. Nhờ vậy chỉ cần nối Nhân viên với các use case chung, nối Chủ với các use case **chỉ chủ được làm** → sơ đồ đỡ rối.
- Admin **không** nối với use case nghiệp vụ nào (bán hàng, kho, báo cáo).

### 0.2. Ký hiệu UML (để không bị hội đồng bắt lỗi)
| Ký hiệu | Đúng chuẩn |
|---|---|
| Đường Actor – Use case | **Đường thẳng liền, không mũi tên** (hiện đang dùng mũi tên `classic`) |
| `<<include>>` | Nét đứt, mũi tên **từ use case gốc → use case được bao gồm**. Nghĩa: “làm A thì **luôn luôn** làm B” |
| `<<extend>>` | Nét đứt, mũi tên **từ use case mở rộng → use case gốc**. Nghĩa: “khi làm A, **có thể** (tuỳ điều kiện) làm thêm B” |
| Hình elip | Nền trắng (bỏ `fillStyle=hatch` – kẻ sọc sẽ khó đọc khi in báo cáo) |
| Tên use case | Bắt đầu bằng **động từ**: “Tạo phiếu nhập”, “Xem tồn kho”… |
| Khung hệ thống | Đặt tên tiếng Việt, ví dụ “Phân hệ Bán hàng” thay cho `order` |

### 0.3. Thêm 1 trang tổng quát (đặt đầu tiên)
Trang **“Tổng quát”**: 3 actor + 5 package (Tài khoản, Sản phẩm, Kho, Bán hàng, Báo cáo), mỗi package chỉ ghi 3–5 use case chính. Dùng cho chương phân tích của báo cáo; 5 trang chi tiết dùng cho phần đặc tả.

---

## 1. Trang `auth` → đổi tên **“Tài khoản & đăng nhập”**

| | Use case | Ghi chú |
|---|---|---|
| ❌ Bỏ | Đăng ký tài khoản, Xác minh SĐT, Gửi mã OTP | Tài khoản do Admin tạo, không tự đăng ký (D15) |
| ❌ Bỏ | Cấp access token và refresh token, Làm mới access token, Thu hồi refresh token | Không dùng JWT, dùng phiên đăng nhập (D15, bảng đối chiếu) |
| ❌ Bỏ | Khởi tạo mật khẩu | Gộp vào “Tạo tài khoản” |
| ✅ Giữ | **Đăng nhập** <<include>> Xác thực người dùng | Nhân viên |
| ✅ Giữ | **Đăng xuất** | Nhân viên |
| ➕ Thêm | **Đổi người dùng nhanh (nhập PIN)** | Nhân viên – máy dùng chung tại quán (D15) |
| ➕ Thêm | **Đổi mật khẩu / PIN của mình** | Nhân viên |
| ✏️ Sửa | “Quản lý danh sách account” → **Quản lý tài khoản**, tách thành: Tạo tài khoản (chọn vai trò), Khoá / mở khoá tài khoản, Đặt lại mật khẩu & PIN, Xem danh sách tài khoản | Admin |

---

## 2. Trang `product` → **“Sản phẩm & danh mục”**

| | Use case | Ghi chú |
|---|---|---|
| ❌ Bỏ | Cả package **Quản lý biến thể** (thêm / sửa / xoá / ngừng KD / xem DS biến thể) và include “xem danh sách biến thể” | Tạm gác (D16): mỗi biến thể = 1 sản phẩm riêng |
| ❌ Bỏ | **Xóa sản phẩm** | Sản phẩm đã có trong đơn cũ thì không xoá được → chỉ dùng “Ngừng kinh doanh” |
| ❌ Bỏ (hoặc ghi “giai đoạn 2”) | Xuất Excel danh sách sản phẩm | Khách không yêu cầu |
| ✅ Giữ | Xem danh sách SP ← <<extend>> Tìm kiếm, Lọc theo nhóm hàng | Nhân viên. Ghi chú thêm: danh sách hiện **tồn kho + trạng thái còn / sắp hết / hết** (yêu cầu cốt lõi) |
| ✅ Giữ | Xem chi tiết sản phẩm | Nhân viên |
| ✅ Giữ | Thêm SP <<include>> Kiểm tra thông tin SP; Cập nhật SP <<include>> Kiểm tra thông tin SP; Ngừng kinh doanh SP | **Chủ** (liên quan giá bán, giá nhập) |
| ✏️ Sửa | Nhập SP bằng Excel: đổi <<include>> thành mũi tên **<<extend>> tới “Thêm sản phẩm”** (nhập Excel là *một cách khác* để thêm, không phải lúc nào thêm cũng nhập Excel). Ghi “giai đoạn 2” (F19) | Chủ |
| ✏️ Sửa | Package **Quản lý danh mục** → đổi tên **Quản lý nhóm hàng**; “Xóa danh mục” → **Ngừng sử dụng nhóm hàng** (ẩn) | Chủ |
| ➕ Thêm | Package **Quản lý nhà phân phối**: Thêm, Cập nhật, Ngừng hợp tác, Xem danh sách | Chủ – **khách đã xác nhận** (phỏng vấn câu 15), bản vẽ đang thiếu |

---

## 3. Trang `inventory` → **“Kho hàng”**

| | Use case | Ghi chú |
|---|---|---|
| ❌ Bỏ | Cảnh báo hàng hết **hoặc đầy**, Cảnh báo sắp hết **hoặc sắp đầy** | Bỏ hẳn “đầy” (D17) |
| ✏️ Sửa | → **Cảnh báo hàng sắp hết / hết hàng** <<extend>> Xem tồn kho | Nhân viên |
| ✅ Giữ | Xem tồn kho; Xem lịch sử biến động kho (sổ kho) | Nhân viên |
| ✏️ Sửa | “Kiểm kê kho” + “Điều chỉnh tồn kho” → gộp: **Kiểm kê** <<include>> Điều chỉnh tồn kho (nhập số đếm thực tế, hệ thống tự tính chênh lệch) | **Chủ** |
| ✏️ Sửa | “Điều chỉnh giới hạn tồn kho” → **Đặt ngưỡng sắp hết** | Chủ |
| ➕ Thêm | Package **Nhập hàng**: **Tạo phiếu nhập** <<include>> Cập nhật tồn kho, <<include>> Cập nhật giá nhập; **Xem lịch sử nhập hàng** | Nhân viên – bản vẽ đang **thiếu hoàn toàn** chức năng làm tăng tồn kho (D17) |

---

## 4. Trang `order` → **“Bán hàng”**

| | Use case | Ghi chú |
|---|---|---|
| ✏️ Sửa | “Tạo đơn” → **Tạo đơn (nháp)** | Nhân viên. Đơn nháp chỉ nằm trên màn hình (D18) |
| ✅ Giữ | Thêm / Cập nhật / Xoá sản phẩm trong đơn <<include>> Tính tổng tiền | Nhân viên. Rất tốt |
| ➕ Thêm | **Giảm giá / sửa giá bán** <<extend>> Cập nhật sản phẩm trong đơn (hoặc <<extend>> Tính tổng tiền) | Khách quen được giảm giá (phỏng vấn câu 9) |
| ➕ Thêm | **Xem tồn kho khi thêm sản phẩm** <<include>> từ “Thêm sản phẩm vào đơn” | Chống tình huống khách chờ rồi mới biết hết hàng (câu 13, 24) |
| ✏️ Sửa | **Xác nhận đơn** <<include>> Kiểm tra tồn kho, <<include>> **Thanh toán** (mới), <<include>> Trừ tồn kho | D18. Ghi chú: 3 việc này chạy trong 1 giao dịch (transaction) – lỗi là huỷ toàn bộ |
| ➕ Thêm | **Thanh toán**: chọn tiền mặt / chuyển khoản, nhập tiền khách trả → tự xác định trả đủ / đặt cọc / nợ | Câu 10, 11 – bản vẽ đang thiếu |
| ➕ Thêm | **Cảnh báo không đủ hàng** <<extend>> Xác nhận đơn (khi tồn < số lượng; người bán chọn sửa đơn hoặc vẫn bán) | D09 |
| ✏️ Sửa | “Hủy đơn” → tách 2 use case: **Huỷ đơn nháp** (Nhân viên, không đụng kho) và **Huỷ đơn đã hoàn thành** <<include>> Hoàn tồn kho (**Chủ**) | D18 |
| ✅ Giữ | Cập nhật thông tin đơn hàng (tên, SĐT khách, ghi chú) | Nhân viên |
| ➕ Thêm | Ghi chú cạnh Xác nhận đơn: “Người bán tự ghi theo người đang đăng nhập” | D15 – không cần use case chọn người bán |
| ✅ Giữ | Package Tra cứu: Xem DS đơn ← <<extend>> Tìm kiếm, Lọc; Xem chi tiết đơn | Nhân viên |
| ➕ Thêm | Lọc thêm: **theo người bán, theo đơn còn nợ** | F10 |
| ➕ Thêm | **Thu nợ / thu tiền còn lại** <<extend>> Xem chi tiết đơn (khi đơn còn nợ) | Câu 11 |
| ✏️ Sửa | Package “Tích hợp inventory” → đổi tên **“Xử lý tồn kho”**; giữ 3 use case Kiểm tra / Trừ / Hoàn tồn kho (không có actor nối trực tiếp – chỉ được include) | |

---

## 5. Trang `report` → **“Báo cáo”** (chỉ actor **Chủ cửa hàng**)

| | Use case | Ghi chú |
|---|---|---|
| ✏️ Sửa | Package thứ 2 đang trùng tên “báo cáo tồn kho” → đổi thành **“Báo cáo kinh doanh”** | Lỗi đặt tên |
| ✏️ Sửa | “Báo cáo doanh thu, lợi nhuận theo thời gian” → tách: **Xem doanh thu theo ngày / tuần / tháng** (kèm số đơn) và **Xem lợi nhuận gộp** (ghi “mở rộng – SV đề xuất”, D06) | Câu 17 |
| ❌ Bỏ (gộp) | “Thống kê số lượng đơn hàng theo thời gian” | Đã nằm trong báo cáo doanh thu (mỗi kỳ có cột số đơn) |
| ➕ Thêm | **Xem hàng bán chạy**, **Xem hàng bán chậm** (không bán trong 30 ngày) | Câu 17, 18 – **khách đã xác nhận**, bản vẽ đang thiếu |
| ❌ Bỏ | Báo cáo hàng đã hết **hoặc đã đầy**, sắp hết **hoặc sắp đầy** | Bỏ “đầy” (D17); hàng sắp hết / hết đã có ở trang Kho |
| ❌ Bỏ (gộp) | Báo cáo biến động kho | Trùng “Xem lịch sử biến động kho” ở trang Kho |
| ✅ Giữ (tuỳ chọn) | Báo cáo tồn kho, Báo cáo giá trị tồn kho | Khách không yêu cầu → ghi “SV đề xuất”, có thể bỏ nếu thiếu thời gian |
| ✏️ Sửa | “Lọc báo cáo” → **Chọn kỳ báo cáo**; đổi chiều: mỗi báo cáo <<include>> Chọn kỳ báo cáo (hiện đang vẽ các báo cáo <<extend>> tới “lọc” – ngược chiều) | Ký hiệu |
| ✏️ Sửa | “Xuất Excel” → **Xuất sổ doanh thu ra Excel (mẫu S1a-HKD)** <<extend>> Xem doanh thu | Câu 22, 23 (D05). Bỏ <<include>> lọc báo cáo |

---

## 6. Bảng truy vết (đưa vào báo cáo)
Sau khi sửa, lập bảng: **Use case ↔ Yêu cầu (F01–F19) ↔ Nguồn (KH / PGNV / SV)**. Hội đồng hay hỏi “chức năng này khách yêu cầu ở đâu?” → bảng này trả lời ngay. Có thể nhờ AI lập từ `docs/requirements.md`.

## 7. Checklist
- ☐ Sửa chung (actor, ký hiệu, nền trắng)
- ☐ Trang Tổng quát
- ☐ Tài khoản & đăng nhập
- ☐ Sản phẩm & danh mục
- ☐ Kho hàng
- ☐ Bán hàng
- ☐ Báo cáo
- ☐ Xuất PNG từng trang (draw.io: File → Export as → PNG) vào `docs/design/`
- ☐ Bảng truy vết
