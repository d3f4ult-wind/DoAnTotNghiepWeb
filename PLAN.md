# PLAN.md — Kế hoạch & tiến độ

- Thời gian còn lại: 16/11/2026 → ~cuối 12/2026 – đầu 1/2027 (hạn bảo vệ chưa có lịch, ≥ 1,5 tháng).
- Quỹ thời gian: vài buổi tối/tuần + Chủ nhật (~8–12 giờ/tuần).
- Nguyên tắc: **MVP (bán hàng + trừ kho) xong trước tuần 4**; giai đoạn 2 là phần cộng điểm.

## Tuần 1 (16–22/11) — Khởi tạo & thiết kế nền
- [x] Khởi tạo thư mục đồ án + AGENTS.md, PLAN.md, docs/
- [ ] `git init`, tạo repo GitHub (private) – **chưa làm, ưu tiên ngay**
- [x] Use Case diagram (`docs/design/usecase.puml`)
- [x] ERD + đặc tả bảng (`docs/design/erd.puml`, `docs/design/database.md`)
- [x] Khung code Spring Boot trong `app/` (entity, repo, service, controller, Flyway, frontend khung, dữ liệu demo)
- [ ] **Build & chạy thử lần đầu trên máy** (`mvn spring-boot:run -Dspring-boot.run.profiles=demo`), sửa lỗi compile nếu có
- [ ] Báo cáo Ch.1 Khảo sát (dàn ý)

## Tuần 2 (23–29/11) — Danh mục & nhập hàng
- [ ] Nhóm hàng, nhà phân phối, sản phẩm – API ✅ xong; giao diện: danh sách SP ✅, form thêm/sửa ⬜
- [ ] Tìm kiếm sản phẩm, hiển thị còn/hết hàng
- [ ] Nhập hàng – API ✅; giao diện ⬜
- [x] Dữ liệu giả lập (profile `demo`, 47 mặt hàng / 7 nhóm) – còn thiếu đơn bán mẫu
- [ ] Báo cáo Ch.2 Công nghệ

## Tuần 3 (30/11–6/12) — Bán hàng (cốt lõi)
- [ ] Lập đơn: nhiều món, tự tính tổng, giảm giá/sửa giá, người bán, hình thức TT, ghi chú + trạng thái nợ
- [ ] Lưu đơn + trừ kho trong 1 transaction, cảnh báo vượt tồn – API ✅; giao diện ⬜
- [ ] Lịch sử đơn (lọc ngày, người bán) – API ✅; giao diện ⬜
- [x] Đăng nhập (giữ phiên, ghi nhớ 30 ngày) + PIN chủ cho báo cáo (backend + trang login)
- [x] Sequence diagram – 8 luồng chính (`docs/diagram/sequence/`, Mermaid) – 03/12
- [ ] (tuỳ chọn) Activity diagram
- [ ] Báo cáo Ch.3 Phân tích thiết kế

## ⭐ Demo cho GVHD (tuần 30/11–6/12) — ưu tiên cao nhất
- [x] Build & chạy được bản demo (`.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"`) – 29/11: 7/7 test đạt, app chạy trên Java 25 + MySQL 8, API mục 5 huongdanchaytest chạy được
- [x] Backend bán hàng cho demo: xác nhận đơn + thanh toán, huỷ, thu nợ, lọc đơn còn nợ (`unpaidOnly`)
- [x] Dữ liệu demo: ~145 đơn bán 60 ngày (V901), đã chạy thử trên MariaDB – tồn khớp sổ kho
- [x] Toàn bộ backend comment chi tiết theo phong cách B + C (AGENTS.md quy tắc 9)
- [x] (Người làm frontend) Màn hình bán hàng: giỏ hàng (đơn nháp) → Xác nhận (thanh toán) / Huỷ (D18) – theo docs/frontendInstruction.md
- [x] (Người làm frontend) Màn hình nhập hàng, lịch sử đơn (cơ bản)
- [x] ~~Dùng tạm tài khoản chung (D01)~~ – không cần nữa: D15 đã làm xong trước demo (01/12)

