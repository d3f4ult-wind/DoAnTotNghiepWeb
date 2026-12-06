# AGENTS.md — Hướng dẫn cho AI/người làm việc trong repo này

> Mọi AI (Claude, Codex, Copilot…) đọc file này TRƯỚC, sau đó đọc `PLAN.md` để biết đang làm đến đâu.

## 1. Đề tài
- **Tên:** Xây dựng website quản lý bán hàng và tồn kho cho cửa hàng vật liệu xây dựng.
- **Loại:** Đồ án tốt nghiệp cử nhân, ĐHBK Hà Nội – Trường CNTT&TT. SV: Lê Nam Phong (20225149). GVHD: Đặng Tuấn Linh.
- **Khách hàng:** hộ kinh doanh gia đình (bố, mẹ, con gái – 3 người bán), hàng: điện nước, lọc nước, bếp từ, điện lạnh, gia dụng, thiết bị vệ sinh, gạch ốp lát.
- **Mục tiêu SV:** qua môn, sản phẩm chạy được thật. **Ưu tiên đơn giản, dễ dùng** (khách từng bỏ Sapo vì phức tạp; bố mẹ đã lớn tuổi).

## 2. Công nghệ
| Lớp | Công nghệ |
|---|---|
| Backend | Java 17+, Spring Boot 3.5, Spring Data JPA, Spring Security, Flyway, Lombok, Maven |
| CSDL | MySQL 8 |
| Frontend | **Tự chọn** (D19) – bản khởi đầu: HTML + Bootstrap 5 + JS thuần trong `src/main/resources/static`. Bắt buộc: same-origin, CSRF, build ra file tĩnh vào `static/`, **responsive** (xem `docs/frontendInstruction.md`) |
| Xuất Excel | Apache POI |
| Sơ đồ | PlantUML (`docs/design/*.puml`) |
| Triển khai | 1 VPS, Docker Compose (app + MySQL + Caddy HTTPS + job backup mysqldump hằng đêm) |

## 3. Cấu trúc thư mục (dự kiến)
```
AGENTS.md / CLAUDE.md   hướng dẫn cho AI
PLAN.md                 kế hoạch + checklist + nhật ký từng buổi
docs/requirements.md    yêu cầu (đã xác nhận / đề xuất / chưa xác nhận)
docs/decisions.md       quyết định thiết kế + lý do (dùng để trả lời phản biện)
docs/frontendInstruction.md  mô tả API cho người làm frontend – SỬA API THÌ PHẢI CẬP NHẬT FILE NÀY
docs/design/            sơ đồ .puml, ERD, API, test case
app/                    project Spring Boot
scripts/                script phụ (sinh dữ liệu demo…)
deploy/                 docker-compose, Caddyfile, script backup
report/                 báo cáo đồ án, slide
```

## 4. Luật bắt buộc
1. **Không tự biến đề xuất thành yêu cầu của khách.** Mọi tính năng phải truy được về `docs/requirements.md` và ghi rõ nguồn: KH (khách xác nhận) / SV (sinh viên đề xuất).
2. **Dữ liệu giả lập tách riêng** (profile `demo`, file seed riêng). Triển khai thật cho quán → DB trống, không nạp dữ liệu demo.
3. **Lưu đơn và trừ kho phải trong cùng một transaction.** Không cho tồn kho âm trừ khi người dùng xác nhận.
4. Tiền dùng `BigDecimal` / `DECIMAL(15,0)` (VND, không có số lẻ). Không dùng `double` cho tiền.
5. Giao diện tiếng Việt, chữ to, nút lớn, dùng được trên điện thoại.
6. Không commit mật khẩu/secret; dùng biến môi trường / `.env` (có `.env.example`).
7. Sau mỗi buổi làm việc: **tick checklist và ghi 2–3 dòng nhật ký vào `PLAN.md`**. Quyết định mới → ghi `docs/decisions.md`.
8. Thay đổi nhỏ, chạy được sau mỗi bước. Không viết lại cả module khi không được yêu cầu.
9. **Comment thật chi tiết bằng tiếng Việt** ở mọi file (Java, SQL, HTML, JS, YAML). Người đọc giả định là người mới, cần đọc đến đâu hiểu đến đó và dễ bàn giao. Phong cách đã chốt (**B + C, ưu tiên B**):
   - **Đầu file / class:** file làm gì, thuộc module nào, ai gọi nó.
   - **Đầu hàm (Javadoc):** mục đích; *Ví dụ* cụ thể bằng số liệu của quán; *Tại sao* làm như vậy (nếu không hiển nhiên); `@param`, `@return`, `@throws` (các mã lỗi). **KHÔNG dùng thẻ HTML** (`<p>`, `<b>`…) – chỉ dùng chữ thường, gạch đầu dòng `-`.
   - **Trong thân hàm:** chia `// Bước 1: …`, `// Bước 2: …`; giải thích cả **cú pháp Java/Spring** (annotation, `compareTo`, stream, lambda, `Optional`, dirty checking…) ở **lần đầu xuất hiện trong mỗi file**; lần sau chỉ ghi ngắn.
   - Mẫu chuẩn: `sales/OrderService.java`.
