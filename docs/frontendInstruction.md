# Hướng dẫn làm Frontend (dành cho người làm giao diện)

> Tài liệu này mô tả **mọi thứ frontend cần biết** để gọi backend: cách đăng nhập, định dạng lỗi, từng API (gửi gì / nhận gì), luồng của từng màn hình.
> Backend do sinh viên + AI làm; frontend **chỉ cần gọi API**, không cần đọc code Java.
> Khi API thay đổi, file này được cập nhật trước. Ngày cập nhật: **03/12/2026** – **đã xoá các API tương thích cũ** (PIN chủ D01, `sellerId` khi tạo đơn, `ownerUnlocked`); thêm **xuất sổ doanh thu Excel mẫu S1a-HKD** (F16, mục 4.9) và **tra đơn theo sản phẩm** (F18, `productId` ở mục 4.7). Phân quyền D15 đã áp dụng từ 01/12 (mục 7).

---

## 0. Đọc nhanh (TL;DR)

1. **Công nghệ frontend: tự chọn** (HTML/JS thuần, React, Vue, Svelte… + Bootstrap, Tailwind, MUI… đều được – quyết định D19). Chỉ cần tuân thủ **3 ràng buộc ở mục 1A**: chạy chung địa chỉ với backend, gửi CSRF token, build ra file tĩnh để đóng gói chung.
2. Bản khởi đầu có sẵn (HTML + Bootstrap 5 + JS thuần) trong `app/src/main/resources/static/` – có thể dùng tiếp hoặc thay hẳn.
3. Lỗi luôn trả về JSON dạng `{ "code": "...", "message": "...", "details": ... }` → hiển thị `message` cho người dùng, xử lý riêng theo `code` khi cần.
4. **Responsive là BẮT BUỘC** (mục 6A): cả nhà đều bán hàng trên **điện thoại** khi đi giao hàng.
5. Người dùng là **người lớn tuổi**: chữ to, nút to, ít bước, tiếng Việt.
6. **Phân quyền D15 đã chạy ở backend** (3 vai trò ADMIN / CHỦ / NHÂN VIÊN, đổi người bằng PIN). Giao diện hiện tại vẫn chạy được nhờ lớp tương thích, nhưng cần cập nhật theo **mục 7**.

---

## 1. Chạy thử để làm giao diện

```powershell
cd E:\DoAnTotNghiepWeb\app
$env:DB_PASSWORD="mat-khau-root-mysql"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```
- Nếu trước đây đã chạy bản cũ: **xoá CSDL demo một lần** để nạp tài khoản mới: `mysql -u root -p -e "DROP DATABASE IF EXISTS qlbh_demo;"`.
- Mở http://localhost:8080 → đăng nhập bằng một trong các **tài khoản demo** (D15):

  | Tên đăng nhập | Mật khẩu | PIN | Vai trò | Dùng để thử |
  |---|---|---|---|---|
  | `me` | `me123` | `2222` | OWNER (Mẹ) | Toàn bộ nghiệp vụ + báo cáo |
  | `bo` | `bo123` | `1111` | OWNER (Bố) | Đổi người bằng PIN |
  | `con` | `con123` | `3333` | OWNER (Con gái) | |
  | `nhanvien` | `nhanvien123` | `4444` | STAFF (Nhân viên A) | Bị chặn báo cáo / huỷ đơn / kiểm kê / sửa danh mục |
  | `admin` | `admin123` | – | ADMIN | Chỉ quản lý tài khoản (mọi API nghiệp vụ trả 403) |
- Có sẵn **47 sản phẩm giả lập / 7 nhóm hàng / 4 người bán** (Bố, Mẹ, Con gái, Nhân viên A) và **~145 đơn bán mẫu trong 60 ngày gần nhất** (có đơn đặt cọc / nợ, 2 đơn đã huỷ, ~9 sản phẩm sắp hết / hết, ~9 sản phẩm chưa bán lần nào) → báo cáo doanh thu và lịch sử đơn có số liệu ngay.
- Sửa file HTML/JS/CSS trong `src/main/resources/static/` → **khởi động lại** ứng dụng (Ctrl+C rồi chạy lại) để thấy thay đổi.
- Xem nhanh API bằng trình duyệt (sau khi đăng nhập): mở thẳng http://localhost:8080/api/products

---

## 1A. Chọn công nghệ frontend – 3 ràng buộc bắt buộc (D19)

Được tự chọn framework / thư viện. Dù chọn gì, phải giữ 3 điều sau (backend đang thiết kế theo chúng):

**(1) Chạy CÙNG ĐỊA CHỈ (same-origin) với backend.**
Đăng nhập dùng **cookie phiên** (`JSESSIONID`, `remember-me`) – trình duyệt chỉ tự gửi cookie khi frontend và API cùng địa chỉ.
- **Khi phát triển** (dev server của Vite / Vue CLI / Next… chạy cổng khác, ví dụ 5173): cấu hình **proxy** chuyển `/api`, `/login`, `/logout` sang `http://localhost:8080`. Ví dụ Vite:
  ```js
  // vite.config.js
  export default {
    server: {
      proxy: {
        '/api':    'http://localhost:8080',
        '/login':  'http://localhost:8080',
        '/logout': 'http://localhost:8080',
      },
    },
  };
  ```
- **Khi bàn giao / triển khai:** `npm run build` → chép thư mục kết quả (`dist/`) vào `app/src/main/resources/static/` (hoặc cấu hình `build.outDir` trỏ thẳng vào đó). Spring Boot phục vụ luôn → **1 ứng dụng, 1 lần deploy** (D02, D04).
- **Không** deploy frontend ở domain riêng: khi đó cần mở CORS + đổi cookie sang `SameSite=None; Secure` ở backend. Nếu thật sự cần → báo backend trước.
- Trước khi đăng nhập, backend chỉ cho tải: `/login.html`, `/css/**`, `/js/**`, `/assets/**`, `/img/**`, `/favicon.ico`, `/api/csrf`. Để file build (CSS/JS/ảnh) trong các thư mục này. Nếu SPA có màn hình đăng nhập **nằm trong `index.html`** → báo backend mở thêm `/` và `/index.html`.
- Ứng dụng 1 trang (SPA) có router phía client (`/ban-hang`, `/kho`…): báo backend để thêm cấu hình trả `index.html` cho các đường dẫn đó (hiện backend chỉ phục vụ file tĩnh có thật). Dùng hash router (`/#/kho`) thì không cần.

**(2) Gửi CSRF token** với mọi yêu cầu `POST / PUT / PATCH / DELETE`:
- Gọi `GET /api/csrf` → `{ "headerName": "X-CSRF-TOKEN", "parameterName": "_csrf", "token": "..." }`.
- Gửi kèm header `X-CSRF-TOKEN: <token>` (JSON API) hoặc trường `_csrf` (form đăng nhập). Gặp 403 không có `code` → lấy lại token rồi thử lại 1 lần.
- Logic mẫu đầy đủ (CSRF, 401 → về trang đăng nhập, hỏi PIN) có trong `static/js/api.js` – có thể chép sang framework.

