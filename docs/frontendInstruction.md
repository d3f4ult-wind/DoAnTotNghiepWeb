# Hướng dẫn làm Frontend (dành cho người làm giao diện)

> Tài liệu này mô tả **mọi thứ frontend cần biết** để gọi backend: cách đăng nhập, định dạng lỗi, từng API (gửi gì / nhận gì), luồng của từng màn hình.
> Backend do sinh viên + AI làm; frontend **chỉ cần gọi API**, không cần đọc code Java.
> Khi API thay đổi, file này được cập nhật trước. Ngày cập nhật: **29/11/2026** (thêm `unpaidOnly`, dữ liệu đơn mẫu; **frontend được tự chọn công nghệ – D19; responsive là bắt buộc**).

---

## 0. Đọc nhanh (TL;DR)

1. **Công nghệ frontend: tự chọn** (HTML/JS thuần, React, Vue, Svelte… + Bootstrap, Tailwind, MUI… đều được – quyết định D19). Chỉ cần tuân thủ **3 ràng buộc ở mục 1A**: chạy chung địa chỉ với backend, gửi CSRF token, build ra file tĩnh để đóng gói chung.
2. Bản khởi đầu có sẵn (HTML + Bootstrap 5 + JS thuần) trong `app/src/main/resources/static/` – có thể dùng tiếp hoặc thay hẳn.
3. Lỗi luôn trả về JSON dạng `{ "code": "...", "message": "...", "details": ... }` → hiển thị `message` cho người dùng, xử lý riêng theo `code` khi cần.
4. **Responsive là BẮT BUỘC** (mục 6A): cả nhà đều bán hàng trên **điện thoại** khi đi giao hàng.
5. Người dùng là **người lớn tuổi**: chữ to, nút to, ít bước, tiếng Việt.
6. Đọc mục 7 trước khi làm: **một số API sẽ thay đổi sau buổi demo** (phân quyền theo vai trò – D15).

---

## 1. Chạy thử để làm giao diện

```powershell
cd E:\DoAnTotNghiepWeb\app
$env:DB_PASSWORD="mat-khau-root-mysql"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```
- Mở http://localhost:8080 → đăng nhập `demo` / `demo123`. PIN chủ (báo cáo): `1234`.
- Có sẵn **47 sản phẩm giả lập / 7 nhóm hàng / 3 người bán** (Bố, Mẹ, Con gái) và **~145 đơn bán mẫu trong 60 ngày gần nhất** (có đơn đặt cọc / nợ, 2 đơn đã huỷ, ~9 sản phẩm sắp hết / hết, ~9 sản phẩm chưa bán lần nào) → báo cáo doanh thu và lịch sử đơn có số liệu ngay.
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
| 400 | `VALIDATION_ERROR` | Thiếu / sai trường. `details` = `{ "tênTrường": "lý do" }` | Tô đỏ ô tương ứng |
| 400 | `INVALID_DISCOUNT` | Giảm giá > tổng tiền hàng | Báo lỗi ở ô giảm giá |
| 400 | `INVALID_PAYMENT` | Tiền khách trả > tổng đơn | Báo lỗi ở ô tiền trả |
| 400 | `ORDER_CANCELLED` | Thao tác trên đơn đã huỷ | Báo lỗi, tải lại đơn |
| 400 | `NO_CHANGE` | Kiểm kê nhưng số thực tế = số trên hệ thống | Thông báo nhẹ |
| 400 | `INVALID_RANGE` | Ngày kết thúc trước ngày bắt đầu | Báo lỗi ở ô ngày |
| 401 | – | Hết phiên đăng nhập | `api.js` **tự chuyển** về `/login.html` |
| 403 | `PIN_REQUIRED` | Gọi API báo cáo khi chưa nhập PIN | Dùng `Api.withOwnerPin(...)` – tự hỏi PIN |
| 403 | `PIN_INVALID` | PIN sai | "PIN không đúng" |
| 404 | `NOT_FOUND` | Không tìm thấy | Báo lỗi |
| 409 | `INSUFFICIENT_STOCK` | Không đủ tồn kho khi xác nhận đơn | Xem mục 5.1 |
| 409 | `DATA_CONFLICT` | Trùng dữ liệu (ví dụ tên nhóm hàng đã có, mã SP trùng) | Báo lỗi |
| 429 | `PIN_BLOCKED` | Sai PIN 5 lần → khoá 5 phút | Báo "thử lại sau ít phút" |
| 501 | `NOT_IMPLEMENTED` | API giai đoạn 2 chưa làm | Ẩn chức năng / hiện "đang phát triển" |