10. **Phân công:** AI/SV làm backend + CSDL; frontend do người khác làm theo `docs/frontendInstruction.md`. Mỗi khi thêm / đổi API, cập nhật file đó trong cùng lần sửa.
11. **Lỗi & dữ liệu đầu vào (D22, D23):** không tự bắt lỗi rồi trả 500 trong controller – ném `ApiException(status, CODE, "câu tiếng Việt")`, còn lại để `common/GlobalExceptionHandler` xử lý (lỗi bất ngờ tự ghi `error_log` + trả mã `E-XXXXXX`). Trường tiền / số lượng mới trong DTO dùng giới hạn ở `common/Limits` (`@Digits` + `@DecimalMax`); tên trường mới thêm nhãn tiếng Việt vào `common/FieldLabels`. Không bao giờ xoá thật danh mục – xoá mềm theo D23. Kịch bản xấu cần thử: `docs/review/kich-ban-xau.md`.
12. **Trước khi refactor / viết lại code nghiệp vụ: đọc `docs/NGHIEP_VU.md`** (bất biến INV-xx, thứ tự các bước, bẫy đã từng gặp, checklist trước khi merge).

## 5. Lệnh thường dùng
```bash
cd app && .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"   # Windows; Linux: ./mvnw ...
cd app && .\mvnw.cmd spring-boot:run                                      # chạy thật (cần DB_PASSWORD, APP_PASSWORD của ADMIN đầu tiên)
cd app && .\mvnw.cmd test                                                 # unit test (không cần cài Maven – Maven Wrapper)
java -jar plantuml.jar -tpng docs/design/*.puml                    # vẽ lại sơ đồ
```

## 6. Quy ước code
- Kiến trúc **Modular Monolith** (D13): module chỉ gọi nhau qua Service công khai, KHÔNG gọi Repository của module khác.
- Gói theo chức năng: `auth, catalog, seller, sales, inventory, report, common, config` dưới `vn.edu.hust.qlbh`.
- Mỗi chức năng: Entity → Repository → Service (`@Transactional`, chứa nghiệp vụ) → Controller (REST `/api/...`, chỉ gọi service) → DTO dạng `record`.
- Không trả Entity ra ngoài API; luôn map sang DTO bên trong transaction.
- **Mọi thay đổi tồn kho đi qua `inventory.StockLedger`** sau khi khoá sản phẩm bằng `ProductRepository.findAllByIdForUpdate`.
- Thay đổi schema = thêm file Flyway mới `V2__...sql`. **KHÔNG sửa file migration đã chạy (V1, V900, V901…), kể cả sửa comment** – Flyway so checksum và sẽ báo lỗi khi khởi động. Dữ liệu demo ở `db/demo` (V900+), sinh bằng `scripts/gen_demo_*.py`.
- Lỗi nghiệp vụ: ném `ApiException` (có `code` để frontend xử lý).
- Frontend: mỗi trang 1 file HTML trong `static/`, dùng `Api.get/post…` trong `js/api.js`, menu từ `js/layout.js`.
- Chỗ chưa làm đánh dấu `TODO (giai đoạn N – Fxx)`.
- **Phân quyền (D15)** đặt tập trung trong `config/SecurityConfig` theo URL + method. Thêm API mới → thêm luật quyền ở đó **và** cập nhật cột quyền trong `docs/frontendInstruction.md`. Lấy người đang dùng trong controller bằng `@AuthenticationPrincipal AppUserPrincipal me` (không nhận `sellerId` / `userId` từ client).
- Mật khẩu và PIN luôn băm bằng `PasswordEncoder` (bcrypt); không bao giờ trả về trong API hay ghi log.
