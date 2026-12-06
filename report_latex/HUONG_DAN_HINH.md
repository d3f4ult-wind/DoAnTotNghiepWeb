# Hướng dẫn hình ảnh cho báo cáo ĐATN

Mọi hình trong báo cáo được chèn bằng lệnh `\hinhve[độ rộng]{tên file}{chú thích}{nhãn}` (định nghĩa trong `DoAn.tex`).
- File **đã có** trong `Hinhve/` → in ảnh.
- File **chưa có** → in khung **"CHÈN HÌNH: Hinhve/…"**, báo cáo vẫn biên dịch được. Chỉ cần đặt file đúng tên vào `Hinhve/` rồi biên dịch lại, không phải sửa `.tex`.

Biên dịch: `pdflatex DoAn` → `bibtex DoAn` → `pdflatex DoAn` → `pdflatex DoAn` (hoặc dùng Overleaf / TeXstudio với trình biên dịch pdfLaTeX + BibTeX).

## 1. Hình ĐÃ XUẤT SẴN (từ Mermaid) – không cần làm gì

Đã xuất ngày 05/12/2026 bằng `mmdc -i <nguồn> -o Hinhve/<file> -s 3 -b white`. Sửa file `.mmd` thì xuất lại bằng lệnh đó (cài: `npm i -g @mermaid-js/mermaid-cli`), hoặc dán mã vào https://mermaid.live rồi tải PNG.

| File trong `Hinhve/` | Nguồn Mermaid (trong `docs/diagram/`) | Vị trí trong báo cáo |
|---|---|---|
| `activity_ban_hang.png` | `report/activity-01-quy-trinh-ban-hang.mmd` | Hình 2.x – quy trình bán hàng |
| `activity_kho.png` | `report/activity-02-luan-chuyen-kho.mmd` | Hình 2.x – luân chuyển hàng hoá |
| `activity_xac_nhan_don.png` | `report/activity-03-xac-nhan-don.mmd` | Hình 2.x – xử lý xác nhận đơn |
| `activity_nhap_hang.png` | `report/activity-04-nhap-hang.mmd` | Phụ lục B |
| `activity_kiem_ke.png` | `report/activity-05-kiem-ke.mmd` | Phụ lục B |
| `kien_truc.png` | `report/arch-01-kien-truc.mmd` | Hình 4.1 – kiến trúc tổng thể |
| `package_tong_quan.png` | `report/package-01-tong-quan.mmd` | Hình 4.2 – biểu đồ gói |
| `class_goi_ban_hang_kho.png` | `report/class-01-ban-hang-kho.mmd` | Hình 4.3 – thiết kế gói |
| `class_chi_tiet.png` | `report/class-02-chi-tiet.mmd` | Hình 4.x – thiết kế lớp |
| `seq_xac_nhan_don.png` | `sequence/03-xac-nhan-don-ban-hang.mmd` | Hình 4.x |
| `seq_huy_don.png` | `sequence/05-huy-don-hoan-kho.mmd` | Hình 4.x |
| `seq_bao_cao_excel.png` | `sequence/08-bao-cao-va-xuat-excel.mmd` | Hình 4.x |
| `erd.png` | `erd.mmd` (đã thêm bảng `error_log`) | Hình 4.x – ERD |
| `trien_khai.png` | `report/deploy-01-trien-khai.mmd` | Hình 4.x – triển khai (dự kiến) |
| `seq_xu_ly_loi.png` | `sequence/09-xu-ly-loi-bat-ngo.mmd` | Hình 5.1 – xử lý lỗi |

> Nếu muốn vẽ lại đẹp hơn trong draw.io: draw.io → Arrange → Insert → Advanced → Mermaid, dán mã, chỉnh, rồi Export PNG **đúng tên file** ở trên để ghi đè.

## 2. Hình BẠN CẦN TỰ XUẤT – use case (draw.io)

Nguồn: `docs/diagram/usecase.drawio` (6 trang). Mở bằng draw.io → chọn trang → **File > Export as > PNG** (Zoom 200 %, Border 10, nền trắng) → lưu vào `report_latex/Hinhve/` với tên:

| Trang draw.io | Tên file |
|---|---|
| Hệ thống quản lý bán hàng và tồn kho | `usecase_tong_quat.png` |
| Phân hệ Tài khoản và đăng nhập | `usecase_tai_khoan.png` |
| Phân hệ Sản phẩm và danh mục | `usecase_san_pham.png` |
| Phân hệ Kho hàng | `usecase_kho.png` |
| Phân hệ Bán hàng | `usecase_ban_hang.png` |
| Phân hệ Báo cáo | `usecase_bao_cao.png` |

**Trước khi xuất, nên bổ sung 2 use case mới** (sau đợt rà soát 05/12/2026, báo cáo đã nhắc tới):
- Trang tổng quát + trang Tài khoản: Quản trị viên — **"Xem nhật ký lỗi hệ thống"**.
- Trang Sản phẩm: Chủ cửa hàng — **"Khôi phục mục đã ẩn"** (`<<extend>>` của "Quản lý sản phẩm, nhóm hàng, NPP").

## 3. Hình BẠN CẦN TỰ CHỤP – giao diện (Chương 4, mục 4.3.3 và 4.2.1)

Chạy bản demo (`.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"`), đăng nhập `me` / `me123`, chụp màn hình (nên phóng trình duyệt 100 %, cửa sổ ~1366 px, cắt bỏ thanh trình duyệt):

| Tên file | Chụp gì |
|---|---|
| `mockup_ban_hang.png` | Bản **thiết kế** màn bán hàng (mockup / phác thảo đã đưa chủ quán xem). Không có mockup riêng thì dùng ảnh bản demo đầu tiên và sửa chú thích |
| `ui_ban_hang.png` | Màn Bán hàng: đã tìm 1 sản phẩm, giỏ có 2–3 món, thấy tồn kho + màu trạng thái |
| `ui_thieu_hang.png` | Hộp cảnh báo không đủ hàng khi xác nhận đơn (đặt số lượng > tồn rồi bấm Xác nhận) |
| `ui_don_hang.png` | Màn Đơn hàng: bật lọc "Còn nợ", mở chi tiết 1 đơn có nút Thu nợ / Huỷ |
| `ui_kho.png` | Màn Kho: danh sách sắp hết + sổ kho của 1 sản phẩm |
| `ui_bao_cao.png` | Màn Báo cáo, thẻ Doanh thu theo tháng (có nút Tải Excel) |
| `ui_excel_s1a.png` | File Excel sổ doanh thu S1a-HKD mở trong Excel |
| `ui_dien_thoai.png` | Màn bán hàng trên điện thoại (F12 → chế độ thiết bị, 360 × 800) |

## 4. Các chỗ còn đánh dấu TODO(SV) trong `.tex`

Tìm chuỗi `TODO(SV)` trong thư mục `report_latex/` (VS Code: Ctrl+Shift+F). Gồm: học hàm học vị GVHD, ngày phỏng vấn, IDE, lời cảm ơn, cột **Kết quả** của các ca kiểm thử tay (lệnh `\kq` in ra "…"), kết quả dùng thử tại quán, phần triển khai thực tế, tên chính xác Thông tư 152 trong `.bib`.