### 3.3. Bảng đổi mã sang tiếng Việt
| Mã | Tiếng Việt |
|---|---|
| `stockStatus`: `IN_STOCK` / `LOW` / `OUT` | Còn hàng (xanh) / Sắp hết (vàng) / Hết hàng (đỏ) |
| `paymentMethod`: `CASH` / `TRANSFER` | Tiền mặt / Chuyển khoản |
| `paymentStatus`: `PAID` / `PARTIAL` / `UNPAID` | Đã trả đủ / Đặt cọc – còn nợ / Chưa trả (nợ) |
| `status` (đơn): `COMPLETED` / `CANCELLED` | Hoàn thành / Đã huỷ |
| `type` (sổ kho): `OPENING` / `SALE` / `CANCEL_SALE` / `RECEIPT` / `ADJUSTMENT` | Tồn đầu / Bán hàng / Huỷ đơn (hoàn kho) / Nhập hàng / Kiểm kê |

---

## 4. Danh sách API chi tiết

> Tất cả API (trừ `/api/csrf`) đều **cần đăng nhập**. Các ví dụ JSON dưới đây là dữ liệu thật của chế độ demo.

### 4.1. Đăng nhập / phiên

| Method | URL | Mô tả |
|---|---|---|
| `GET` | `/api/csrf` | Lấy CSRF token. `api.js` tự gọi, frontend không cần quan tâm |
| `POST` | `/login` | **Form HTML** (không phải JSON): `username`, `password`, `remember-me` (checkbox), kèm trường CSRF. Đúng → chuyển tới `/`; sai → `/login.html?error`. Đã làm xong trong `login.html` |
| `POST` | `/logout` | Đăng xuất → `/login.html?logout`. Dùng `Api.logout()` |
| `GET` | `/api/me` | Người đang đăng nhập |

`GET /api/me` →
```json
{ "username": "demo", "ownerUnlocked": false }
```
`ownerUnlocked` = đã nhập PIN chủ và còn hiệu lực (10 phút) hay chưa.

### 4.2. PIN chủ cửa hàng (để xem báo cáo – tạm thời, xem mục 7)
| Method | URL | Body | Trả về |
|---|---|---|---|
| `POST` | `/api/owner/unlock` | `{ "pin": "1234" }` | `{ "unlockedUntil": "2026-11-29T13:25:00Z" }` |
| `POST` | `/api/owner/lock` | – | (trống) – khoá lại ngay |

Không cần gọi trực tiếp: bọc lời gọi báo cáo trong `Api.withOwnerPin(() => Api.get(...))`, hàm sẽ tự hỏi PIN khi cần.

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

### 4.6. Người bán (tạm thời – sẽ bỏ, xem mục 7)
| Method | URL | Trả về |
|---|---|---|
| `GET` | `/api/sellers` | `[{ "id": 1, "name": "Bố", "active": true }, ...]` |

### 4.7. Đơn hàng
| Method | URL | Mô tả |
|---|---|---|
| `POST` | `/api/orders` | **Xác nhận đơn**: lưu đơn + trừ kho (một lần, không có bước lưu nháp – mục 5.1) |
| `GET` | `/api/orders?from=2026-11-01&to=2026-11-29&sellerId=1&paymentStatus=PARTIAL&unpaidOnly=true` | Lịch sử đơn. `from`/`to` mặc định là hôm nay; các tham số khác không bắt buộc. `unpaidOnly=true` = chỉ **đơn còn nợ** (đặt cọc hoặc chưa trả, chưa huỷ). Mới nhất ở trên |
| `GET` | `/api/orders/{id}` | Chi tiết đơn (kèm danh sách món) |
| `PATCH` | `/api/orders/{id}/payment` | Thu nợ / thu tiền còn lại |
| `POST` | `/api/orders/{id}/cancel` | Huỷ đơn đã hoàn thành → **hoàn lại kho** |