**(3) Đăng nhập là FORM, không phải JSON:**
```js
// Ví dụ đăng nhập từ SPA bằng fetch
const t = await (await fetch('/api/csrf')).json();
const body = new URLSearchParams({ username, password, 'remember-me': 'on', [t.parameterName]: t.token });
const res = await fetch('/login', { method: 'POST', body });   // Spring trả redirect, fetch tự đi theo
const ok = !res.url.includes('error');                          // sai mật khẩu -> URL kết thúc bằng ?error
```
Sau khi đăng nhập, mọi API khác dùng JSON bình thường; kiểm tra người đang đăng nhập bằng `GET /api/me`. Gặp **401** → chuyển về màn hình đăng nhập.

> Gợi ý khi bảo vệ: “Em dùng <framework> để phát triển thêm giao diện; backend giữ REST API độc lập nên giao diện thay được mà không sửa nghiệp vụ.”

---

## 2. Cấu trúc file frontend (bản khởi đầu HTML/JS – dùng tiếp hoặc thay hẳn)

| File | Trạng thái | Ghi chú |
|---|---|---|
| `static/login.html` | ✅ Xong | Form đăng nhập |
| `static/products.html` | ✅ Mẫu | Danh sách + tìm kiếm sản phẩm. **Dùng làm mẫu** cho các trang khác (cách gọi `Api.get`, hiển thị bảng, badge tồn kho) |
| `static/index.html` | ⬜ Cần làm | **Bán hàng** (trang chủ) – ưu tiên số 1 cho demo |
| `static/inventory.html` | ⬜ Cần làm | Nhập hàng, hàng sắp hết, kiểm kê |
| `static/orders.html` | ⬜ Cần làm | Lịch sử đơn, chi tiết đơn, thu nợ, huỷ đơn |
| `static/reports.html` | ⬜ Cần làm | Báo cáo doanh thu (cần PIN) |
| `static/js/api.js` | ✅ Dùng chung | Hàm gọi API – **không cần sửa** |
| `static/js/layout.js` | ✅ Dùng chung | Thanh menu – mỗi trang thêm `<nav id="app-nav" data-active="..."></nav>` |
| `static/css/app.css` | ✅ Dùng chung | Chữ to (18px), nút cao ≥ 44px |

Khung một trang mới (chép từ `products.html`):
```html
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
<link href="/css/app.css" rel="stylesheet">
...
<nav id="app-nav" data-active="sale"></nav>   <!-- sale | products | inventory | orders | reports -->
...
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="/js/api.js"></script>
<script src="/js/layout.js"></script>
```

---

## 3. Quy ước chung

### 3.1. Dữ liệu
| Loại | Định dạng JSON | Hiển thị |
|---|---|---|
| Tiền (VND) | số nguyên, ví dụ `45000` | `Api.money(45000)` → `45.000 đ` |
| Số lượng | số, có thể lẻ (gạch theo m²), ví dụ `45.5` | `Api.qty(45.5)` → `45,5` |
| Ngày gửi lên (tham số) | `YYYY-MM-DD`, ví dụ `2026-11-29` | – |
| Ngày giờ nhận về | `"2026-11-29T20:15:03"` (giờ Việt Nam, không có múi giờ) | `new Date(s).toLocaleString('vi-VN')` |
| Mã (enum) | chữ IN HOA tiếng Anh | Đổi sang tiếng Việt bằng bảng ở mục 3.3 |

### 3.2. Lỗi
Mọi lỗi nghiệp vụ trả về:
```json
{ "code": "INSUFFICIENT_STOCK", "message": "Không đủ hàng trong kho", "details": [ ... ] }
```
Với `Api.*`, lỗi được ném ra thành `Error` có `e.status`, `e.code`, `e.message`, `e.details`:
```js
try {
  await Api.post('/api/orders', body);
} catch (e) {
  if (e.code === 'INSUFFICIENT_STOCK') { /* hiện danh sách thiếu – xem mục 5.1 */ }
  else alert(e.message);            // TODO: thay alert bằng thông báo Bootstrap cho đẹp
}
```

