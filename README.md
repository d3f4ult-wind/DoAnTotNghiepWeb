# Website quản lý bán hàng và tồn kho

> **Đọc file này trước tiên.** Nó giải thích dự án là gì, mỗi thư mục / file dùng để làm gì, cách chạy, và nên đọc tiếp file nào.
> Muốn biết **đang làm đến đâu** → xem [`PLAN.md`](PLAN.md) (file này không ghi tiến độ để tránh bị cũ).

---

## 1. Dự án là gì?

- **Đồ án tốt nghiệp cử nhân** – Lê Nam Phong (MSSV 20225149), Trường CNTT&TT, ĐHBK Hà Nội. GVHD: Đặng Tuấn Linh.
- **Đề tài:** Xây dựng website quản lý bán hàng và tồn kho cho cửa hàng vật liệu xây dựng.
- **Khách hàng thật:** một hộ kinh doanh gia đình (3 người bán: bố, mẹ, con gái) bán điện nước, lọc nước, bếp từ, điện lạnh, gia dụng, thiết bị vệ sinh, gạch ốp lát. Hiện ghi sổ tay, không theo dõi tồn kho.
- **Vấn đề chính cần giải quyết:** biết còn hàng hay không trước khi bảo khách chờ; tự tính tiền; xem doanh thu; bảo mật doanh thu.
- **Nguyên tắc:** đơn giản, dễ dùng cho người lớn tuổi (cửa hàng từng bỏ phần mềm Sapo vì quá phức tạp).

Chi tiết yêu cầu: [`docs/requirements.md`](docs/requirements.md). Lý do các lựa chọn thiết kế: [`docs/decisions.md`](docs/decisions.md).

---

## 2. Nên đọc theo thứ tự nào?

| Bạn là… | Đọc theo thứ tự |
|---|---|
| **Người mới nhận dự án** | README (file này) → `docs/requirements.md` → `docs/decisions.md` → `docs/diagram/` (sơ đồ) → code theo mục 4 và 5 bên dưới |
| **Muốn biết tiến độ** | `PLAN.md` (checklist + nhật ký từng buổi) |
| **AI (Claude, Codex…)** | `AGENTS.md` (luật, quy ước) → `PLAN.md` |
| **Người làm frontend** | `docs/frontendInstruction.md` (đủ để làm, không cần đọc code Java) |
| **Giảng viên / hội đồng** | README → `docs/diagram/` → chạy thử theo mục 6 |

---

## 3. Sơ đồ thư mục tổng quát