## Tài khoản & phân quyền (D15) — backend xong 01/12, làm trước demo
- [x] Migration V2: `app_user` thêm vai trò (ADMIN/OWNER/STAFF), PIN băm, tên hiển thị, khoá; **giữ bảng `seller`**, nối bằng `app_user.seller_id` (xem D15 – ghi chú cài đặt)
- [x] Đổi người nhanh bằng PIN trên máy chung (`/api/session/switch`); điện thoại đăng nhập tài khoản riêng
- [x] Chỉ OWNER xem báo cáo / huỷ đơn hoàn thành / kiểm kê / sửa danh mục; ADMIN chỉ quản lý tài khoản (`SecurityConfig`)
- [x] API quản lý tài khoản cho ADMIN (`/api/admin/users`) + tự đổi mật khẩu / PIN
- [x] Dữ liệu demo V902: 5 tài khoản (admin, bo, me, con, nhanvien)
- [ ] **SV chạy kiểm tra**: `DROP DATABASE qlbh_demo` → `mvnw test` → chạy demo, thử đổi người, thử nhân viên bị chặn báo cáo
- [x] (Frontend) Cập nhật theo `frontendInstruction.md` mục 7 – xong 01/12 (commit "Done Frontend")
- [x] Xoá API tương thích cũ (`sellerId` trong đơn, `ownerUnlocked`, `/api/owner/*`, `Api.withOwnerPin`) – 03/12
- [x] OrderService / InventoryService / ReportService không gọi thẳng repository module khác (D13)
- [x] Use Case (tổng quát + 5 phân hệ, áp dụng FixUseCase.md) + ERD theo D15–D18 – bản Mermaid ở `docs/diagram/` (03/12)
- [x] Use Case bản draw.io gốc `docs/diagram/usecase.drawio` (6 trang, người que / elip / package như bản vẽ của SV) – 05/12
- [ ] SV mở `usecase.drawio`, dán ERD + Sequence (Mermaid) vào draw.io, xuất PNG cho báo cáo

## Tuần 4 (7–13/12) — Cloud & demo lần 1
- [ ] ⏸ Thuê VPS, Docker Compose, domain + HTTPS (Caddy) – **tạm hoãn đến khi gặp khách** (03/12)
- [ ] ⏸ Backup mysqldump hằng đêm + bản sao về PC quán; thử khôi phục – tạm hoãn cùng mục trên
- [x] Báo cáo doanh thu ngày/tuần/tháng, hàng sắp hết – API + giao diện ✅
- [ ] Tinh chỉnh giao diện điện thoại
- [ ] **CN 13/12: demo tại quán lần 1**, ghi góp ý

## Tuần 5 (14–20/12) — Giai đoạn 2
- [x] Bán chạy, bán chậm (30 ngày), lợi nhuận gộp – **API xong 01/12** (đã đối chiếu SQL trên dữ liệu demo: lãi gộp ~20%); giao diện ✅ (01/12)
- [x] Xuất Excel sổ doanh thu mẫu S1a-HKD (F16, D20) – 03/12, đối chiếu mẫu chính thức Công báo
- [x] Kiểm kê điều chỉnh (F17); tra đơn theo sản phẩm (F18, D21) – 03/12
- [ ] ⏸ F19 nhập sản phẩm từ Excel – tạm hoãn (SV quyết định 03/12)
- [ ] Sửa theo góp ý lần 1
- [ ] Báo cáo Ch.4 Triển khai

## Tuần 6 (21–27/12) — Kiểm thử & dùng thử
- [ ] Viết + chạy test case (`docs/design/testcases.md`)
- [ ] Quán dùng thử lần 2, ghi góp ý, sửa
- [ ] Báo cáo Ch.5 Kiểm thử & đánh giá

## Tuần 7 (28/12–đầu 1) — Hoàn thiện
- [ ] Hoàn thiện báo cáo, slide, tập demo, chuẩn bị câu hỏi phản biện