| HTTP | `code` | Khi nào | Frontend nên làm |
|---|---|---|---|
| 400 | `VALIDATION_ERROR` | Thiếu / sai trường. `details` = `{ "tênTrường": "lý do" }`. Từ 05/12 `message` = "Tên trường tiếng Việt: lý do (và N lỗi khác)" | Tô đỏ ô tương ứng / hiện `message` |
| 400 | `INVALID_DISCOUNT` | Giảm giá > tổng tiền hàng | Báo lỗi ở ô giảm giá |
| 400 | `INVALID_PAYMENT` | Tiền khách trả > tổng đơn | Báo lỗi ở ô tiền trả |
| 400 | `ORDER_CANCELLED` | Thao tác trên đơn đã huỷ | Báo lỗi, tải lại đơn |
| 400 | `NO_CHANGE` | Kiểm kê nhưng số thực tế = số trên hệ thống | Thông báo nhẹ |
| 400 | `INVALID_RANGE` | Ngày kết thúc trước ngày bắt đầu | Báo lỗi ở ô ngày |
| 400 | `INVALID_LIMIT` / `INVALID_DAYS` | Tham số báo cáo ngoài giới hạn | Báo lỗi ở ô tương ứng |
| 400 | `USERNAME_TAKEN` / `SELLER_NAME_TAKEN` | ADMIN tạo tài khoản trùng tên đăng nhập / trùng tên hiển thị | Báo lỗi ở ô tương ứng |
| 400 | `PIN_REQUIRED` | ADMIN tạo tài khoản CHỦ / NHÂN VIÊN mà không nhập PIN | Báo lỗi ở ô PIN |
| 400 | `ROLE_CHANGE_NOT_ALLOWED` / `CANNOT_DEACTIVATE_SELF` / `LAST_ADMIN` | Vi phạm quy tắc quản lý tài khoản | Hiện `message` |
| 400 | `WRONG_PASSWORD` | Tự đổi mật khẩu / PIN mà nhập sai mật khẩu hiện tại | Báo lỗi ở ô mật khẩu |
| 401 | – | Hết phiên đăng nhập | `api.js` **tự chuyển** về `/login.html` |
| 403 | `FORBIDDEN` | **Không đủ quyền** (ví dụ nhân viên mở báo cáo, ADMIN gọi API bán hàng) | Hiện `message`; tốt nhất là **ẩn sẵn** chức năng theo `role` (mục 7) |
| 403 | `PIN_INVALID` | Đổi người: PIN sai | "PIN không đúng" |
| 403 | *(không có code)* | Thiếu / hết hạn CSRF token | `api.js` tự lấy token mới và thử lại 1 lần |
| 404 | `NOT_FOUND` | Không tìm thấy | Báo lỗi |
| 409 | `INSUFFICIENT_STOCK` | Không đủ tồn kho khi xác nhận đơn | Xem mục 5.1 |
| 409 | `DATA_CONFLICT` | Trùng dữ liệu (ví dụ tên nhóm hàng đã có, mã SP trùng) | Báo lỗi |
| 429 | `PIN_BLOCKED` | Đổi người: sai PIN 5 lần liên tiếp → khoá đổi người 5 phút trên trình duyệt đó | Báo "thử lại sau ít phút" |
| 400 | `INVALID_FORMAT` *(05/12)* | JSON sai kiểu (chữ vào ô số, giá trị enum lạ). `details` = `{ "items[0].quantity": "phải là số…" }` | Hiện `message` (đã có tên trường tiếng Việt) |
| 400 | `INVALID_PARAM` / `MISSING_PARAM` *(05/12)* | Tham số URL sai định dạng / thiếu | Hiện `message` |
| 400 | `VALUE_OUT_OF_RANGE` *(05/12)* | Giá trị vượt giới hạn cột CSDL (lọt qua kiểm tra) | Hiện `message` |
| 400 | `ORDER_TOO_LARGE` / `RECEIPT_TOO_LARGE` / `STOCK_OUT_OF_RANGE` *(05/12)* | Tổng đơn/phiếu > 1.000 tỷ, tồn > 1 tỷ (thường do gõ thừa số 0) | Hiện `message` |
| 400 | `RANGE_TOO_LARGE` *(05/12)* | Tra lịch sử đơn > 366 ngày | Báo ở ô ngày |
| 400 | `PRODUCT_INACTIVE` *(05/12)* | Bán / nhập sản phẩm đã ngừng kinh doanh (máy khác vừa ẩn) | Hiện `message`, tải lại danh sách hàng |
| 400 | `SUPPLIER_INACTIVE` / `CATEGORY_INACTIVE` *(05/12)* | Chọn NPP / nhóm đã ẩn (khác cái sản phẩm đang có), khôi phục SP khi nhóm đang ẩn | Hiện `message` |
| 401 | `ACCOUNT_DISABLED` *(05/12)* | Tài khoản vừa bị ADMIN khoá (phiên bị huỷ) | `api.js` tự chuyển `/login.html?disabled` |
| 403 | `PAYMENT_DECREASE_FORBIDDEN` *(05/12)* | NHÂN VIÊN thu nợ với số **nhỏ hơn** số đã trả | Hiện `message` |
| 405 / 415 | `METHOD_NOT_ALLOWED` / `UNSUPPORTED_MEDIA_TYPE` *(05/12)* | Gọi sai method / Content-Type (lỗi lập trình) | Hiện `message` |
| 409 | `CATEGORY_IN_USE` *(05/12)* | Ẩn nhóm còn sản phẩm đang kinh doanh. `details.productCount` | Hiện `message` |
| 409 | `CATEGORY_NAME_TAKEN` / `SUPPLIER_NAME_TAKEN` / `PRODUCT_CODE_TAKEN` *(05/12)* | Trùng tên nhóm (không phân biệt hoa thường) / tên NPP đang hợp tác / mã SP | Báo ở ô tên / mã |
| 409 | `DATA_IN_USE` *(05/12)* | Vướng khoá ngoại (dữ liệu đang được dùng) | Hiện `message` |
| 409 | `CONCURRENT_UPDATE` *(05/12)* | Hai người sửa cùng lúc, khoá chờ quá lâu | Hiện `message`, tải lại |
| 500 | `INTERNAL_ERROR` *(05/12)* | **Lỗi bất ngờ** – đã ghi nhật ký. `details.errorCode` = `E-XXXXXX`, `message` đã chứa mã | Hiện `message` (để người dùng báo mã cho quản trị viên) |
| 501 | `NOT_IMPLEMENTED` | API chưa làm (hiện không còn API nào trả mã này) | Ẩn chức năng / hiện "đang phát triển" |

### 3.3. Bảng đổi mã sang tiếng Việt
| Mã | Tiếng Việt |
|---|---|
| `stockStatus`: `IN_STOCK` / `LOW` / `OUT` | Còn hàng (xanh) / Sắp hết (vàng) / Hết hàng (đỏ) |
| `paymentMethod`: `CASH` / `TRANSFER` | Tiền mặt / Chuyển khoản |
| `paymentStatus`: `PAID` / `PARTIAL` / `UNPAID` | Đã trả đủ / Đặt cọc – còn nợ / Chưa trả (nợ) |
| `status` (đơn): `COMPLETED` / `CANCELLED` | Hoàn thành / Đã huỷ |
| `type` (sổ kho): `OPENING` / `SALE` / `CANCEL_SALE` / `RECEIPT` / `ADJUSTMENT` | Tồn đầu / Bán hàng / Huỷ đơn (hoàn kho) / Nhập hàng / Kiểm kê |
| `role`: `ADMIN` / `OWNER` / `STAFF` | Quản trị viên / Chủ cửa hàng / Nhân viên |
| `rankBy`: `QUANTITY` / `REVENUE` | Theo số lượng / Theo doanh thu |

---

## 4. Danh sách API chi tiết

> Tất cả API (trừ `/api/csrf`) đều **cần đăng nhập**. Các ví dụ JSON dưới đây là dữ liệu thật của chế độ demo.
>
> **Quyền theo vai trò (D15)** – ghi ở cột *Quyền* hoặc tiêu đề từng mục:
> - **Mọi vai trò:** 4.1, 4.2 (thông tin bản thân, đổi người).
> - **OWNER + STAFF:** mọi API nghiệp vụ (bán hàng, thu nợ, nhập hàng, xem sản phẩm / kho / đơn).
> - **Chỉ OWNER:** báo cáo (4.9), huỷ đơn, kiểm kê, **thêm / sửa / ẩn** nhóm hàng – nhà phân phối – sản phẩm.
> - **Chỉ ADMIN:** quản lý tài khoản (4.10). ADMIN **không** gọi được API nghiệp vụ nào.
> - Gọi khi không đủ quyền → `403 FORBIDDEN`.

### 4.1. Đăng nhập / phiên

| Method | URL | Mô tả |
|---|---|---|
| `GET` | `/api/csrf` | Lấy CSRF token. `api.js` tự gọi, frontend không cần quan tâm |
| `POST` | `/login` | **Form HTML** (không phải JSON): `username`, `password`, `remember-me` (checkbox), kèm trường CSRF. Đúng → chuyển tới `/`; sai → `/login.html?error`. Đã làm xong trong `login.html` |
| `POST` | `/logout` | Đăng xuất → `/login.html?logout`. Dùng `Api.logout()` |
| `GET` | `/api/me` | Người đang dùng (sau đăng nhập hoặc sau khi đổi người) |
| `POST` | `/api/me/password` | Tự đổi mật khẩu: `{ "currentPassword": "me123", "newPassword": "matkhaumoi" }` (≥ 6 ký tự) → `204` |
| `POST` | `/api/me/pin` | Tự đổi PIN: `{ "currentPassword": "me123", "newPin": "2468" }` (4–6 chữ số) → `204`. ADMIN không có PIN |

