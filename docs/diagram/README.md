# Biểu đồ: ERD, Use Case, Sequence

> - **Use Case: dùng file `usecase.drawio`** (draw.io gốc, 6 trang, hình chuẩn UML – người que, elip, khung hệ thống, package – cùng phong cách bản vẽ tay của SV). Mở thẳng bằng draw.io, **không cần dán Mermaid** (xem mục 1A).
> - **ERD và Sequence:** mỗi file `.mmd` là **một biểu đồ** viết bằng Mermaid. Mở file, copy toàn bộ nội dung, dán vào draw.io là có hình (mục 1).
> Nội dung bám theo code thật và các quyết định D09–D21 trong `docs/decisions.md`. Cập nhật: **03/12/2026**.
> Cả 15 file `.mmd` đã kiểm tra cú pháp bằng thư viện Mermaid 11 (không có lỗi).

## 1A. Mở Use Case (`usecase.drawio`)

1. Vào https://app.diagrams.net → **Tệp (File) → Mở từ (Open from) → Thiết bị (Device)** → chọn `docs\diagram\usecase.drawio`
   (hoặc kéo thả file vào cửa sổ draw.io; dùng draw.io bản cài máy thì bấm đúp file).
2. 6 trang ở thanh dưới cùng: **Tổng quát, Tài khoản và đăng nhập, Sản phẩm và danh mục, Kho hàng, Bán hàng, Báo cáo**.
3. Sửa trực tiếp như bản vẽ thường (kéo elip, sửa chữ). Xuất ảnh: **Tệp → Xuất dưới dạng → PNG** (chọn "Tất cả các trang" nếu cần).
4. File được sinh bằng `scripts/gen_usecase_drawio.py` (mọi toạ độ, quan hệ nằm trong script). Đã sửa tay trong draw.io thì coi file `.drawio` là bản chính, **đừng chạy lại script** (sẽ ghi đè).

Cách bố trí (để hình dễ đọc, không có đường cắt qua elip – đã kiểm tra tự động):
- **Nhân viên** (và Người dùng, Quản trị viên) đứng **bên trái** khung hệ thống; **Chủ cửa hàng** đứng **bên phải**, nối với các use case **chỉ Chủ được làm**.
- **Người dùng** là tác nhân trừu tượng (chung cho mọi tài khoản): Đăng nhập, Đăng xuất, Đổi mật khẩu / PIN. **Nhân viên** và **Quản trị viên** kế thừa Người dùng; **Chủ cửa hàng** kế thừa Nhân viên (mũi tên tam giác rỗng, đi vòng dưới khung).
- Mỗi tác nhân chỉ nối vào **use case chính**; các bước con gắn bằng `<<include>>` (luôn làm) hoặc `<<extend>>` (có điều kiện). Ví dụ: Nhân viên → *Lập đơn nháp*; *Lập đơn nháp* `<<include>>` *Thêm sản phẩm vào đơn*; *Sửa số lượng*, *Nhập thông tin khách*, *Huỷ đơn nháp* `<<extend>>` *Lập đơn nháp*. Đây là điểm khác nhỏ so với `FixUseCase.md` (ở đó nối thẳng Nhân viên tới từng bước) – gọn hơn và vẫn đúng chuẩn UML.

Các file `usecase/*.mmd` (Mermaid) là **bản phụ** vẽ sớm hơn – Mermaid không có hình người que / elip nên trông kém; dùng `usecase.drawio`.

## 1. Cách đưa file Mermaid (ERD, Sequence) vào draw.io (app.diagrams.net)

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
| **`usecase.drawio`** | **Use Case – bản chính** (6 trang: tổng quát + 5 phân hệ), hình chuẩn UML | Chương 3 – Phân tích, đặc tả use case |
| `usecase/00-tong-quat.mmd` | (bản phụ Mermaid) Use Case tổng quát | – |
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

**Use Case – bản phụ Mermaid** (`usecase/*.mmd`; bản chính `usecase.drawio` đã dùng đúng ký hiệu UML nên không cần chỉnh) – Mermaid **không có** loại biểu đồ Use Case riêng, nên được vẽ bằng flowchart:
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

## Bổ sung 05/12/2026 – hình cho báo cáo LaTeX
- `report/` – biểu đồ phục vụ báo cáo: hoạt động (`activity-01..05`), kiến trúc (`arch-01`), gói (`package-01`), lớp (`class-01`, `class-02`), triển khai (`deploy-01`).
- `sequence/09-xu-ly-loi-bat-ngo.mmd` – luồng xử lý lỗi bất ngờ + nhật ký lỗi (D22).
- `erd.mmd` đã thêm bảng `ERROR_LOG` (migration V3).
- Ảnh PNG đã xuất sẵn vào `report_latex/Hinhve/`; bảng đối chiếu tên file ↔ nguồn: `report_latex/HUONG_DAN_HINH.md`.