```
E:\DoAnTotNghiepWeb\
├── README.md                  ← BẠN ĐANG Ở ĐÂY: giới thiệu + bản đồ toàn bộ dự án
├── PLAN.md                    ← Kế hoạch 7 tuần, checklist, nhật ký từng buổi làm việc
├── AGENTS.md                  ← Hướng dẫn cho AI: công nghệ, luật bắt buộc, quy ước code
├── CLAUDE.md                  ← Chỉ trỏ sang AGENTS.md (Claude Code tự đọc file tên này)
├── claude-settings.example.json ← Mẫu quyền cho Claude Code; chép vào .claude\settings.json
├── .env.example               ← Mẫu biến môi trường (mật khẩu DB, tài khoản…). Chép thành .env, KHÔNG commit .env
├── .gitignore                 ← Danh sách file Git bỏ qua (target/, .env, file IDE, backup…)
├── .gitattributes             ← Chuẩn hoá xuống dòng (mvnw luôn LF, *.cmd luôn CRLF)
│
├── docs\                      ← TÀI LIỆU (phục vụ báo cáo đồ án)
│   ├── requirements.md        ← Yêu cầu chức năng F01–F19, phi chức năng N01–N06, ghi rõ nguồn (khách / phiếu / SV đề xuất)
│   ├── decisions.md           ← Các quyết định thiết kế D01–D21 + lý do (dùng để trả lời phản biện)
│   ├── frontendInstruction.md ← DÀNH CHO NGƯỜI LÀM FRONTEND: mô tả mọi API, luồng màn hình, quy ước giao diện
│   ├── diagram\               ← BIỂU ĐỒ MỚI NHẤT dạng Mermaid (ERD, 6 Use Case, 8 Sequence) – copy dán vào draw.io, xem README trong đó
│   ├── design\                ← Biểu đồ cũ + đặc tả thiết kế
│   │   ├── usecase.drawio     ← Use Case do SV vẽ (draw.io, 5 trang) – BẢN CHÍNH
│   │   ├── FixUseCase.md      ← Hướng dẫn sửa usecase.drawio theo các quyết định D15–D18
│   │   ├── usecase.puml/.png  ← Use Case tổng quát bản nháp của AI (PlantUML) – chỉ để tham khảo
│   │   ├── erd.puml/.png      ← ERD bản cũ (trước D15) – dùng docs\diagram\erd.mmd
│   │   └── database.md        ← Đặc tả từng bảng, ràng buộc, cách bảo đảm nhất quán khi bán hàng
│   └── survey\                ← Tài liệu gốc: bản tổng hợp phỏng vấn khách hàng, phiếu giao nhiệm vụ
│
├── scripts\
│   ├── gen_demo_data.py       ← Sinh V900: dữ liệu giả lập (47 sản phẩm / 7 nhóm hàng / 3 người bán)
│   ├── gen_demo_orders.py     ← Sinh V901: ~145 đơn bán mẫu 60 ngày gần nhất (doanh thu, nợ, huỷ, sổ kho khớp tồn)
│   └── gen_demo_users.py      ← Sinh V902: 5 tài khoản demo theo vai trò (mật khẩu / PIN băm bcrypt)
│
└── app\                       ← TOÀN BỘ CODE (một ứng dụng Spring Boot gồm cả backend và frontend)
    ├── pom.xml                ← Khai báo thư viện (Spring Boot, MySQL, Flyway, Apache POI, Lombok) cho Maven
    ├── mvnw, mvnw.cmd         ← Maven Wrapper: chạy Maven mà KHÔNG cần cài (mvnw cho Linux/macOS, mvnw.cmd cho Windows)
    ├── .mvn\wrapper\          ← Cấu hình Maven Wrapper (phiên bản Maven sẽ tự tải)
    └── src\
        ├── main\java\…        ← BACKEND – xem mục 4
        ├── main\resources\…   ← FRONTEND + cấu hình + CSDL – xem mục 5
        └── test\java\…        ← Unit test
```

Sau này sẽ thêm: `deploy\` (Docker Compose, HTTPS, backup lên cloud) và `report\` (báo cáo, slide).

---

## 4. Backend – `app\src\main\java\vn\edu\hust\qlbh\`

### 4.1. Code được chia thế nào?

Kiến trúc: **Modular Monolith** – một ứng dụng duy nhất nhưng chia module theo nghiệp vụ (lý do: `docs/decisions.md` mục D13).
Mỗi **thư mục = một nhóm chức năng (module)**. Module chỉ gọi nhau qua **Service công khai** (ví dụ bán hàng gọi `CatalogService.lockProductsForUpdate`), không gọi Repository của module khác. Trong mỗi thư mục, file được chia theo **4 lớp**, yêu cầu đi từ trên xuống:

```
Trình duyệt (frontend)
      │  gọi HTTP, ví dụ POST /api/orders
      ▼
Controller   ← nhận yêu cầu, kiểm tra dữ liệu vào, gọi Service. KHÔNG chứa nghiệp vụ.
      ▼
Service      ← NGHIỆP VỤ: tính tiền, trừ kho, kiểm tra tồn… Chạy trong transaction.
      ▼
Repository   ← đọc / ghi CSDL (Spring Data JPA tự sinh câu SQL từ tên hàm hoặc @Query)
      ▼