`GET /api/me` →
```json
{ "userId": 3, "username": "me", "displayName": "Mẹ", "role": "OWNER", "sellerId": 2 }
```
- `role` quyết định **hiện / ẩn** chức năng trên giao diện (mục 7).
- (Trường `ownerUnlocked` cũ đã xoá ngày 03/12/2026.)
- Sau khi đăng nhập, nếu `role == "ADMIN"` → chuyển sang màn hình quản lý tài khoản (ADMIN không dùng được các màn hình nghiệp vụ).

### 4.2. Đổi người bằng PIN trên máy dùng chung (D15) – mọi vai trò
Máy ở quán đăng nhập một lần; muốn đổi người thì **bấm tên mình + gõ PIN**, không phải đăng xuất.

| Method | URL | Body | Trả về |
|---|---|---|---|
| `GET` | `/api/session/users` | – | Danh sách người đổi sang được: `[{ "userId": 2, "displayName": "Bố", "role": "OWNER" }, { "userId": 3, "displayName": "Mẹ", "role": "OWNER" }, …]` (không có ADMIN, người bị khoá, người chưa có PIN) |
| `POST` | `/api/session/switch` | `{ "userId": 3, "pin": "2222" }` | Giống `GET /api/me` của người mới. Từ yêu cầu tiếp theo, mọi thao tác (và người bán trên đơn) là người này |

- PIN sai → `403 PIN_INVALID`; sai 5 lần liên tiếp → `429 PIN_BLOCKED` (khoá đổi người 5 phút trên trình duyệt đó).
- Sau khi đổi người thành công: **tải lại** thông tin hiển thị (tên ở góc màn hình, menu theo `role`).
- Cookie "ghi nhớ đăng nhập" vẫn thuộc người đăng nhập bằng mật khẩu ban đầu: khi phiên hết hạn (12 giờ) máy tự về người đó.

**API cũ của "PIN chủ" (D01)** – `POST /api/owner/unlock`, `POST /api/owner/lock` và hàm `Api.withOwnerPin` – **đã xoá ngày 03/12/2026**.

### 4.3. Nhóm hàng
| Method | URL | Body | Trả về |
|---|---|---|---|
| `GET` | `/api/categories` | – | `[{ "id": 1, "name": "Điện nước" }, ...]` (sắp theo tên) |
| `POST` | `/api/categories` | `{ "name": "Sơn" }` | `201` + `{ "id": 8, "name": "Sơn" }` |
| `PUT` | `/api/categories/{id}` | `{ "name": "Sơn nước" }` | nhóm hàng sau khi sửa |
| `DELETE` | `/api/categories/{id}` | – | `204`. **Ẩn** chứ không xoá thật |

### 4.4. Nhà phân phối
| Method | URL | Body | Trả về |
|---|---|---|---|
| `GET` | `/api/suppliers` | – | danh sách |
| `POST` | `/api/suppliers` | `{ "name": "NPP A", "phone": "0901...", "address": "Hà Nội", "note": "" }` (chỉ `name` bắt buộc) | `201` + nhà phân phối |
| `PUT` | `/api/suppliers/{id}` | như trên | nhà phân phối sau khi sửa |
| `DELETE` | `/api/suppliers/{id}` | – | `204` (ẩn) |

Mỗi phần tử: `{ "id", "name", "phone", "address", "note" }`.

### 4.5. Sản phẩm
| Method | URL | Mô tả |
|---|---|---|
| `GET` | `/api/products?q=ống&categoryId=1` | Tìm theo tên **hoặc** mã (không phân biệt hoa thường), lọc nhóm. Cả 2 tham số đều không bắt buộc |
| `GET` | `/api/products/{id}` | Chi tiết |
| `POST` | `/api/products` | Thêm mới → `201` |
| `PUT` | `/api/products/{id}` | Sửa thông tin (**không** sửa được tồn kho ở đây) |
| `DELETE` | `/api/products/{id}` | `204` – ngừng kinh doanh (ẩn) |

Một sản phẩm (dùng chung cho mọi API trả về sản phẩm):
```json
{
  "id": 1, "code": "SP001", "name": "Ống nhựa PPR D20 (4m)",
  "categoryId": 1, "categoryName": "Điện nước",
  "supplierId": 1, "supplierName": "NPP Điện nước A (demo)",
  "unit": "cây", "salePrice": 45000, "costPrice": 33000,
  "stockQty": 120.00, "lowStockThreshold": 20.00,
  "stockStatus": "IN_STOCK"
}
```
Body thêm / sửa:
```json
{
  "code": "SP100",            // không bắt buộc, nếu có thì không được trùng
  "name": "Vòi sen tắm",      // bắt buộc
  "categoryId": 6,            // bắt buộc
  "supplierId": 2,            // không bắt buộc
  "unit": "bộ",               // bắt buộc: cái, bộ, viên, thùng, m², mét, cuộn…
  "salePrice": 950000,        // bắt buộc, ≥ 0
  "costPrice": 700000,        // bắt buộc, ≥ 0 (giá nhập)
  "lowStockThreshold": 3,     // ngưỡng "sắp hết", mặc định 0
  "initialStock": 10          // CHỈ dùng khi thêm mới: tồn đầu kỳ
}
```
> ⚠️ `costPrice` (giá nhập) là thông tin nhạy cảm – sau khi có phân quyền (mục 7) sẽ chỉ hiện cho CHỦ. Ngay từ bây giờ nên để cột giá nhập ở chỗ dễ ẩn.

### 4.6. Người bán (chỉ để xem – lọc lịch sử đơn)
| Method | URL | Trả về |
|---|---|---|
| `GET` | `/api/sellers` | `[{ "id": 1, "name": "Bố", "active": true }, …]` |

Từ D15: người bán **tự sinh** khi ADMIN tạo tài khoản chủ / nhân viên (tên người bán = tên hiển thị). Màn hình bán hàng **không còn ô chọn người bán**; API này chỉ dùng cho **bộ lọc** "theo người bán" ở trang Đơn hàng.

### 4.7. Đơn hàng
| Method | URL | Mô tả |
|---|---|---|
| `POST` | `/api/orders` | **Xác nhận đơn**: lưu đơn + trừ kho (một lần, không có bước lưu nháp – mục 5.1) |
| `GET` | `/api/orders?from=2026-11-01&to=2026-11-29&sellerId=1&paymentStatus=PARTIAL&unpaidOnly=true&productId=4` | Lịch sử đơn. `from`/`to` mặc định là hôm nay; các tham số khác không bắt buộc. `unpaidOnly=true` = chỉ **đơn còn nợ** (đặt cọc hoặc chưa trả, chưa huỷ). `productId` = chỉ **đơn có bán sản phẩm đó** (F18 – tra đơn theo sản phẩm, nên kèm khoảng ngày dài). Mới nhất ở trên |
| `GET` | `/api/orders/{id}` | Chi tiết đơn (kèm danh sách món) |
| `PATCH` | `/api/orders/{id}/payment` | Thu nợ / thu tiền còn lại |
| `POST` | `/api/orders/{id}/cancel` | Huỷ đơn đã hoàn thành → **hoàn lại kho**. **Chỉ OWNER** |

