# Biểu đồ dạng Mermaid (ERD, Use Case, Sequence)

> Mỗi file `.mmd` là **một biểu đồ** viết bằng ngôn ngữ Mermaid. Mở file, copy toàn bộ nội dung, dán vào draw.io là có hình.
> Nội dung bám theo code thật và các quyết định D09–D21 trong `docs/decisions.md`. Cập nhật: **03/12/2026**.
> Cả 15 file đã kiểm tra cú pháp bằng thư viện Mermaid 11 (không có lỗi).

## 1. Cách đưa vào draw.io (app.diagrams.net)

1. Mở file `.mmd` cần vẽ (bằng VS Code / Notepad) → `Ctrl + A` → `Ctrl + C`.
2. Trong draw.io: menu **Sắp xếp (Arrange) → Chèn (Insert) → Nâng cao (Advanced) → Mermaid…**
   (hoặc nút **＋** trên thanh công cụ → **Nâng cao → Mermaid…**).
3. Xoá nội dung mẫu trong hộp thoại → `Ctrl + V` → **Chèn (Insert)**.
4. Mỗi biểu đồ nên để **một trang (tab) riêng**: bấm dấu **＋** ở thanh trang dưới cùng để thêm trang, đặt tên trang theo tên file.
5. Xuất ảnh cho báo cáo: **Tệp (File) → Xuất dưới dạng (Export as) → PNG**, lưu vào `docs/design/`.

Lưu ý:
- Các dòng bắt đầu bằng `%%` là **chú thích**, Mermaid bỏ qua – dán cả vào cũng không sao.
- Tuỳ phiên bản, draw.io chèn biểu đồ thành **các hình sửa được** hoặc thành **một ảnh**. Nếu là ảnh mà muốn sửa: bấm đúp vào ảnh để sửa lại mã Mermaid.
- Muốn xem nhanh không cần draw.io: dán vào https://mermaid.live

## 2. Danh sách file

| File | Biểu đồ | Dùng cho |
|---|---|---|
| `erd.mmd` | **ERD** – 11 bảng (gồm cột vai trò, PIN, `seller_id` của D15) và quan hệ | Chương 3 – Thiết kế CSDL |
| `usecase/00-tong-quat.mmd` | Use Case **tổng quát**: 3 tác nhân + 5 phân hệ | Chương 3 – Phân tích |
| `usecase/01-tai-khoan.mmd` | Tài khoản & đăng nhập (đăng nhập, đổi người bằng PIN, quản lý tài khoản) | Đặc tả use case |
| `usecase/02-san-pham.mmd` | Sản phẩm, nhóm hàng, nhà phân phối | Đặc tả use case |
| `usecase/03-kho.mmd` | Nhập hàng, tồn kho, cảnh báo, sổ kho, kiểm kê | Đặc tả use case |
| `usecase/04-ban-hang.mmd` | Đơn nháp → xác nhận + thanh toán, lịch sử đơn, thu nợ, huỷ đơn | Đặc tả use case |
| `usecase/05-bao-cao.mmd` | Doanh thu, bán chạy, bán chậm, lợi nhuận gộp, xuất Excel S1a-HKD | Đặc tả use case |
| `sequence/01-dang-nhap.mmd` | Đăng nhập (Spring Security, ghi nhớ 30 ngày) | Chương 3 – Thiết kế |
| `sequence/02-doi-nguoi-bang-pin.mmd` | Đổi người nhanh bằng PIN, khoá khi sai 5 lần | |
| `sequence/03-xac-nhan-don-ban-hang.mmd` | **Xác nhận đơn + thanh toán + trừ kho trong 1 transaction** (luồng quan trọng nhất) | |
| `sequence/04-thu-no.mmd` | Thu nợ / thu tiền còn lại | |
| `sequence/05-huy-don-hoan-kho.mmd` | Huỷ đơn đã hoàn thành, hoàn kho (chỉ Chủ) | |
| `sequence/06-nhap-hang.mmd` | Tạo phiếu nhập: cộng tồn + cập nhật giá nhập | |
| `sequence/07-kiem-ke.mmd` | Kiểm kê, điều chỉnh tồn (chỉ Chủ) | |
| `sequence/08-bao-cao-va-xuat-excel.mmd` | Xem doanh thu + tải sổ doanh thu Excel S1a-HKD | |