Entity       ← class Java ánh xạ 1-1 với một bảng MySQL
```

Ngoài ra có **DTO** (`...Dtos.java`, viết bằng `record`): định nghĩa dữ liệu gửi lên / trả về cho frontend, để không lộ Entity ra ngoài.

### 4.2. Từng thư mục

| Thư mục | Chức năng | File chính |
|---|---|---|
| `QlbhApplication.java` | Điểm khởi động ứng dụng (hàm `main`) | – |
| `auth\` | **Đăng nhập, vai trò, đổi người bằng PIN, quản lý tài khoản** (D15) | `Role` (ADMIN / OWNER / STAFF), `AppUser` (tài khoản), `AppUserPrincipal` ("người đang đăng nhập" trong phiên), `DbUserDetailsService` (Spring Security lấy tài khoản từ CSDL), `UserSwitchService` (kiểm PIN khi đổi người, khoá khi sai nhiều lần), `AccountService` (ADMIN tạo / sửa / khoá tài khoản; tự đổi mật khẩu / PIN), `InitialDataRunner` (tạo ADMIN đầu tiên khi CSDL trống), `AuthController` (`/api/csrf`, `/api/me`, `/api/session/...`), `AdminUserController` (`/api/admin/users`) |
| `catalog\` | **Danh mục**: nhóm hàng, nhà phân phối, sản phẩm | `Category`, `Supplier`, `Product` (entity), `ProductRepository` (tìm kiếm, khoá dòng khi bán), `CatalogService`, `CatalogController` (`/api/categories`, `/api/suppliers`, `/api/products`) |
| `seller\` | **Người bán** – tên ghi trên đơn; mỗi tài khoản CHỦ / NHÂN VIÊN nối với 1 người bán (`app_user.seller_id`) | `Seller`, `SellerService` (tạo / đổi tên khi ADMIN quản lý tài khoản), `SellerController` (`/api/sellers`) |
| `sales\` | **Bán hàng** – phần quan trọng nhất | `SalesOrder` (đơn), `SalesOrderItem` (dòng hàng), `PaymentMethod` / `PaymentStatus` (tiền mặt–chuyển khoản / trả đủ–đặt cọc–nợ), `OrderService` (**lưu đơn + trừ kho trong 1 transaction**), `OrderController` (`/api/orders`) |
| `inventory\` | **Kho**: nhập hàng, kiểm kê, hàng sắp hết, sổ kho | `StockLedger` (**nơi duy nhất được đổi tồn kho**), `StockMovement` (sổ kho), `StockReceipt` (phiếu nhập), `InventoryService`, `InventoryController` (`/api/inventory/...`) |
| `report\` | **Báo cáo** (chỉ CHỦ) | `ReportService` (doanh thu ngày/tuần/tháng, bán chạy, bán chậm, lợi nhuận gộp), `ExcelExportService` (xuất sổ doanh thu Excel mẫu S1a-HKD – D20), `ReportController` (`/api/reports/...`) |
| `config\` | Cấu hình | `SecurityConfig` (đăng nhập, ghi nhớ 30 ngày, CSRF, **bảng phân quyền theo vai trò**), `AppProperties` (đọc khối `app:` trong application.yml) |
| `common\` | Dùng chung | `ApiException` (lỗi nghiệp vụ có mã), `GlobalExceptionHandler` (đổi lỗi thành JSON cho frontend), `Money` (làm tròn tiền VND) |

### 4.3. Ví dụ: chuyện gì xảy ra khi bấm "Lưu đơn"?

1. `index.html` gửi `POST /api/orders` (danh sách món, người bán, giảm giá, tiền khách trả).
2. `OrderController.create` kiểm tra dữ liệu (`@Valid`) rồi gọi `OrderService.create`.
3. `OrderService.create` (một transaction):
   khoá các sản phẩm (`SELECT … FOR UPDATE`) → kiểm tra đủ tồn (thiếu thì báo lỗi `INSUFFICIENT_STOCK`) → tính tiền → lưu đơn → gọi `StockLedger` trừ kho và ghi sổ kho.
4. Lỗi ở bất kỳ bước nào → **rollback toàn bộ**, không có chuyện đơn đã lưu mà kho chưa trừ.

---

## 5. Frontend, cấu hình, CSDL – `app\src\main\resources\`

| Đường dẫn | Dùng để làm gì |
|---|---|
| `application.yml` | Cấu hình chính: kết nối MySQL, thời gian giữ phiên, tài khoản ADMIN lần đầu (lấy từ biến môi trường), số lần sai PIN, số ngày "bán chậm", thông tin hộ kinh doanh in trên sổ Excel (`app.shop.*` – biến `APP_SHOP_*`) |
| `application-demo.yml` | Cấu hình chế độ **demo**: dùng CSDL riêng `qlbh_demo` + nạp dữ liệu giả lập |
| `db\migration\V1__init_schema.sql` | Tạo toàn bộ bảng CSDL. **Flyway** tự chạy khi khởi động. Muốn đổi bảng → thêm file `V2__...sql`, không sửa V1 |
| `db\migration\V2__roles_and_pin.sql` | Thêm vai trò, PIN, tên hiển thị, khoá tài khoản, nối người bán vào bảng `app_user` (D15) |
| `db\demo\V900__demo_data.sql`, `V901__demo_orders.sql`, `V902__demo_users.sql` | Dữ liệu giả lập (sản phẩm; đơn bán 60 ngày; 5 tài khoản demo), **chỉ nạp ở chế độ demo**, không bao giờ vào CSDL thật của cửa hàng |
| `static\` | **FRONTEND** – bản khởi đầu HTML + Bootstrap + JS thuần; người làm frontend được thay bằng framework tuỳ chọn, build ra file tĩnh đặt vào đây (D19). Bắt buộc responsive |
| `static\login.html` | Trang đăng nhập ✅ |
| `static\products.html` + `js\products.js` | Sản phẩm, nhóm hàng, nhà phân phối (thêm / sửa / ẩn), tìm kiếm, còn / sắp hết / hết ✅ |
| `static\index.html` + `js\sale.js` | Màn hình **bán hàng** (trang chủ): giỏ hàng nháp → xác nhận + thanh toán / huỷ, xử lý thiếu hàng ✅ |
| `static\inventory.html` + `js\inventory.js` | Kho: hàng sắp hết, nhập hàng, kiểm kê, sổ kho ✅ |
| `static\orders.html` + `js\orders.js` | Lịch sử đơn, lọc đơn còn nợ, **lọc theo sản phẩm (F18)**, thu nợ, huỷ đơn ✅ |
| `static\reports.html` + `js\reports.js` | Báo cáo (chỉ CHỦ): doanh thu (biểu đồ Chart.js) + **tải sổ doanh thu Excel S1a-HKD (F16)**, bán chạy, bán chậm, lợi nhuận gộp ✅ |
| `static\js\ui.js` | Tiện ích giao diện dùng chung: thông báo, hộp xác nhận, định dạng tiền / ngày, chống XSS (`esc`) |
| `static\js\api.js` | Hàm gọi backend dùng chung: tự gửi CSRF token, tự chuyển về đăng nhập, `Api.download` để tải file (sổ doanh thu Excel) |
| `static\js\layout.js` | Thanh menu dùng chung cho mọi trang |
| `static\css\app.css` | Giao diện chữ to, nút lớn cho người lớn tuổi |

Unit test (`app\src\test\java\…`): `SalesOrderPaymentTest` (trả đủ / đặt cọc / nợ), `ReportServiceTest` (gộp doanh thu ngày / tuần / tháng, chặn khoảng ngày ngược).

Ký hiệu ✅ / ⬜ ở trên chỉ là ảnh chụp tại thời điểm viết; danh sách việc chính xác luôn ở `PLAN.md`.

---

## 6. Cách chạy (Windows)

**Cần có:** JDK 17 trở lên, MySQL 8 đang chạy. **Không cần cài Maven**: dùng `.\mvnw.cmd` (Maven Wrapper) – lần đầu nó tự tải Maven về, hơi lâu một chút.

**Chạy với dữ liệu giả lập** (an toàn, dùng CSDL riêng `qlbh_demo`):
```powershell
cd E:\DoAnTotNghiepWeb\app
$env:DB_PASSWORD="mat-khau-root-mysql"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```
Mở http://localhost:8080 → đăng nhập bằng tài khoản demo (D15):

| Tên đăng nhập / mật khẩu | PIN đổi người | Vai trò |
|---|---|---|
| `me` / `me123` | `2222` | CHỦ (Mẹ) – thử mọi chức năng + báo cáo |
| `bo` / `bo123` | `1111` | CHỦ (Bố) |
| `con` / `con123` | `3333` | CHỦ (Con gái) |
| `nhanvien` / `nhanvien123` | `4444` | NHÂN VIÊN – bị chặn báo cáo, huỷ đơn, kiểm kê, sửa danh mục |
| `admin` / `admin123` | – | ADMIN – chỉ quản lý tài khoản |

> Đã chạy bản demo cũ (tài khoản `demo`) → xoá CSDL demo **một lần** để nạp lại: `mysql -u root -p -e "DROP DATABASE IF EXISTS qlbh_demo;"`

**Chạy như thật** (CSDL trống `qlbh`): đặt thêm `APP_USERNAME`, `APP_PASSWORD` (xem `.env.example`) rồi `.\mvnw.cmd spring-boot:run`. Lần đầu chạy, ứng dụng tự tạo bảng và **một tài khoản ADMIN**; đăng nhập ADMIN rồi tạo tài khoản cho bố, mẹ, con gái (mỗi người một mật khẩu + PIN).

**Chạy unit test:** `.\mvnw.cmd test`

**Vẽ lại biểu đồ** sau khi sửa file `.puml`: dùng extension *PlantUML* trong VS Code, hoặc `java -jar plantuml.jar -tpng docs\design\*.puml`.

---

## 7. Danh sách API

| Nhóm | Endpoint | Ghi chú |
|---|---|---|
| Đăng nhập | `POST /login`, `POST /logout`, `GET /api/csrf`, `GET /api/me`, `POST /api/me/password`, `POST /api/me/pin` | Mọi vai trò |
| Đổi người | `GET /api/session/users`, `POST /api/session/switch` | Mọi vai trò |
| Quản lý tài khoản | `GET/POST /api/admin/users`, `PUT /api/admin/users/{id}`, `POST /api/admin/users/{id}/reset-password`, `.../reset-pin` | **Chỉ ADMIN** |
| Danh mục | `GET/POST/PUT/DELETE /api/categories`, `/api/suppliers`, `/api/products?q=&categoryId=` | DELETE = ẩn, không xoá thật. Thêm / sửa / ẩn: **chỉ CHỦ** |
| Người bán | `GET/POST/PUT /api/sellers` | Thêm / sửa: chỉ CHỦ. Thường tự sinh khi ADMIN tạo tài khoản |
| Bán hàng | `POST /api/orders`, `GET /api/orders?from=&to=&sellerId=&paymentStatus=&unpaidOnly=&productId=`, `GET /api/orders/{id}`, `PATCH /api/orders/{id}/payment`, `POST /api/orders/{id}/cancel` | Người bán = người đang dùng. Huỷ đơn: **chỉ CHỦ** |
| Kho | `POST /api/inventory/receipts`, `GET /api/inventory/receipts`, `POST /api/inventory/adjustments`, `GET /api/inventory/low-stock`, `GET /api/inventory/movements?productId=` | Kiểm kê: **chỉ CHỦ** |
| Báo cáo | `GET /api/reports/revenue`, `/best-sellers`, `/slow-moving`, `/gross-profit`, `/revenue/export` (file Excel sổ doanh thu S1a-HKD) | **Chỉ CHỦ** |

---

## 8. Quy ước quan trọng (tóm tắt – đầy đủ ở `AGENTS.md`)

- Tiền dùng `BigDecimal` / `DECIMAL(15,0)`, không dùng `double`.
- Mọi thay đổi tồn kho phải đi qua `inventory\StockLedger`.
- Đổi cấu trúc bảng = thêm file Flyway mới, không sửa file cũ.
- Không commit mật khẩu; dùng biến môi trường / `.env`.
- Comment chi tiết bằng tiếng Việt ở mọi file để người sau đọc đến đâu hiểu đến đó.
- Sau mỗi buổi làm việc: cập nhật `PLAN.md`.