Body `POST /api/orders` (**người bán = người đang đăng nhập**, D15):
```json
{
  "customerName": "Anh Tuấn",    // không bắt buộc
  "customerPhone": "0912345678", // không bắt buộc
  "paymentMethod": "CASH",       // bắt buộc: CASH | TRANSFER
  "discountAmount": 20000,       // giảm giá trên TỔNG đơn, mặc định 0
  "paidAmount": 200000,          // tiền khách đã trả. BỎ TRỐNG (null) = trả đủ. Nhỏ hơn tổng = đặt cọc/nợ. 0 = nợ toàn bộ
  "note": "Giao chiều mai",      // không bắt buộc
  "allowNegativeStock": false,   // true = người bán xác nhận "vẫn bán" dù hệ thống báo thiếu hàng (mục 5.1)
  "items": [                     // ít nhất 1 món
    { "productId": 1, "quantity": 5 },                       // không có unitPrice = giá niêm yết
    { "productId": 41, "quantity": 2, "unitPrice": 300000 }  // có unitPrice = đã sửa giá cho khách
  ]
}
```
Trả về `201` + một **đơn hàng đầy đủ**:
```json
{
  "id": 15, "code": "HD261129-00015", "orderDate": "2026-11-29T20:15:03",
  "sellerId": 2, "sellerName": "Mẹ",
  "customerName": "Anh Tuấn", "customerPhone": "0912345678",
  "subtotal": 825000, "discountAmount": 20000, "totalAmount": 805000,
  "paymentMethod": "CASH", "paymentStatus": "PARTIAL",
  "paidAmount": 200000, "remainingAmount": 605000,
  "note": "Giao chiều mai", "status": "COMPLETED",
  "items": [
    { "productId": 1, "productName": "Ống nhựa PPR D20 (4m)", "unit": "cây", "quantity": 5,
      "listPrice": 45000, "unitPrice": 45000, "lineTotal": 225000 },
    { "productId": 41, "productName": "Gạch lát nền 60x60 bóng kính", "unit": "thùng", "quantity": 2,
      "listPrice": 320000, "unitPrice": 300000, "lineTotal": 600000 }
  ]
}
```
Mỗi dòng của `GET /api/orders` (danh sách, không kèm món):
```json
{ "id": 15, "code": "HD261129-00015", "orderDate": "2026-11-29T20:15:03", "sellerName": "Mẹ",
  "customerName": "Anh Tuấn", "totalAmount": 805000, "paidAmount": 200000,
  "paymentMethod": "CASH", "paymentStatus": "PARTIAL", "status": "COMPLETED" }
```
Body `PATCH /api/orders/{id}/payment`:
```json
{ "paidAmount": 805000, "note": "Đã trả hết ngày 30/11" }
```
> ⚠️ `paidAmount` ở đây là **TỔNG số tiền khách đã trả từ đầu đến giờ**, KHÔNG phải số tiền trả thêm lần này.
> Ví dụ: đã cọc 200.000, hôm nay trả thêm 300.000 → gửi `paidAmount: 500000`. Frontend nên cho người dùng nhập "số tiền trả thêm" rồi tự cộng với `paidAmount` hiện tại.

### 4.8. Kho
| Method | URL | Mô tả |
|---|---|---|
| `POST` | `/api/inventory/receipts` | **Nhập hàng** (tạo phiếu nhập) → cộng tồn, cập nhật giá nhập |
| `GET` | `/api/inventory/receipts` | 50 phiếu nhập gần nhất |
| `GET` | `/api/inventory/low-stock` | Hàng **sắp hết + hết hàng** (danh sách sản phẩm, mục 4.5), ít nhất ở trên |
| `POST` | `/api/inventory/adjustments` | **Kiểm kê**: nhập số đếm thực tế. **Chỉ OWNER** |
| `GET` | `/api/inventory/movements?productId=1` | Sổ kho (100 biến động gần nhất) của một sản phẩm |

Body nhập hàng:
```json
{
  "supplierId": 1,              // không bắt buộc
  "note": "Nhập đợt đầu tháng", // không bắt buộc
  "updateCostPrice": true,      // mặc định true: giá nhập của sản phẩm = giá nhập mới
  "items": [ { "productId": 1, "quantity": 50, "costPrice": 32000 } ]
}
```
Trả về: `{ "id": 3, "code": "PN261129-00003", "receiptDate": "...", "supplierName": "...", "totalAmount": 1600000, "itemCount": 1 }`

Body kiểm kê: `{ "productId": 1, "actualQty": 118, "note": "Kiểm kê cuối tháng" }`
Trả về một dòng sổ kho: `{ "id", "type": "ADJUSTMENT", "quantityChange": -2, "stockAfter": 118, "refType", "refId", "note", "createdAt" }`

### 4.9. Báo cáo – **chỉ OWNER** (người khác nhận `403 FORBIDDEN`)
| Method | URL | Trạng thái |
|---|---|---|
| `GET` | `/api/reports/revenue?from=2026-11-01&to=2026-11-30&groupBy=DAY` | ✅ `groupBy`: `DAY` / `WEEK` (tuần bắt đầu thứ Hai) / `MONTH` |
| `GET` | `/api/reports/best-sellers?from=&to=&limit=10&rankBy=QUANTITY` | ✅ Hàng bán chạy. `limit` 1–100 (mặc định 10); `rankBy` `QUANTITY` (mặc định) / `REVENUE` |
| `GET` | `/api/reports/slow-moving?days=30` | ✅ Hàng bán chậm. `days` không bắt buộc (mặc định 30) |
| `GET` | `/api/reports/gross-profit?from=&to=&groupBy=MONTH` | ✅ Lợi nhuận gộp (SV đề xuất – D06). `groupBy` như doanh thu |
| `GET` | `/api/reports/revenue/export?from=2026-11-01&to=2026-11-30` | ✅ Tải **sổ doanh thu Excel mẫu S1a-HKD** (F16). Dùng `Api.download(url, tenFile)` – không dùng `Api.get` (vì kết quả là file), cũng không dùng `location.href` (lỗi sẽ hiện thành trang JSON) |

`revenue` trả về (chỉ tính đơn hoàn thành, ngày nào không bán thì **không có dòng**):
```json
{
  "from": "2026-11-01", "to": "2026-11-30", "groupBy": "WEEK",
  "rows": [ { "periodStart": "2026-11-16", "label": "Tuần 16/11 – 22/11", "orderCount": 3, "revenue": 1500000 } ],
  "totalOrders": 3, "totalRevenue": 1500000
}
```