Body `POST /api/orders`:
```json
{
  "sellerId": 2,                 // bắt buộc (tạm thời – mục 7)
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
| `POST` | `/api/inventory/adjustments` | **Kiểm kê**: nhập số đếm thực tế |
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

### 4.9. Báo cáo (cần PIN chủ – bọc bằng `Api.withOwnerPin`)
| Method | URL | Trạng thái |
|---|---|---|
| `GET` | `/api/reports/revenue?from=2026-11-01&to=2026-11-30&groupBy=DAY` | ✅ `groupBy`: `DAY` / `WEEK` (tuần bắt đầu thứ Hai) / `MONTH` |
| `GET` | `/api/reports/best-sellers?from=&to=&limit=10` | ⬜ giai đoạn 2 (trả `501`) |
| `GET` | `/api/reports/slow-moving` | ⬜ giai đoạn 2 |
| `GET` | `/api/reports/gross-profit?from=&to=` | ⬜ giai đoạn 2 |
| `GET` | `/api/reports/revenue/export?from=&to=` | ⬜ giai đoạn 2 – tải file Excel (dùng `location.href = url`, không dùng `Api.get`) |

`revenue` trả về (chỉ tính đơn hoàn thành, ngày nào không bán thì **không có dòng**):
```json
{
  "from": "2026-11-01", "to": "2026-11-30", "groupBy": "WEEK",
  "rows": [ { "periodStart": "2026-11-16", "label": "Tuần 16/11 – 22/11", "orderCount": 3, "revenue": 1500000 } ],
  "totalOrders": 3, "totalRevenue": 1500000
}
```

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
- Bộ lọc: từ ngày – đến ngày (mặc định hôm nay), người bán, trạng thái thanh toán. Nút nhanh **"Đơn còn nợ"** → `unpaidOnly=true` (nên kèm khoảng ngày rộng, ví dụ 3 tháng gần nhất).
- Bấm một đơn → hộp chi tiết (`GET /api/orders/{id}`):
  - Nếu còn nợ: nút **"Thu tiền"** → nhập số tiền trả thêm → `PATCH .../payment` với **tổng** đã trả (mục 4.7).
  - Nút **"Huỷ đơn"** (hỏi xác nhận 2 lần, ghi rõ "hàng sẽ được trả lại kho") → `POST .../cancel`. Sau D15 chỉ CHỦ thấy nút này.
- Đơn `CANCELLED`: hiện mờ, gạch ngang, không có nút.

### 5.4. Báo cáo – `reports.html`
- Chọn kỳ (nút nhanh: Hôm nay / Tuần này / Tháng này / tuỳ chọn) + chọn gộp theo Ngày / Tuần / Tháng.
- `Api.withOwnerPin(() => Api.get('/api/reports/revenue?...'))` → bảng + biểu đồ cột (có thể dùng Chart.js từ CDN) + dòng tổng.
- Các báo cáo giai đoạn 2: tạm hiện "Đang phát triển".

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

## 7. ⚠️ Thay đổi sắp tới (sau buổi demo) – phân quyền D15
Thiết kế chính thức có 3 vai trò **ADMIN / CHỦ / NHÂN VIÊN** và **đổi người bằng PIN 4 số** trên máy dùng chung (xem `docs/decisions.md` – D15). Khi backend làm xong, API sẽ thay đổi như sau (chi tiết chính xác sẽ cập nhật vào file này):

| Hiện tại | Sắp thành |
|---|---|
| `sellerId` trong `POST /api/orders` | **Bỏ** – người bán = người đang đăng nhập |
| `GET /api/sellers` | Bỏ; thay bằng danh sách người dùng để hiện nút đổi người |
| `GET /api/me` → `{ username, ownerUnlocked }` | `{ userId, username, displayName, role }` (`role`: `ADMIN` / `OWNER` / `STAFF`) |
| PIN chủ mở khoá báo cáo (`/api/owner/unlock`) | Bỏ; báo cáo chỉ dành cho `OWNER` (403 với người khác) |
| – | **Mới:** đổi người nhanh: `POST /api/session/switch` `{ userId, pin }` |
| – | **Mới:** màn hình ADMIN quản lý tài khoản: `/api/admin/users` |
| – | `costPrice`, lợi nhuận, nút huỷ đơn / kiểm kê: chỉ hiện với `OWNER` |

Gợi ý để đỡ sửa lại: viết giao diện sao cho **ô chọn người bán** và **phần hỏi PIN** nằm gọn ở một chỗ, dễ thay thế.