## 3. Đọc ký hiệu

**ERD** (ký hiệu "chân chim"):
| Ký hiệu | Nghĩa |
|---|---|
| `\|\|--o{` | một – nhiều (bên nhiều có thể không có dòng nào). Ví dụ: 1 nhóm hàng có 0..n sản phẩm |
| `\|\|--\|{` | một – nhiều (bên nhiều có ít nhất 1). Ví dụ: 1 đơn có ít nhất 1 món |
| `\|o--o{` | 0..1 – nhiều (khoá ngoại được để trống). Ví dụ: sản phẩm có thể chưa gắn nhà phân phối |
| `\|o--o\|` | 0..1 – 0..1. Ví dụ: tài khoản ADMIN không có người bán; mỗi người bán gắn tối đa 1 tài khoản |
| PK / FK / UK | khoá chính / khoá ngoại / giá trị duy nhất |

`stock_movement.ref_type + ref_id` trỏ tới **đơn bán hoặc phiếu nhập** tuỳ loại biến động (liên kết "đa hình"), nên không vẽ đường khoá ngoại.

**Use Case** – Mermaid **không có** loại biểu đồ Use Case riêng, nên được vẽ bằng flowchart:
| Trong file | Nghĩa theo UML | Nên chỉnh lại trong draw.io (cho đúng chuẩn khi nộp) |
|---|---|---|
| Hình chữ nhật (Quản trị viên, Nhân viên, Chủ cửa hàng) | Tác nhân (actor) | Thay bằng hình **người que**: thanh hình bên trái → mục **UML** → *Actor* |
| Hình viên thuốc | Use case | Có thể đổi sang hình **elip** (UML → *Use Case*), nền trắng |
| Khung có tiêu đề | Ranh giới hệ thống / phân hệ | Giữ nguyên |
| Đường liền không mũi tên | Tác nhân thực hiện use case | Giữ nguyên |
| Nét đứt `«include»` | Use case gốc **luôn** gọi use case kia (mũi tên từ gốc → được gọi) | Giữ nguyên |
| Nét đứt `«extend»` | Use case mở rộng, **chỉ khi có điều kiện** (mũi tên từ mở rộng → gốc) | Giữ nguyên |
| Mũi tên `«tổng quát hoá»` Chủ → Nhân viên | Chủ làm được mọi việc của Nhân viên | Đổi đầu mũi tên thành **tam giác rỗng** (Định dạng → Đường kẻ → đầu mũi tên *Block* không tô) |

Vì Chủ kế thừa Nhân viên, Chủ chỉ nối với các use case **chỉ Chủ được làm** (huỷ đơn, kiểm kê, sửa danh mục, báo cáo); các use case chung nối với Nhân viên.

**Sequence**:
| Ký hiệu | Nghĩa |
|---|---|
| `->>` mũi tên liền | Gọi hàm / gửi yêu cầu |
| `-->>` mũi tên đứt | Trả kết quả |
| `alt … else …` | Rẽ nhánh theo điều kiện |
| `loop` | Lặp (ví dụ: với mỗi món trong đơn) |
| Khối nền xanh "Transaction" | Các bước chạy trong **một giao dịch CSDL**: lỗi ở đâu thì huỷ toàn bộ (D09) |
| Thanh dọc (activate) | Khoảng thời gian thành phần đó đang xử lý |

Tên thành phần trong Sequence là **tên class thật** trong code (`OrderController`, `OrderService`, `StockLedger`…), tiện cho người đọc đối chiếu với mã nguồn.

## 4. Quan hệ với các file cũ
- `docs/design/erd.puml`, `usecase.puml`, `*.png`: bản PlantUML vẽ **trước** D15–D18 – đã cũ, giữ để tham khảo. Dùng bản trong thư mục này.
- `docs/design/usecase.drawio`: bản vẽ tay của SV; các biểu đồ Use Case ở đây đã áp dụng toàn bộ hướng dẫn trong `docs/design/FixUseCase.md`.
- Khi sửa CSDL (thêm migration) hoặc đổi luồng nghiệp vụ → sửa file `.mmd` tương ứng trong cùng lần sửa.