`best-sellers` trả về (chỉ đơn hoàn thành; `revenue` là tổng thành tiền các dòng, **chưa trừ** giảm giá trên tổng đơn):
```json
{
  "from": "2026-11-01", "to": "2026-11-30", "rankBy": "QUANTITY",
  "rows": [
    { "rank": 1, "productId": 4, "productName": "Co PPR D20", "unit": "cái",
      "quantitySold": 45.00, "revenue": 135000, "orderCount": 7 }
  ]
}
```
Gợi ý: có nút chuyển **"Theo số lượng / Theo doanh thu"** – vì đơn vị khác nhau (cái, thùng, m²) nên chỉ xếp theo số lượng dễ gây hiểu nhầm.

`slow-moving` trả về – sản phẩm **còn tồn** nhưng không bán được trong `days` ngày (kể cả chưa bán lần nào); chưa bán lần nào xếp đầu, rồi lâu chưa bán nhất, rồi vốn đọng nhiều nhất:
```json
{
  "days": 30, "asOf": "2026-12-01",
  "rows": [
    { "productId": 14, "code": "SP014", "name": "Máy lọc nước RO 10 lõi tủ đứng", "categoryName": "Lọc nước", "unit": "bộ",
      "stockQty": 3.00, "costPrice": 6000000, "stockValue": 18000000,
      "lastSoldAt": null, "daysSinceLastSale": null }
  ],
  "totalStockValue": 52000000
}
```
`lastSoldAt` / `daysSinceLastSale` = `null` → hiển thị **"Chưa bán lần nào"**. `stockValue` = tồn × giá nhập ("vốn đang nằm trong kho").

`gross-profit` trả về (lợi nhuận **gộp** = doanh thu − giá vốn; giá vốn dùng giá nhập lúc bán; chưa trừ chi phí khác như điện, mặt bằng):
```json
{
  "from": "2026-11-01", "to": "2026-11-30", "groupBy": "MONTH",
  "rows": [ { "periodStart": "2026-11-01", "label": "Tháng 11/2026", "revenue": 72000000, "cost": 57600000,
              "grossProfit": 14400000, "marginPercent": 20.0 } ],
  "totalRevenue": 72000000, "totalCost": 57600000, "totalGrossProfit": 14400000, "marginPercent": 20.0
}
```
`marginPercent` = tỷ suất lợi nhuận gộp (%), 1 chữ số thập phân.

`revenue/export` trả về **file `.xlsx`** (header `Content-Disposition: attachment; filename="so-doanh-thu_2026-11-01_2026-11-30.xlsx"`), bố cục theo mẫu S1a-HKD (Thông tư 152/2025/TT-BTC): phần đầu (tên hộ kinh doanh, địa chỉ, mã số thuế – lấy từ cấu hình `app.shop.*`, trống thì in dòng chấm), "Kỳ kê khai" (ví dụ `Tháng 11/2026`), bảng **Ngày tháng / Diễn giải / Số tiền** – mỗi ngày có bán một dòng – dòng **Tổng cộng**, chỗ ký. Số liệu trùng với báo cáo doanh thu theo ngày. Lỗi trả JSON như các API khác (ví dụ `400 INVALID_RANGE`).

### 4.10. Quản lý tài khoản – **chỉ ADMIN** (D15)
| Method | URL | Body | Trả về |
|---|---|---|---|
| `GET` | `/api/admin/users` | – | Danh sách tài khoản |
| `POST` | `/api/admin/users` | `{ "username": "nhanvien2", "displayName": "Nhân viên B", "role": "STAFF", "password": "matkhau123", "pin": "5555" }` | `201` + tài khoản |
| `PUT` | `/api/admin/users/{id}` | `{ "displayName": "…", "role": "OWNER", "active": false }` – trường nào không gửi (null) thì giữ nguyên | tài khoản sau khi sửa |
| `POST` | `/api/admin/users/{id}/reset-password` | `{ "newPassword": "matkhaumoi" }` | `204` |
| `POST` | `/api/admin/users/{id}/reset-pin` | `{ "newPin": "1357" }` | `204` |

Một tài khoản (không bao giờ có mật khẩu / PIN):
```json
{ "id": 5, "username": "nhanvien", "displayName": "Nhân viên A", "role": "STAFF", "active": true, "hasPin": true, "sellerId": 4 }
```
Quy tắc (backend kiểm tra, frontend nên báo trước cho dễ hiểu):
- `username`: 3–50 ký tự, **chữ thường không dấu**, số, `.` `_`. `password` ≥ 6 ký tự. `pin` 4–6 chữ số, **bắt buộc** với OWNER / STAFF.
- Tạo OWNER / STAFF → tự tạo **người bán** cùng tên hiển thị (tên hiển thị không được trùng người bán đã có).
- Chỉ đổi vai trò giữa OWNER ↔ STAFF; không đổi từ / sang ADMIN.
- Khoá tài khoản (`active: false`) thay cho xoá (đơn cũ vẫn giữ tên người bán). Không tự khoá chính mình; không khoá ADMIN cuối cùng.

---

## 5. Luồng từng màn hình

### 5.1. Bán hàng – `index.html` ⭐ ưu tiên số 1 (quyết định D18)
```
[Ô tìm sản phẩm] → bấm sản phẩm → thêm vào GIỎ (đơn nháp, chỉ nằm trên màn hình)
   ↓ trong giỏ: sửa số lượng, sửa giá, xoá món, nhập giảm giá, tên/SĐT khách, ghi chú → tổng tiền tự tính lại
   ├─ [Huỷ đơn]     → xoá giỏ (hỏi "Bạn chắc chắn?"). KHÔNG gọi API.
   └─ [Xác nhận đơn] → mở hộp THANH TOÁN: chọn Tiền mặt / Chuyển khoản, nhập "Khách trả" (mặc định = tổng)
          → POST /api/orders
          ├─ 201: in "Đã lưu đơn HD...", hiện còn nợ nếu có, xoá giỏ, sẵn sàng đơn mới
          └─ 409 INSUFFICIENT_STOCK: hiện bảng "Sản phẩm – Cần – Còn" từ e.details
                 → [Quay lại sửa đơn]  hoặc  [Vẫn bán] → gửi lại y nguyên với allowNegativeStock: true
```
Chi tiết cần làm:
- **Tìm sản phẩm:** gõ đến đâu tìm đến đó (chờ ~250ms sau khi ngừng gõ, như `products.html`). Mỗi kết quả hiện **tên, giá, tồn kho + badge Còn / Sắp hết / Hết** → đây chính là chức năng giải quyết tình huống "khách chờ rồi mới biết hết hàng". Sản phẩm hết hàng vẫn cho thêm nhưng hiện màu đỏ.
- **Giỏ hàng:** lưu trong biến JavaScript (mảng). Có thể lưu tạm vào `localStorage` để lỡ tải lại trang không mất giỏ (không bắt buộc). Cùng một sản phẩm bấm 2 lần → tăng số lượng.
- **Tính tiền phía giao diện** (chỉ để hiển thị; backend tự tính lại và kết quả backend là chuẩn): thành tiền = giá × số lượng (làm tròn đồng); tổng = Σ thành tiền − giảm giá.
- **Trạng thái thanh toán hiển thị trước khi gửi:** khách trả = tổng → "Trả đủ"; 0 < trả < tổng → "Đặt cọc, còn nợ X"; trả = 0 → "Nợ toàn bộ". Có nút nhanh "Trả đủ".
- **Người bán:** tạm thời có ô chọn (Bố / Mẹ / Con gái) lấy từ `GET /api/sellers`, **nhớ lựa chọn gần nhất** trong `localStorage`. Sau D15 ô này bỏ (mục 7).
- Điện thoại: giỏ hàng xếp dưới ô tìm kiếm; nút Xác nhận to, cố định ở cuối màn hình.