---
## Nhật ký
<!-- Mỗi buổi: ngày — đã làm — đang dở — bước tiếp theo -->
- 2026-11-20 — Tạo khung repo (AGENTS.md, CLAUDE.md, PLAN.md, docs/requirements.md, docs/decisions.md). Tiếp theo: git init, Use Case + ERD.
- 2026-11-20 (tối) — Vẽ Use Case + ERD (PlantUML → PNG), đặc tả CSDL; dựng khung code Spring Boot 3.5 (55 file Java, đã kiểm tra cú pháp nhưng CHƯA build được do môi trường AI không tải được Maven). Tiếp theo: build & chạy demo trên máy, sửa lỗi compile; rồi làm giao diện bán hàng.
- 2026-11-29 — Đối chiếu repo tham khảo E:\thesis: giữ kiến trúc modular monolith (D13); áp dụng Maven Wrapper, .gitattributes, .gitignore chuẩn (D14). Thầy cần demo trong tuần 30/11–6/12 → ưu tiên màn hình bán hàng. Tiếp theo: thảo luận lại Use Case của SV (file drawio, 5 trang) trước khi code.
- 2026-11-29 (tối) — Thảo luận Use Case của SV. Chốt: D15 phân quyền ADMIN/CHỦ(bố, mẹ, con gái)/NHÂN VIÊN + đổi người bằng PIN (thay D01, làm sau demo); D16 gác biến thể; D17 bỏ “hàng đầy”, nhập hàng thuộc module Kho; D18 đơn nháp trên màn hình → xác nhận kèm thanh toán / huỷ. Cập nhật requirements.md. Tiếp theo: làm màn hình bán hàng cho demo.
- 2026-11-29 (tối, tiếp) — Phân công: SV + AI làm backend/CSDL, người khác làm frontend theo docs/frontendInstruction.md (mới). Viết docs/design/FixUseCase.md hướng dẫn sửa Use Case. Tiếp theo: chốt phong cách comment rồi code backend cho demo.
- 2026-11-29 (khuya) — Chốt phong cách comment B + C (ưu tiên B, không thẻ HTML). Viết lại toàn bộ 55 file Java theo phong cách mới; sửa ranh giới module (D13); thêm bộ lọc đơn còn nợ; thêm V901 đơn mẫu 60 ngày (đã chạy thử SQL trên MariaDB: 145 đơn, tồn = tổng sổ kho, doanh thu ~72tr/tháng hợp hộ < 1 tỷ). Java mới kiểm tra cú pháp, CHƯA compile – cần SV chạy `.\mvnw.cmd test` và `spring-boot:run` demo.
- 2026-11-29 (23h) — SV chạy thử: `mvnw test` 7/7 đạt; app demo khởi động OK; kiểm tra sơ các API ở huongdanchaytest.md mục 5 – chạy được (chưa kiểm kỹ logic). Ghi chú: máy dev dùng JDK 25 (JAVA_HOME = C:\Program Files\Java\jdk-25.0.5.1); console PowerShell cần `[Console]::OutputEncoding = [Text.Encoding]::UTF8` để log hiện đúng tiếng Việt. Tiếp theo: git + GitHub, giao frontendInstruction cho người làm frontend.
- 2026-11-30 (0h) — Có frontend demo đủ 5 màn hình (bán hàng, sản phẩm, kho, đơn hàng, báo cáo) – HTML + Bootstrap + JS thuần, responsive (bảng → thẻ trên điện thoại, thanh xác nhận cố định ở đáy). AI rà soát: gọi đúng API, có chống XSS, thu nợ gửi đúng TỔNG đã trả. Tiếp theo: SV tự bấm thử trên PC + điện thoại, commit + nhánh backup.
- 2026-12-01 — Lịch demo chưa có nên làm tiếp phần 4 + 5. **Phần 4 (báo cáo):** API bán chạy (theo số lượng / doanh thu), bán chậm (mặc định 30 ngày, cấu hình `app.report.slow-moving-days`), lợi nhuận gộp (theo ngày/tuần/tháng); 10 unit test. **Phần 5 (D15):** migration V2 (vai trò, PIN, khoá, `seller_id`), demo V902 (5 tài khoản), đổi người bằng PIN, API quản lý tài khoản ADMIN, phân quyền trong SecurityConfig; bỏ PIN chủ D01 (xoá OwnerPinService / OwnerPinInterceptor / WebConfig); thêm 9 unit test (UserSwitchServiceTest, AccountServiceTest). Giữ API tương thích để giao diện cũ chạy tiếp. Cập nhật frontendInstruction (mục 7 = việc frontend cần làm), decisions (D15 ghi chú cài đặt), requirements, README, AGENTS, database.md. Java mới kiểm tra cú pháp, **CHƯA compile** – cần SV: `DROP DATABASE qlbh_demo;` → `.\mvnw.cmd test` → chạy demo, đăng nhập `me/me123`, thử đổi người (PIN bo=1111, nhanvien=4444). Tiếp theo: xuất Excel S1a (F16) hoặc chuẩn bị triển khai cloud.
- 2026-12-01 (tối) — Nâng cấp toàn bộ giao diện hướng 1 (HTML/CSS/JS thuần + Be Vietnam Pro + Bootstrap Icons + bảng màu POS hiện đại + bottom tab bar điện thoại) và hoàn thiện 7/7 đầu mục phân quyền D15 + 3 báo cáo mới theo `docs/frontendInstruction.md` (01/12): thanh "Đang bán" + modal Đổi người bằng PIN, tự đổi mật khẩu/PIN, trang `admin.html` cho ADMIN, bỏ `sellerId` ở màn Bán hàng, ẩn chức năng/giá nhập với STAFF, 4 tab Báo cáo (Doanh thu / Bán chạy / Bán chậm / Lợi nhuận gộp), cập nhật `login.html` với tài khoản demo mới. Đã kiểm tra cú pháp 9 file JS (`node --check`) và đối chiếu 223/223 ID DOM. Tiếp theo: SV chạy thử bản demo trên PC & 360px, sau đó có thể xoá các API tương thích cũ ở backend.
- 2026-12-03 — Frontend làm xong D15 + 3 báo cáo (AI rà soát: gọi đúng API, ẩn theo vai trò, chống XSS OK). **Thứ tự còn lại do SV chốt:** (1) code → (2) biểu đồ → (3) báo cáo; **triển khai cloud + kiểm thử tại quán tạm hoãn** đến khi gặp được khách; F19 tạm hoãn. Hôm nay làm phần code còn lại: xoá API tương thích cũ; **F16** xuất sổ doanh thu Excel mẫu S1a-HKD (đối chiếu mẫu chính thức trên Công báo, mỗi ngày một dòng, thông tin hộ kinh doanh qua `APP_SHOP_*` – D20), nút "Tải sổ doanh thu (Excel)" ở tab Doanh thu; **F18** lọc đơn theo sản phẩm (`productId`, ô gợi ý ở trang Đơn hàng – D21); thêm 3 unit test (ExcelExportServiceTest). Java mới kiểm tra cú pháp, CHƯA compile – SV chạy `.\mvnw.cmd test` (kỳ vọng 25/25) rồi thử tải Excel + lọc theo sản phẩm. Tiếp theo: **sửa biểu đồ** (Use Case theo FixUseCase.md, ERD theo D15, Activity/Sequence).
- 2026-12-03 (tối) — Bắt đầu phần biểu đồ: tạo `docs/diagram/` gồm 15 file Mermaid để dán vào draw.io – **ERD** (11 bảng theo V1 + V2), **Use Case** (tổng quát + 5 phân hệ, đã áp dụng toàn bộ FixUseCase.md; Mermaid không có loại use case nên vẽ bằng flowchart, README hướng dẫn đổi sang hình người que / tam giác rỗng), **Sequence** 8 luồng (đăng nhập, đổi người PIN, xác nhận đơn, thu nợ, huỷ đơn, nhập hàng, kiểm kê, báo cáo + xuất Excel) dùng tên class thật. Đã kiểm tra cú pháp cả 15 file bằng Mermaid 11. Tiếp theo: SV dán vào draw.io, xuất PNG; sau đó viết báo cáo.
- 2026-12-05 — SV nhận xét Use Case bản Mermaid khó nhìn so với bản vẽ tay → làm lại thành file draw.io gốc `docs/diagram/usecase.drawio` (sinh bằng `scripts/gen_usecase_drawio.py`): cùng phong cách bản của SV (người que, elip nền trắng, swimlane, package SysML), Nhân viên trái / Chủ phải, thêm tác nhân trừu tượng "Người dùng" (Nhân viên, Quản trị viên kế thừa), mỗi tác nhân chỉ nối use case chính, bước con dùng include/extend; kiểm tra tự động không có đường nối cắt qua elip. Bản Mermaid `usecase/*.mmd` giữ làm bản phụ. ERD + Sequence vẫn dùng Mermaid.
- 2026-12-05 (tiếp) — **Rà soát kịch bản xấu** theo phản hồi tester (happy case OK, worst case tệ). Kết quả: `docs/review/kich-ban-xau.md` (~45 kịch bản, 6 nhóm). Đã sửa: (1) **D22** – xử lý lỗi tập trung viết lại, thông báo tiếng Việt có tên trường; lỗi bất ngờ trả mã `E-XXXXXX` + ghi bảng `error_log` (V3) + trang **Nhật ký lỗi** cho ADMIN; giới hạn số (tiền nguyên ≤ 10 tỷ, số lượng ≤ 2 số lẻ…) ở cả frontend (không gõ được chữ, báo dưới ô) và backend; khoá dòng đơn khi huỷ / thu nợ; chỉ CHỦ giảm được tiền đã trả; khoá tài khoản → đăng xuất ngay; cố định giờ VN. (2) **D23** – ẩn NPP không làm mất NPP ở sản phẩm; chặn ẩn nhóm còn hàng; khôi phục mục đã ẩn; báo trùng tên/mã rõ ràng; chặn bán/nhập sản phẩm đã ngừng. Thêm 10 unit test (CatalogRulesTest, PaymentRulesTest, FieldLabelsTest). Java mới kiểm tra cú pháp, **CHƯA compile** – SV chạy `.\mvnw.cmd test` (kỳ vọng 35/35), chạy demo (V3 tự áp dụng), nhờ tester kiểm lại theo mục 7 của file rà soát. Còn hạn chế ghi ở mục 6 (huỷ phiếu nhập, giới hạn sai mật khẩu, báo lỗi tức thì).
- 2026-12-05 (tối) — (1) Viết `docs/NGHIEP_VU.md`: đặc tả nghiệp vụ cho người/AI refactor (17 bất biến INV-xx, 22 nghiệp vụ kèm thứ tự bước, bẫy đã gặp, ma trận quyền, hợp đồng API, thứ tự refactor, checklist trước merge, bộ hồi quy R1–R16); AGENTS.md luật 12 trỏ tới file này. (2) Viết báo cáo LaTeX `report_latex/` theo mẫu của trường: bìa, tóm tắt (Việt + Anh), danh mục viết tắt, Chương 1–6, Phụ lục B (đặc tả use case bổ sung) và C (47 kịch bản kiểm thử + 48 API, sinh bằng `scripts/gen_phu_luc_c.py`), 21 tài liệu tham khảo; bỏ 2 phần hướng dẫn của mẫu khỏi bản in. Thêm 11 biểu đồ Mermaid mới (`docs/diagram/report/`, `sequence/09`), ERD thêm `error_log`; đã xuất sẵn 15 PNG. Biên dịch thử pdfLaTeX OK (86 trang). Còn lại cho SV: xuất 6 hình use case từ draw.io (nên thêm 2 use case mới trước), chụp 8 ảnh giao diện, điền các `TODO(SV)` (xem `report_latex/HUONG_DAN_HINH.md`).