### 5.2. Kho – `inventory.html`
- **Tab Hàng sắp hết / hết:** `GET /api/inventory/low-stock`, bảng đỏ/vàng, có nút "Nhập hàng" cạnh mỗi dòng.
- **Tab Nhập hàng:** chọn nhà phân phối (không bắt buộc) → tìm & thêm sản phẩm (như giỏ hàng) → nhập số lượng + giá nhập (gợi ý sẵn `costPrice` hiện tại) → `POST /api/inventory/receipts`. Bên dưới: danh sách phiếu nhập gần đây.
- **Tab Kiểm kê:** chọn sản phẩm → hiện tồn hệ thống → nhập số đếm thực tế → `POST /api/inventory/adjustments`. Nút "Xem sổ kho" → `GET /api/inventory/movements`.

### 5.3. Đơn hàng – `orders.html`
- Bộ lọc: từ ngày – đến ngày (mặc định hôm nay), người bán, trạng thái thanh toán, **sản phẩm** (F18 – ô gợi ý từ `GET /api/products`, gửi `productId`; chọn sản phẩm khi đang xem 1 ngày thì tự mở rộng về 3 tháng). Nút nhanh **"Đơn còn nợ"** → `unpaidOnly=true` (nên kèm khoảng ngày rộng, ví dụ 3 tháng gần nhất).
- Bấm một đơn → hộp chi tiết (`GET /api/orders/{id}`):
  - Nếu còn nợ: nút **"Thu tiền"** → nhập số tiền trả thêm → `PATCH .../payment` với **tổng** đã trả (mục 4.7).
  - Nút **"Huỷ đơn"** (hỏi xác nhận 2 lần, ghi rõ "hàng sẽ được trả lại kho") → `POST .../cancel`. Sau D15 chỉ CHỦ thấy nút này.
- Đơn `CANCELLED`: hiện mờ, gạch ngang, không có nút.

### 5.4. Báo cáo – `reports.html`
- Chọn kỳ (nút nhanh: Hôm nay / Tuần này / Tháng này / tuỳ chọn) + chọn gộp theo Ngày / Tuần / Tháng.
- `Api.get('/api/reports/revenue?...')` (không cần PIN nữa – chỉ CHỦ vào được trang này) → bảng + biểu đồ cột (Chart.js) + dòng tổng.
- Tab **Bán chạy**: bảng hạng – tên – SL bán – doanh thu, nút chuyển *Theo số lượng / Theo doanh thu* (`rankBy`).
- Tab **Bán chậm**: chọn số ngày (mặc định 30) → bảng tên – tồn – vốn đọng – "đã bao lâu chưa bán" (`null` = "Chưa bán lần nào") + tổng vốn đọng.
- Tab **Lợi nhuận**: giống doanh thu, thêm cột giá vốn, lãi gộp, tỷ suất %. Ghi chú nhỏ "Lãi gộp = doanh thu − giá nhập, chưa trừ chi phí khác".
- Tab Doanh thu có nút **"Tải sổ doanh thu (Excel)"** (F16) – dùng đúng khoảng ngày đang chọn, gọi `Api.download`.

### 5.5. Sản phẩm – `products.html` (đã có danh sách)
- Còn thiếu: nút **+ Thêm** / bấm dòng để **Sửa** (modal Bootstrap, các trường ở mục 4.5), nút **Ngừng kinh doanh**; trang con / tab quản lý **Nhóm hàng** và **Nhà phân phối**.

---

## 6. Nguyên tắc giao diện (yêu cầu N01)
- Người dùng chính là **bố mẹ đã lớn tuổi**; quán từng bỏ phần mềm Sapo vì quá phức tạp → **càng ít bước càng tốt**.
- Chữ ≥ 18px, nút cao ≥ 44px, màu tương phản rõ; dùng chữ thay vì chỉ dùng biểu tượng.
- Tiếng Việt có dấu ở mọi chỗ; tiền luôn có dấu chấm nghìn và chữ "đ".
- Thao tác nguy hiểm (huỷ đơn, ngừng kinh doanh) luôn hỏi lại.
- Thư viện tự chọn, nhưng ưu tiên **nhẹ** (mạng 4G khi đi giao hàng); biểu đồ có thể dùng Chart.js, ECharts…
- Comment code chi tiết bằng tiếng Việt (quy ước của dự án – xem `AGENTS.md`).

## 6A. Responsive – BẮT BUỘC (yêu cầu N03)
Cả 3 người đều đi giao hàng và dùng **điện thoại** để xem tồn kho, lập đơn, thu nợ. Mọi màn hình phải dùng được trên điện thoại **không cần phóng to / kéo ngang**.

**Kích thước phải kiểm tra:**
| Thiết bị | Chiều rộng | Ghi chú |
|---|---|---|
| Điện thoại nhỏ | **360 px** | Mức tối thiểu phải đạt |
| Điện thoại lớn | 414 px | |
| Máy tính bảng | 768 px | |
| PC ở quán | ≥ 1280 px | Màn hình chính khi bán tại quầy |

**Quy tắc:**
- Có thẻ `<meta name="viewport" content="width=device-width, initial-scale=1">`.
- Thiết kế **mobile-first** (viết cho màn hình nhỏ trước, mở rộng bằng breakpoint). Dùng lưới / flex của framework CSS (Bootstrap `col-12 col-md-6`, Tailwind `md:` …).
- **Không có thanh cuộn ngang** ở 360 px. Bảng nhiều cột (sản phẩm, đơn hàng) → trên điện thoại chuyển thành **thẻ (card)** mỗi dòng một thẻ, hoặc ẩn cột phụ (mã SP, nhà phân phối, giá nhập).
- Nút bấm / ô nhập cao ≥ 44 px, cách nhau ≥ 8 px (ngón tay, không phải chuột). Không dựa vào hover.
- Menu: thanh ngang trên PC → nút ☰ thu gọn (hoặc thanh tab dưới đáy) trên điện thoại.
- **Màn hình bán hàng trên điện thoại:** ô tìm sản phẩm trên cùng → danh sách giỏ hàng → **thanh cố định ở đáy** hiện *Tổng tiền* + nút **Xác nhận** to; hộp thanh toán hiện toàn màn hình.
- Ô nhập số dùng `inputmode="numeric"` (bàn phím số), số tiền hiển thị có dấu chấm nghìn.
- Hộp thoại (modal) trên điện thoại hiện **toàn màn hình**.
- Biểu đồ báo cáo tự co theo chiều rộng; bảng số liệu bên dưới cuộn dọc.

**Cách kiểm tra:** Chrome → F12 → biểu tượng điện thoại (Toggle device toolbar) → chọn 360 px, 414 px, 768 px; và mở thử trên điện thoại thật qua Wi-Fi cùng mạng (`http://<IP máy tính>:8080`, xem IP bằng `ipconfig`).

**Tiêu chí nghiệm thu cho mỗi màn hình:** ở 360 px thực hiện trọn được luồng chính (ví dụ bán hàng: tìm → thêm 2 món → sửa số lượng → xác nhận → thanh toán) mà **không phóng to, không kéo ngang, không bấm nhầm nút**.

---

## 7. ✅ Đã áp dụng phân quyền D15 (01/12/2026) – việc frontend cần làm

Backend đã chạy theo 3 vai trò **ADMIN / CHỦ (OWNER) / NHÂN VIÊN (STAFF)** + **đổi người bằng PIN** (`docs/decisions.md` – D15). **Frontend đã làm xong cả 7 việc dưới đây (commit "Done Frontend", 01/12/2026)** – bảng giữ lại để tra cứu:

| # | Việc | Ghi chú |
|---|---|---|
| 1 | **Thanh "Đang bán: <tên>"** ở góc màn hình mọi trang (từ `GET /api/me`) + nút **Đổi người** → hộp chọn người (`GET /api/session/users`, hiện thành nút to) → gõ PIN (`inputmode="numeric"`) → `POST /api/session/switch` → tải lại trang | Quan trọng nhất – thay cho đăng xuất / đăng nhập trên máy chung |
| 2 | **Bỏ ô chọn người bán** ở màn hình bán hàng; **không gửi** `sellerId` | Người bán = người đang dùng |
| 3 | **Ẩn chức năng theo `role`**: STAFF không thấy menu Báo cáo, nút Huỷ đơn, tab Kiểm kê, nút thêm / sửa / ẩn ở trang Sản phẩm | Backend vẫn chặn (403) nếu lỡ gọi |
| 4 | **Trang quản lý tài khoản** (`admin.html` – mục 4.10) cho ADMIN; sau đăng nhập nếu `role == "ADMIN"` → chuyển thẳng sang trang này, menu chỉ có trang này | ADMIN không dùng được trang nghiệp vụ |
| 5 | **Trang báo cáo**: bỏ hỏi PIN / nút Khoá (`Api.withOwnerPin`, `/api/owner/*`); thêm 3 tab **Bán chạy / Bán chậm / Lợi nhuận** (mục 4.9) | `/api/owner/*` sẽ bị xoá |
| 6 | Màn hình **Đổi mật khẩu / Đổi PIN** của chính mình (`/api/me/password`, `/api/me/pin`) | Có thể đặt trong menu tài khoản |
| 7 | Cập nhật trang đăng nhập / hướng dẫn: tài khoản demo mới (mục 1) | `demo / demo123` không còn |

**Đã xoá khỏi backend ngày 03/12/2026** (frontend không còn dùng): trường `sellerId` trong `POST /api/orders` (nếu lỡ gửi thì bị bỏ qua), `ownerUnlocked` trong `/api/me`, `POST /api/owner/unlock`, `POST /api/owner/lock`; và hàm `Api.withOwnerPin` trong `api.js`.

---

## 8. ✅ Rà soát kịch bản xấu (05/12/2026 – D22, D23) – đã làm ở bản HTML/JS hiện tại

Danh sách kịch bản + kết quả mong đợi: `docs/review/kich-ban-xau.md`. Nếu viết lại frontend, **giữ đủ các điểm sau**:

1. **Ô số không được "đoán"**: không dùng kiểu `parseInt(s.replace(/\D/g,''))` (biến "abc" thành 0, "1.5" thành 15). Dùng `Ui.checkMoney(raw, nhãn, {required, positive})` và `Ui.checkQty(...)` → trả `{ value, error }`; có `error` thì `Ui.setFieldError(input, error)` và **không gửi**.
   - Tiền: chữ số, có thể có dấu chấm ngăn nghìn đúng nhóm 3 ("1.500.000"), không số lẻ, ≤ 10 tỷ.
   - Số lượng: tối đa 2 chữ số lẻ (dấu `,` hoặc `.`), ≤ 1.000.000.
   - `ui.js` tự lọc ký tự khi gõ theo `inputmode`: `numeric` (chỉ số + dấu chấm), `decimal` (số + `,` `.`), `tel` (số + - . ( ) khoảng trắng).
2. **Lỗi không bắt** (promise bị từ chối) → `ui.js` hiện toast; mất mạng → `NETWORK_ERROR` "Không kết nối được máy chủ…".
3. **Danh mục đã ẩn** (D23):
   - `GET /api/categories?includeInactive=true`, `/api/suppliers?includeInactive=true`, `/api/products?includeInactive=true` (chỉ CHỦ dùng – công tắc "Hiện cả mục đã ẩn"). Kết quả có thêm `active`; sản phẩm có thêm `categoryActive`, `supplierActive` (null nếu không có NPP).
   - `POST /api/categories/{id}/restore`, `/api/suppliers/{id}/restore`, `/api/products/{id}/restore` → trả lại đối tượng.
   - `DELETE /api/suppliers/{id}` trả `{ "productCount": n }` (số sản phẩm còn giữ tên NPP này).
   - **Form sửa sản phẩm**: nếu nhóm / NPP hiện tại của sản phẩm đã ẩn thì **vẫn phải có trong ô chọn** (kèm "(ngừng hợp tác)"), nếu không bấm Lưu sẽ làm mất NPP.
4. **Thu nợ**: NHÂN VIÊN không được gửi số nhỏ hơn số đã trả (403 `PAYMENT_DECREASE_FORBIDDEN`). Huỷ đơn đã trả tiền → nhắc hoàn tiền cho khách.
5. **Nhật ký lỗi – chỉ ADMIN** (`admin.html`, `js/admin-errors.js`):
   - `GET /api/admin/errors?unresolvedOnly=true|false` → `{ "unresolvedCount": 2, "items": [ { "id", "errorCode", "occurredAt", "username", "httpMethod", "path", "exceptionType", "message", "resolved", "resolvedAt", "resolvedBy" } ] }` (tối đa 200 dòng, mới nhất trước).
   - `GET /api/admin/errors/{id}` → `{ "summary": {…như trên}, "stackTrace": "..." }`.
   - `POST /api/admin/errors/{id}/resolve` body `{ "resolved": true }` (hoặc `false` để mở lại).
