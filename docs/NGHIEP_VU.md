# ĐẶC TẢ NGHIỆP VỤ CHO NGƯỜI VIẾT LẠI CODE (REFACTOR)

> **Đọc file này TRƯỚC KHI sửa / viết lại bất kỳ dòng code nghiệp vụ nào.**
> Mục tiêu: viết lại code (đổi cấu trúc, đổi tên, tách lớp, đổi framework frontend…) mà **hành vi nghiệp vụ giữ nguyên 100%**.
> File viết cho cả **người** và **AI (Claude, Codex…)**: mỗi quy tắc có mã số, có nguồn, có ví dụ số, có cách kiểm chứng.
>
> Cập nhật: 05/12/2026 – khớp code sau đợt rà soát kịch bản xấu (D22, D23). Code là nguồn sự thật cuối cùng;
> nếu thấy code và file này lệch nhau → **dừng lại, hỏi người phụ trách**, đừng tự chọn một bên.

---

## Mục lục
0. [Cách đọc và dùng file này](#0-cách-đọc-và-dùng-file-này)
1. [Bối cảnh cửa hàng – gốc của mọi quy tắc](#1-bối-cảnh-cửa-hàng--gốc-của-mọi-quy-tắc)
2. [Bản đồ nghiệp vụ và quan hệ giữa chúng](#2-bản-đồ-nghiệp-vụ-và-quan-hệ-giữa-chúng)
3. [Bảng truy vết: phỏng vấn → yêu cầu → quyết định → code → test](#3-bảng-truy-vết)
4. [Thuật ngữ và mô hình dữ liệu khái niệm](#4-thuật-ngữ-và-mô-hình-dữ-liệu-khái-niệm)
5. [BẤT BIẾN toàn hệ thống (không bao giờ được phá)](#5-bất-biến-toàn-hệ-thống)
6. [Đặc tả từng nghiệp vụ](#6-đặc-tả-từng-nghiệp-vụ)
7. [Ma trận phân quyền](#7-ma-trận-phân-quyền)
8. [Hợp đồng API phải giữ nguyên](#8-hợp-đồng-api-phải-giữ-nguyên)
9. [Hướng dẫn refactor: nên làm gì, thứ tự, bẫy cần tránh](#9-hướng-dẫn-refactor)
10. [Những thứ KHÔNG được tự ý thêm vào](#10-những-thứ-không-được-tự-ý-thêm-vào)
11. [Bộ kiểm thử hồi quy tối thiểu](#11-bộ-kiểm-thử-hồi-quy-tối-thiểu)
12. [Câu hỏi còn mở với khách hàng](#12-câu-hỏi-còn-mở-với-khách-hàng)

---

## 0. Cách đọc và dùng file này

### 0.1. Ký hiệu nguồn (vì sao có quy tắc này)
| Ký hiệu | Nghĩa | Mức độ được đổi |
|---|---|---|
| **PV-n** | Câu hỏi số *n* trong `docs/survey/tong_hop_phong_van_khach_hang.txt` – khách hàng đã trả lời | Không đổi nếu khách chưa đồng ý |
| **PGNV** | Phiếu giao nhiệm vụ đồ án (`docs/survey/phieu_giao_nhiem_vu.xlsx`) – đã cam kết với nhà trường | Không đổi |
| **Dnn** | Quyết định thiết kế số *nn* trong `docs/decisions.md` | Đổi được nhưng phải ghi quyết định mới |
| **Fnn / Nnn** | Yêu cầu chức năng / phi chức năng trong `docs/requirements.md` | Như nguồn của yêu cầu đó |
| **SV** | Sinh viên đề xuất, khách chưa xác nhận | Đổi được, ghi lại lý do |

### 0.2. Ký hiệu mức bắt buộc
- **PHẢI** – sai là lỗi nghiệp vụ (sai tiền, sai kho, lộ dữ liệu). Refactor xong mà vi phạm = **không được merge**.
- **NÊN** – thiết kế hiện tại chọn vậy vì có lý do; đổi được nếu có lý do tốt hơn và ghi vào `decisions.md`.
- **CÓ THỂ** – chi tiết cài đặt, thoải mái đổi.

### 0.3. Quy trình cho AI / người refactor
1. Đọc mục 1, 5, 9 (bắt buộc). Đọc mục 6.x của nghiệp vụ mình sắp sửa.
2. Trước khi sửa: chạy `cd app; .\mvnw.cmd test` – phải xanh. Ghi lại số test.
3. Nếu nghiệp vụ sắp sửa **chưa có test** cho quy tắc nào trong mục 6.x → **viết test trước** (test "chụp hành vi" – characterization test), chạy xanh trên code cũ, rồi mới refactor.
4. Refactor từng bước nhỏ, sau mỗi bước chạy test.
5. Chạy kịch bản tay ở mục 11 + `docs/review/kich-ban-xau.md` mục 7.
6. Ghi nhật ký vào `PLAN.md`; quyết định mới vào `docs/decisions.md`; đổi API → cập nhật `docs/frontendInstruction.md` (luật AGENTS.md số 7, 10).

---

## 1. Bối cảnh cửa hàng – gốc của mọi quy tắc

Hiểu đúng bối cảnh thì sẽ hiểu vì sao code "phức tạp" ở những chỗ tưởng thừa. Mỗi dòng dưới đây là một **ràng buộc thật**:

| # | Sự thật về quán | Nguồn | Hệ quả bắt buộc lên thiết kế |
|---|---|---|---|
| B1 | Hộ kinh doanh gia đình, **3 người bán** (bố, mẹ, con gái) | PV-2 | 3 vai trò CHỦ; có thể thuê thêm NHÂN VIÊN sau (D15) |
| B2 | Bán **nhiều nhóm hàng rất khác nhau**: điện nước, lọc nước, bếp từ, điện lạnh, gia dụng, thiết bị vệ sinh, gạch ốp lát | PV-1 | Nhóm hàng **tự định nghĩa**, không gắn cứng 7 nhóm; số lượng có **số lẻ** (gạch m², ống mét) |
| B3 | Mở cửa 6:30 – 23:30 | PV-3 | Đơn sáng sớm phải vào **đúng ngày** → cố định múi giờ VN (D22) |
| B4 | Ghi **sổ tay**, mỗi nhóm hàng một quyển; tra cứu chậm, dễ nhầm | PV-5, 6, 7 | Tìm kiếm nhanh theo tên / mã; một nơi duy nhất cho tất cả |
| B5 | **Không theo dõi tồn** → khách chờ rồi mới biết hết hàng | PV-12, 13, 24 | **Thấy tồn ngay khi thêm món vào đơn**; tồn phải **luôn đúng** – đây là ưu tiên số 1 của chủ quán (PV-14) |
| B6 | Tính tiền, nhớ giá thủ công bất tiện | PV-14 | Tự điền giá, tự tính tổng |
| B7 | Giá tương đối cố định, nhưng **giảm giá / thương lượng** với khách quen | PV-9 | Cho **sửa đơn giá từng dòng** và **giảm giá cả đơn**; phải lưu cả giá niêm yết lẫn giá bán thật |
| B8 | Thanh toán **tiền mặt + chuyển khoản**; có **đặt cọc** và **nợ** | PV-10, 11 | Trạng thái thanh toán 3 mức; thu nợ sau |
| B9 | Cần quản lý thêm **giá nhập** và **nhà phân phối** | PV-15 | Giá nhập để tính lợi nhuận; NPP gắn với sản phẩm và phiếu nhập |
| B10 | Muốn xem doanh thu ngày/tuần/tháng, hàng bán chạy, sắp hết, bán chậm | PV-17, 18 | Module báo cáo |
| B11 | Từng bỏ **Sapo vì quá phức tạp**, chỉ 1/3 người dùng được; bố mẹ lớn tuổi | PV-19 | **Ít bước, chữ to, ít tính năng** – không thêm gì khách không cần (mục 10) |
| B12 | **Bảo mật doanh thu**; không cho chụp sổ | PV-20, 21 | Chỉ CHỦ xem báo cáo; nhân viên không thấy tổng hợp doanh thu |
| B13 | Kê khai thuế mẫu hộ kinh doanh < 1 tỷ/năm; cần xuất **Excel** (không PDF) | PV-22, 23 | Sổ doanh thu mẫu S1a-HKD (D05, D20) |
| B14 | **1 máy tính chung** ở quầy, đông khách không thể đăng xuất/đăng nhập liên tục; ai cũng **đi giao hàng** (điện thoại) | Trao đổi SV (requirements §1) | Đổi người bằng PIN 4 số (D15); giao diện responsive (N03) |

**Hai câu cần nhớ nhất:**
1. *"Tồn kho phải đúng"* (B5) – mọi quy tắc về kho, khoá, transaction, sổ kho đều để phục vụ câu này.
2. *"Đơn giản hơn Sapo"* (B11) – mọi tính năng mới đều phải hỏi "khách có cần không?".

---

## 2. Bản đồ nghiệp vụ và quan hệ giữa chúng

### 2.1. Sơ đồ quan hệ (Mermaid – dán vào https://mermaid.live để xem)
```mermaid
flowchart LR
  subgraph TK[Tài khoản]
    A1[Đăng nhập] --> A2[Đổi người bằng PIN]
    A3[ADMIN quản lý tài khoản] -.tạo.-> SELLER[(Người bán)]
  end
  subgraph DM[Danh mục]
    C1[Nhóm hàng] --> P1[Sản phẩm]
    C2[Nhà phân phối] --> P1
  end
  subgraph KHO[Kho]
    L[(SỔ KHO\nstock_movement)]
    R1[Nhập hàng] --> L
    R2[Kiểm kê] --> L
    R3[Cảnh báo sắp hết]
  end
  subgraph BH[Bán hàng]
    O1[Lập đơn nháp] --> O2[Xác nhận đơn + thanh toán]
    O2 --> O3[Tra cứu đơn]
    O3 --> O4[Thu nợ]
    O3 --> O5[Huỷ đơn - CHỦ]
  end
  subgraph BC[Báo cáo - chỉ CHỦ]
    B1[Doanh thu] --> B5[Xuất Excel S1a]
    B2[Bán chạy]
    B3[Bán chậm]
    B4[Lợi nhuận gộp]
  end
  P1 -- tồn đầu kỳ --> L
  O2 -- trừ kho --> L
  O5 -- hoàn kho --> L
  R1 -- cập nhật giá nhập --> P1
  P1 -- tồn hiện tại --> O1
  P1 --> R3
  A2 -- người bán của đơn --> O2
  SELLER --> O2
  O2 -- đơn COMPLETED --> B1 & B2 & B4
  O2 -- ngày bán cuối --> B3
  P1 -- tồn x giá nhập --> B3
```

### 2.2. Các "dòng chảy" quan trọng (đọc như câu chuyện)
1. **Dòng hàng:** NPP giao hàng → *Nhập hàng* (cộng tồn, cập nhật giá nhập) → *Bán* (trừ tồn) → nếu khách trả lại / ghi nhầm → *Huỷ đơn* (hoàn tồn) → cuối kỳ đếm thực tế → *Kiểm kê* (chỉnh tồn). **Mọi bước đều ghi 1 dòng sổ kho.**
2. **Dòng tiền:** *Xác nhận đơn* ghi số tiền khách trả → nếu chưa đủ thì đơn "còn nợ" → *Thu nợ* cập nhật tổng đã trả → *Báo cáo doanh thu* cộng **tổng tiền đơn** (không phải số đã thu) của đơn hoàn thành.
3. **Dòng giá:** giá bán / giá nhập nằm ở *Sản phẩm* → khi bán được **chụp lại** vào dòng đơn → báo cáo dùng bản chụp, nên sửa giá sau này **không** làm đổi số liệu cũ.
4. **Dòng người:** ADMIN tạo tài khoản → tài khoản CHỦ/NHÂN VIÊN tự có *Người bán* cùng tên → ai đang dùng máy (đăng nhập hoặc đổi người bằng PIN) thì đơn ghi người đó.

### 2.3. Phụ thuộc giữa các module (quy tắc D13 – modular monolith)
```
auth ──► seller (qua SellerService)
sales ──► catalog (qua CatalogService: khoá sản phẩm, đọc sản phẩm)
sales ──► inventory.StockLedger (ghi sổ kho)
sales ──► seller (SellerRepository – NGOẠI LỆ có chủ đích, chỉ đọc)
inventory ──► catalog (qua CatalogService)
report ──► sales (qua OrderService) và catalog (qua CatalogService)
catalog ──► inventory.StockLedger (tồn đầu kỳ khi tạo sản phẩm)
common, config, errorlog: dùng chung
```
- **PHẢI**: module A chỉ gọi **Service công khai** của module B, không gọi Repository của B (trừ ngoại lệ đã ghi).
- **PHẢI**: chỉ `StockLedger` được đổi `product.stock_qty` (xem INV-02).
- Lưu ý vòng phụ thuộc: `catalog → inventory.StockLedger → (Product entity của catalog)`. Đây là vòng ở mức class, chấp nhận được vì StockLedger chỉ là "cuốn sổ". Nếu refactor tách module thành Maven module riêng, cần đưa StockLedger vào một module "kho lõi" mà cả catalog và inventory cùng phụ thuộc.

---

## 3. Bảng truy vết

| Nghiệp vụ (mục 6) | Câu phỏng vấn | Yêu cầu | Quyết định | Code chính | Test hiện có |
|---|---|---|---|---|---|
| 6.1 Đăng nhập, tài khoản, vai trò | PV-2, 20 | F01, F02b, N02 | D15 | `auth/*`, `config/SecurityConfig` | `AccountServiceTest` |
| 6.2 Đổi người bằng PIN | PV-2, 20 (+ ràng buộc 1 PC) | F02 | D15 | `auth/UserSwitchService`, `AuthController` | `UserSwitchServiceTest` |
| 6.3 Làm mới tài khoản mỗi yêu cầu | – (rà soát) | N02 | D22 | `auth/SessionUserRefreshFilter` | (tay: kich-ban-xau 5.1) |
| 6.4 Nhóm hàng | PV-1, 5 | F03 | D23 | `catalog/CatalogService` | `CatalogRulesTest` |
| 6.5 Nhà phân phối | PV-15 | F05 | D17, D23 | `catalog/CatalogService` | `CatalogRulesTest` |
| 6.6 Sản phẩm + trạng thái tồn | PV-5, 12, 13, 15, 24 | F04, F06 | D07, D16, D23 | `catalog/*` | `CatalogRulesTest` |
| 6.7 Đơn nháp (giỏ hàng) | PV-8, 9, 13, 24 | F07 | D18 | `static/js/sale.js` | (tay) |
| 6.8 Xác nhận đơn, thanh toán, trừ kho | PV-8, 9, 10, 11, 13, 14 | F07, F08 | D09, D11, D18 | `sales/OrderService.create` | `SalesOrderPaymentTest` |
| 6.9 Tra cứu đơn | PV-6, 11 | F10, F18 | D21 | `OrderService.search` | `PaymentRulesTest` (khoảng ngày) |
| 6.10 Thu nợ | PV-11 | F10 | D18, D22 | `OrderService.updatePayment` | `PaymentRulesTest` |
| 6.11 Huỷ đơn đã hoàn thành | (PGNV) | F10 | D18, D22 | `OrderService.cancel` | (tay: kich-ban-xau 4.1) |
| 6.12 Nhập hàng | PV-15 | F09 | D17 | `inventory/InventoryService.createReceipt` | (chưa có – nên viết) |
| 6.13 Kiểm kê | (PGNV) | F17 | D09, D10 | `InventoryService.adjust` | (chưa có – nên viết) |
| 6.14 Sổ kho | PV-12 | F08 | D10 | `inventory/StockLedger` | (gián tiếp) |
| 6.15 Cảnh báo sắp hết / hết | PV-18 | F12 | D17 | `ProductRepository.findLowStock`, `Product.stockStatus` | (chưa có – nên viết) |
| 6.16 Doanh thu ngày/tuần/tháng | PV-16, 17 | F11 | – | `report/ReportService.revenue` | `ReportServiceTest` |
| 6.17 Bán chạy | PV-17 | F13 | – | `ReportService.bestSellers` | `ReportServiceTest` |
| 6.18 Bán chậm | PV-18 | F14 | – | `ReportService.slowMoving` | `ReportServiceTest` |
| 6.19 Lợi nhuận gộp | (PGNV/SV) | F15 | D06 | `ReportService.grossProfit` | `ReportServiceTest` |
| 6.20 Xuất Excel S1a-HKD | PV-22, 23 | F16 | D05, D20 | `report/ExcelExportService` | `ExcelExportServiceTest` |
| 6.21 Xử lý lỗi, nhật ký lỗi | – (rà soát) | N01 | D22 | `common/GlobalExceptionHandler`, `errorlog/*` | `FieldLabelsTest` |

---

## 4. Thuật ngữ và mô hình dữ liệu khái niệm

| Thuật ngữ | Nghĩa nghiệp vụ | Bảng / class |
|---|---|---|
| **Người dùng / tài khoản** | Một người đăng nhập được. Có vai trò ADMIN / OWNER (CHỦ) / STAFF (NHÂN VIÊN) | `app_user` / `AppUser` |
| **Người bán** | Tên ghi trên đơn ("Mẹ", "Bố"). Mỗi tài khoản CHỦ/NV nối đúng 1 người bán | `seller` / `Seller` |
| **Nhóm hàng** | Phân loại tự đặt (Gạch, Lọc nước…) | `category` |
| **Nhà phân phối (NPP)** | Nơi cung cấp hàng | `supplier` |
| **Sản phẩm** | Một mặt hàng bán được, có **1 đơn vị tính cố định** (D07). Biến thể = sản phẩm riêng (D16) | `product` |
| **Tồn hiện tại** | `product.stock_qty` – số lượng đang có theo hệ thống | |
| **Ngưỡng sắp hết** | `product.low_stock_threshold`, đặt riêng từng sản phẩm | |
| **Giá bán niêm yết** | `product.sale_price` – giá điền sẵn khi bán | |
| **Giá nhập** | `product.cost_price` – giá nhập **gần nhất** (không phải bình quân) | |
| **Sổ kho** | Nhật ký mọi biến động tồn: loại, số thay đổi (+/−), tồn sau | `stock_movement` / `StockLedger` |
| **Đơn nháp** | Giỏ hàng trên màn hình, **chưa** lưu CSDL | localStorage trình duyệt |
| **Đơn (đã xác nhận)** | Đã lưu, đã trừ kho; trạng thái `COMPLETED` hoặc `CANCELLED` | `sales_order` |
| **Dòng đơn** | Một sản phẩm trong đơn, kèm **bản chụp** tên, đơn vị, giá niêm yết, giá bán thật, giá nhập lúc bán | `sales_order_item` |
| **Tổng tiền hàng** (`subtotal`) | Tổng thành tiền các dòng | |
| **Giảm giá** (`discount_amount`) | Giảm trên cả đơn | |
| **Tổng đơn** (`total_amount`) | = tổng tiền hàng − giảm giá. **Đây là doanh thu của đơn** | |
| **Đã trả** (`paid_amount`) | Tổng số tiền khách đã đưa tính đến hiện tại (không phải lần trả gần nhất) | |
| **Trạng thái thanh toán** | `PAID` trả đủ / `PARTIAL` đặt cọc – còn nợ / `UNPAID` chưa trả | |
| **Phiếu nhập** | Một lần nhập hàng, nhiều dòng | `stock_receipt(_item)` |
| **Kiểm kê** | Đếm thực tế rồi chỉnh tồn theo số đếm | `stock_movement` loại `ADJUSTMENT` |
| **Ẩn / ngừng** | Xoá mềm (`active = false`). Không bao giờ xoá thật dữ liệu nghiệp vụ | |
| **Mã lỗi hệ thống** | `E-XXXXXX` – mã ngắn người dùng báo cho quản trị viên | `error_log` |

Sơ đồ ERD đầy đủ: `docs/diagram/erd.mmd`. Đặc tả bảng: `docs/design/database.md`. Nguồn sự thật schema: `app/src/main/resources/db/migration/V*.sql`.

---

## 5. BẤT BIẾN toàn hệ thống

> Bất biến = điều **luôn đúng** sau mọi thao tác. Refactor xong, mọi bất biến vẫn phải đúng. Mỗi cái kèm cách kiểm chứng.

| Mã | Bất biến | Vì sao (nguồn) | Kiểm chứng |
|---|---|---|---|
| **INV-01** | Tiền là **số nguyên VND**, kiểu `BigDecimal` / `DECIMAL(15,0)`. Không bao giờ dùng `double`/`float`. Làm tròn `HALF_UP` về 0 chữ số (`Money.round`) | AGENTS luật 4 | grep `double` trong code nghiệp vụ phải rỗng |
| **INV-02** | `product.stock_qty` **chỉ** được đổi bởi `StockLedger.record`, và mỗi lần đổi ghi đúng **1 dòng** `stock_movement` | D10 | grep `setStockQty` chỉ xuất hiện trong `StockLedger` |
| **INV-03** | Với mọi sản phẩm: `stock_qty` = tổng `quantity_change` của sản phẩm đó trong sổ kho; `stock_after` của dòng mới nhất = `stock_qty` | D10 | SQL: `SELECT p.id FROM product p JOIN (SELECT product_id, SUM(quantity_change) s FROM stock_movement GROUP BY product_id) m ON m.product_id=p.id WHERE m.s <> p.stock_qty;` → rỗng |
| **INV-04** | Lưu đơn + trừ kho (và huỷ đơn + hoàn kho, nhập hàng + cộng kho) nằm trong **một transaction**: lỗi ở bước nào cũng rollback tất cả | D09, PGNV | Test: ném lỗi giữa chừng → không có đơn, tồn không đổi |
| **INV-05** | Trước khi đọc/sửa tồn để bán/huỷ/nhập/kiểm kê, **khoá dòng sản phẩm** (`SELECT … FOR UPDATE`) **theo thứ tự id tăng dần** | D09 (chống bán quá món cuối, chống deadlock) | Code: mọi luồng đổi tồn đi qua `CatalogService.lockProductsForUpdate` |
| **INV-06** | Huỷ đơn và thu nợ **khoá dòng đơn** trước khi kiểm tra trạng thái | D22 (chống hoàn kho 2 lần, ghi đè tiền) | `OrderService.findForUpdate` |
| **INV-07** | Dòng đơn lưu **bản chụp** tên, đơn vị, giá niêm yết, giá bán thật, giá nhập **tại thời điểm bán**. Báo cáo chỉ dùng bản chụp, không join ngược sang `product` để lấy giá | D11 | Sửa giá sản phẩm → báo cáo kỳ cũ không đổi |
| **INV-08** | `total_amount = subtotal − discount_amount`; `0 ≤ discount ≤ subtotal`; `0 ≤ paid ≤ total`; `subtotal = Σ line_total`; `line_total = round(unit_price × quantity)` | D18, CHECK trong V1 | `SalesOrderPaymentTest` + CHECK của CSDL |
| **INV-09** | `payment_status` **suy ra** từ `paid` và `total`: `paid ≥ total` → PAID; `paid = 0` → UNPAID; còn lại → PARTIAL. Không bao giờ set tay | D18 | `SalesOrder.applyPayment` là chỗ duy nhất |
| **INV-10** | Doanh thu, bán chạy, bán chậm, lợi nhuận **chỉ tính đơn `COMPLETED`**. Đơn huỷ không tính. Đơn còn nợ **vẫn tính** (doanh thu là tổng đơn, không phải số đã thu) | PV-17, D20 | `ReportServiceTest` |
| **INV-11** | Không xoá thật nhóm hàng, NPP, sản phẩm, người bán, tài khoản, đơn, phiếu nhập, sổ kho. Chỉ ẩn / khoá / huỷ (trạng thái) | D10, D11, D15, D23 | Không có `deleteById` trên các repository này trong luồng nghiệp vụ |
| **INV-12** | Mọi thời gian theo **Asia/Ho_Chi_Minh** (JVM, Hibernate, Jackson, MySQL URL). "Ngày" của đơn = ngày theo giờ VN | B3, D22 | `QlbhApplication.main`, `application.yml` |
| **INV-13** | Số lượng: `> 0` ở dòng đơn / phiếu nhập; tối đa **2 chữ số thập phân** (`DECIMAL(12,2)`); ≤ 1.000.000 mỗi dòng | B2, D22 | `@Digits(7,2)` + `Limits.MAX_QTY` |
| **INV-14** | Phân quyền đặt **một chỗ** (`SecurityConfig`) và kiểm tra ở **backend**. Frontend ẩn nút chỉ để đẹp, không phải để bảo mật | D15, N02 | Gọi API trực tiếp bằng tài khoản NV → 403 |
| **INV-15** | Lỗi luôn trả JSON `{code, message, details}` với `message` tiếng Việt người thường đọc được; lỗi bất ngờ không lộ chi tiết kỹ thuật, có mã `E-XXXXXX` và được ghi `error_log` | D22, N01 | Mục 6.21 |
| **INV-16** | Dữ liệu demo chỉ nạp ở profile `demo` (`db/demo/V9xx`). CSDL thật của quán **trống** | D08, N06 | `application.yml` chỉ có `db/migration` |
| **INV-17** | Migration Flyway đã chạy **không bao giờ sửa**; thay đổi schema = file `V{n+1}__*.sql` mới | D12 | So sánh checksum Flyway |

---

## 6. Đặc tả từng nghiệp vụ

> Khuôn mẫu mỗi mục: **Mục đích & nguồn** → **Ai được làm** → **Dữ liệu vào & kiểm tra** → **Các bước (thứ tự quan trọng)** → **Kết quả** → **Lỗi** → **⚠️ Lưu ý / bẫy khi refactor** → **Liên quan** → **Test nên có**.
> Mã lỗi viết `CODE (HTTP)`.

### 6.1. Đăng nhập, tài khoản, vai trò
- **Mục đích & nguồn:** mỗi người một tài khoản để biết ai bán (PV-2) và để giấu doanh thu với người không phải chủ (PV-20). PGNV ban đầu ghi "một tài khoản chung" – đã thay bằng D15.
- **Ba vai trò (D15):**
  - **ADMIN** (sinh viên / người kỹ thuật): **chỉ** quản lý tài khoản và xem nhật ký lỗi. Không bán, không xem kho, không xem doanh thu trong ứng dụng.
  - **OWNER – CHỦ** (bố, mẹ, con gái): toàn quyền nghiệp vụ + báo cáo + huỷ đơn + kiểm kê + sửa danh mục.
  - **STAFF – NHÂN VIÊN** (nếu thuê): bán, thu nợ (chỉ tăng), nhập hàng, xem kho. Không báo cáo, không sửa danh mục, không huỷ đơn, không kiểm kê.
- **Đăng nhập:** form `POST /login` (Spring Security), cookie phiên, phiên sống **12 giờ**; "Ghi nhớ đăng nhập" **30 ngày** (remember-me). CSRF bật.
- **Quản lý tài khoản (ADMIN) – quy tắc:**
  1. Tên đăng nhập duy nhất → `USERNAME_TAKEN (400)`.
  2. Tạo CHỦ/NV **bắt buộc có PIN** (4–6 chữ số) → `PIN_REQUIRED (400)`. ADMIN không có PIN.
  3. Tạo CHỦ/NV **tự tạo Người bán cùng tên hiển thị** (tên người bán duy nhất → `SELLER_NAME_TAKEN`).
  4. Chỉ đổi vai trò **OWNER ↔ STAFF**. Không đổi sang/khỏi ADMIN → `ROLE_CHANGE_NOT_ALLOWED`.
  5. Không tự khoá mình → `CANNOT_DEACTIVATE_SELF`. Không khoá ADMIN cuối cùng → `LAST_ADMIN`.
  6. Đổi tên hiển thị → đổi luôn tên Người bán tương ứng (đơn cũ hiển thị tên mới vì nối theo id).
  7. Khoá = `active=false`, **không xoá** (đơn cũ vẫn giữ người bán – INV-11).
  8. Tự đổi mật khẩu / PIN phải nhập mật khẩu hiện tại → `WRONG_PASSWORD`. ADMIN không đặt PIN → `PIN_NOT_ALLOWED`.
- **Tài khoản ADMIN đầu tiên:** tạo lúc khởi động nếu bảng `app_user` trống, từ `APP_USERNAME` / `APP_PASSWORD` (`InitialDataRunner`).
- **⚠️ Lưu ý:**
  - Mật khẩu và PIN **băm bcrypt** (`{bcrypt}…`), không bao giờ lưu / log bản rõ.
  - `/api/me` trả thông tin người đang dùng (kể cả sau khi đổi người) – frontend dựa vào `role` để ẩn chức năng.
  - Cookie "ghi nhớ" thuộc **người đăng nhập bằng mật khẩu**, không phải người được đổi sang.
- **Test nên có:** đủ 8 quy tắc trên (đã có phần lớn trong `AccountServiceTest`).

### 6.2. Đổi người bằng PIN trên máy chung
- **Mục đích & nguồn:** 3 người dùng **1 PC**, đông khách không thể đăng xuất/nhập (B14); bố mẹ lớn tuổi → gõ 4 số thay vì mật khẩu. Giống máy POS siêu thị.
- **Luồng:** `GET /api/session/users` (danh sách người có thể đổi sang: đang hoạt động, không phải ADMIN, có PIN) → người dùng chọn tên, gõ PIN → `POST /api/session/switch {userId, pin}` → server thay "người đang đăng nhập" trong phiên.
- **Quy tắc:**
  1. Sai PIN, hoặc người đích bị khoá / là ADMIN / không có PIN → **cùng một lỗi** `PIN_INVALID (403)` "PIN không đúng" (không tiết lộ lý do – tránh dò tài khoản).
  2. Sai **5 lần liên tiếp** (cấu hình `app.pin.max-attempts`) → khoá đổi người **5 phút** (`block-minutes`) **theo phiên trình duyệt** → `PIN_BLOCKED (429)`. Đúng 1 lần → đếm lại từ 0.
  3. Không đổi sang ADMIN được bằng PIN.
- **⚠️ Lưu ý:**
  - Bộ đếm sai nằm trong **session**, không phải CSDL (đơn giản, đủ cho quán). Nếu refactor sang JWT/stateless phải chuyển bộ đếm sang chỗ khác – **đừng làm mất giới hạn này**.
  - Đổi người xong **mọi đơn sau đó** ghi người mới (6.8 bước 1).
- **Test:** `UserSwitchServiceTest` (đúng PIN, sai PIN, khoá sau 5 lần, không đổi sang ADMIN).

### 6.3. Làm mới tài khoản ở mỗi yêu cầu
- **Mục đích:** ADMIN khoá một người đang dùng → người đó phải **bị đăng xuất ngay**, không phải 12 giờ sau (kịch bản xấu 5.1). Đổi vai trò có hiệu lực ngay (5.2).
- **Cài đặt:** `SessionUserRefreshFilter` (đặt trước `AuthorizationFilter`) đọc lại `AppUser` theo id mỗi yêu cầu (trừ file tĩnh):
  - Không còn / bị khoá → huỷ phiên, xoá cookie remember-me, API trả `ACCOUNT_DISABLED (401)`, trang HTML chuyển `/login.html?disabled`.
  - Thông tin thay đổi (vai trò, tên…) → thay principal trong phiên.
- **⚠️ Lưu ý:** tốn 1 truy vấn theo khoá chính mỗi yêu cầu – chấp nhận được. Nếu refactor muốn bỏ để "tối ưu" → phải có cơ chế thay thế (ví dụ huỷ phiên chủ động khi ADMIN khoá).

### 6.4. Nhóm hàng
- **Mục đích & nguồn:** quán có 7+ nhóm hàng rất khác nhau (PV-1), đang ghi mỗi nhóm một quyển sổ (PV-5) → cần nhóm để lọc nhanh. **Nhóm do quán tự đặt**, không gắn cứng.
- **Ai:** xem – mọi vai trò nghiệp vụ; thêm / sửa / ẩn / khôi phục – **CHỦ**.
- **Quy tắc:**
  1. Tên bắt buộc, cắt khoảng trắng hai đầu; **duy nhất không phân biệt hoa thường** (collation `utf8mb4_unicode_ci`: "Gạch" = "gạch ") → `CATEGORY_NAME_TAKEN (409)`; nếu trùng với nhóm đang ẩn thì thông báo thêm "(đang bị ẩn – có thể khôi phục)".
  2. **Không cho ẩn nhóm còn sản phẩm đang kinh doanh** → `CATEGORY_IN_USE (409)`, `details.productCount`. Lý do: nhóm là trường **bắt buộc** của sản phẩm và dùng để lọc; sản phẩm "mồ côi" sẽ không lọc ra được (D23).
  3. Khôi phục: `POST /api/categories/{id}/restore`.
  4. Danh sách mặc định chỉ nhóm đang dùng; `?includeInactive=true` trả cả nhóm ẩn (đang dùng xếp trước, rồi theo tên).
- **⚠️ Lưu ý:** ẩn nhóm **cho phép** khi nhóm chỉ còn sản phẩm đã ngừng kinh doanh. Những sản phẩm đó muốn kinh doanh lại thì phải khôi phục nhóm trước (6.6 quy tắc 7).

### 6.5. Nhà phân phối (NPP)
- **Mục đích & nguồn:** khách xác nhận cần quản lý NPP (PV-15) – biết hàng lấy từ đâu, liên hệ ai.
- **Ai:** xem – mọi vai trò nghiệp vụ; thêm / sửa / ngừng / khôi phục – **CHỦ**.
- **Thông tin:** tên (bắt buộc), SĐT, địa chỉ, ghi chú (trống → lưu `null`).
- **Quy tắc:**
  1. Tên duy nhất **trong số NPP đang hợp tác** → `SUPPLIER_NAME_TAKEN (409)`. (Cho phép trùng với NPP đã ngừng, vì thực tế có thể quay lại hợp tác với tên mới/cũ.) Khôi phục mà đang có NPP khác cùng tên → cũng `SUPPLIER_NAME_TAKEN`.
  2. SĐT chỉ gồm chữ số, khoảng trắng, `+ - . ( )` (`Limits.PHONE_REGEX`).
  3. **Ngừng hợp tác được dù còn sản phẩm** (khác nhóm hàng!). `DELETE` trả `{productCount}` = số sản phẩm đang kinh doanh còn gắn NPP này, để giao diện báo "N sản phẩm vẫn giữ tên NPP này".
  4. Sản phẩm **giữ nguyên** NPP đã ngừng, vẫn bán bình thường; giao diện hiện "(ngừng hợp tác)".
  5. NPP đã ngừng **không chọn được** cho sản phẩm khác / sản phẩm mới / phiếu nhập mới → `SUPPLIER_INACTIVE (400)`.
- **⚠️ Bẫy đã từng xảy ra (D23):** form sửa sản phẩm chỉ nạp NPP đang hợp tác → ô NPP trống → bấm Lưu là **âm thầm xoá NPP** khỏi sản phẩm. Refactor frontend **PHẢI** đưa NPP hiện tại của sản phẩm (kể cả đã ngừng) vào ô chọn. Backend cho phép lưu lại đúng NPP cũ đã ngừng (`sameSupplier`).
- **Vì sao NPP khác nhóm hàng:** NPP ngừng hợp tác là chuyện thường, hàng tồn của NPP đó vẫn phải bán hết; còn nhóm hàng là trục phân loại bắt buộc.

### 6.6. Sản phẩm và trạng thái tồn
- **Mục đích & nguồn:** thay sổ tay (PV-5); thêm giá nhập + NPP (PV-15); thấy còn / hết hàng để không bắt khách chờ (PV-13, 24 – **ưu tiên số 1**, PV-14).
- **Ai:** xem / tìm – mọi vai trò nghiệp vụ (NV **vẫn thấy giá nhập** vì họ nhập hàng – D15); thêm / sửa / ngừng / kinh doanh lại – **CHỦ**.
- **Thông tin:** mã (tuỳ chọn, duy nhất), tên, nhóm (bắt buộc), NPP (tuỳ chọn), đơn vị tính (bắt buộc, ví dụ "cái", "bộ", "m²", "m"), giá bán, giá nhập, ngưỡng sắp hết, tồn đầu kỳ (chỉ khi tạo).
- **Quy tắc:**
  1. Mã trùng (kể cả với sản phẩm đã ngừng) → `PRODUCT_CODE_TAKEN (409)` nêu tên sản phẩm đang giữ mã.
  2. Giá bán, giá nhập: số nguyên ≥ 0, ≤ 10 tỷ (`Limits.MAX_MONEY`). Giá bán **được phép < giá nhập** (bán xả hàng) – frontend chỉ **hỏi lại** "bán sẽ bị lỗ, vẫn lưu?".
  3. Ngưỡng sắp hết, tồn đầu kỳ: ≥ 0, tối đa 2 số lẻ.
  4. **Tạo sản phẩm có tồn đầu kỳ > 0** → ghi sổ kho loại `OPENING` (không set thẳng `stock_qty` – INV-02).
  5. **Sửa sản phẩm KHÔNG sửa được tồn.** Muốn đổi tồn → nhập hàng hoặc kiểm kê. Đây là chủ ý: mọi thay đổi tồn phải có "lý do" trong sổ kho.
  6. Chọn nhóm / NPP đã ẩn → `CATEGORY_INACTIVE` / `SUPPLIER_INACTIVE`, **trừ khi** giữ nguyên nhóm / NPP hiện tại của sản phẩm.
  7. Ngừng kinh doanh = ẩn. Kinh doanh lại khi nhóm đang ẩn → `CATEGORY_INACTIVE` "Khôi phục nhóm hàng trước".
  8. Sản phẩm đã ngừng: không bán (`PRODUCT_INACTIVE` – 6.8), không nhập (6.12), không hiện trong bán chậm; đơn cũ, sổ kho cũ giữ nguyên.
- **Trạng thái tồn (`stockStatus`) – PHẢI giữ đúng thứ tự kiểm tra:**
  ```
  nếu tồn ≤ 0                → OUT     (Hết hàng – đỏ)
  ngược lại nếu tồn ≤ ngưỡng → LOW     (Sắp hết – vàng)
  còn lại                    → IN_STOCK(Còn hàng – xanh)
  ```
  Ví dụ: ngưỡng 5 → tồn 6: còn hàng; tồn 5: sắp hết; tồn 0 hoặc −1: hết hàng. Ngưỡng 0 → chỉ có "còn" và "hết".
- **Tìm kiếm:** theo tên **hoặc** mã, không phân biệt hoa thường, chứa chuỗi; lọc theo nhóm; mặc định chỉ sản phẩm đang kinh doanh; kết quả xếp đang kinh doanh trước rồi theo tên.
- **⚠️ Lưu ý:**
  - Đơn vị tính **cố định 1 đơn vị / sản phẩm, không quy đổi** (D07). "Gạch hộp" và "gạch m²" muốn bán cả hai thì là 2 sản phẩm.
  - Biến thể (màu, kích thước, công suất) = sản phẩm riêng (D16). **Không** tự thêm bảng biến thể.
  - Giá nhập trên sản phẩm = giá nhập **gần nhất** (6.12), **không** phải giá bình quân. Lợi nhuận gộp vì vậy là ước lượng – đã ghi trong báo cáo đồ án.

### 6.7. Lập đơn nháp (giỏ hàng)
- **Mục đích & nguồn:** đúng quy trình bán của quán (PV-8: hỏi nhu cầu → tư vấn → lấy hàng → tính tiền). Khách có thể đổi ý / bỏ đi giữa chừng → cần nháp và huỷ nháp (D18).
- **Cài đặt hiện tại:** nháp **chỉ ở trình duyệt** (biến JS + `localStorage` để F5 không mất). **Không** lưu CSDL, **không** đụng kho. "Huỷ nháp" = xoá giỏ.
- **Quy tắc trên giỏ:**
  1. Tìm sản phẩm → thêm vào giỏ → **hiện ngay tồn hiện có và trạng thái** (đây là lời giải cho tình huống PV-24). Thêm cùng sản phẩm lần nữa → cộng số lượng.
  2. Đơn giá điền sẵn = giá bán niêm yết; **được sửa** (thương lượng – PV-9). Số lượng sửa được (≤ 2 số lẻ).
  3. Số lượng vượt tồn → **cảnh báo ngay trên dòng** (chưa chặn – chặn ở bước xác nhận 6.8).
  4. Tổng tạm tính tự cập nhật; nhập giảm giá cả đơn, tên/SĐT khách, ghi chú.
  5. Ô số **không nhận chữ**; giá trị sai → tô đỏ, **không gửi** (D22). Không được "đoán" số từ chuỗi có chữ.
- **⚠️ Lưu ý:** tồn hiển thị trong giỏ là **ảnh chụp lúc tải** – người khác có thể vừa bán mất. Vì vậy kiểm tra thật nằm ở 6.8 (có khoá). Nếu sau này muốn lưu nháp vào CSDL (khách hẹn quay lại) → thêm trạng thái `DRAFT` bằng migration mới, **nháp không được trừ kho**.

### 6.8. Xác nhận đơn, thanh toán, trừ kho ⭐ (nghiệp vụ quan trọng nhất)
- **Mục đích & nguồn:** tự tính tiền (PV-14), ghi thanh toán tiền mặt/CK, cọc, nợ (PV-10, 11), trừ kho để tồn luôn đúng (PV-12, 13), không bán quá số đang có (PGNV, D09).
- **Ai:** CHỦ, NHÂN VIÊN. (ADMIN không – 403.)
- **API:** `POST /api/orders`. Dữ liệu vào: danh sách dòng `{productId, quantity, unitPrice?}` (1–200 dòng), `discountAmount?`, `paymentMethod` (`CASH`/`TRANSFER`), `paidAmount?`, `customerName?`, `customerPhone?`, `note?`, `allowNegativeStock` (mặc định false).
- **Các bước – THỨ TỰ LÀ MỘT PHẦN CỦA NGHIỆP VỤ, KHÔNG ĐẢO:**
  1. **Người bán = người đang dùng phiên** (sau đổi người PIN). Client **không** được gửi sellerId (đã bỏ 03/12). Tài khoản không gắn người bán → `NO_SELLER`.
  2. **Gộp số lượng theo sản phẩm** (cùng sản phẩm xuất hiện 2 dòng → cộng lại) để kiểm tra tồn đúng tổng.
  3. **Khoá các dòng sản phẩm** (`FOR UPDATE`, thứ tự id tăng – INV-05). Sản phẩm không tồn tại → `NOT_FOUND`.
  4. Với từng sản phẩm (sau khi khoá): đã ngừng kinh doanh → `PRODUCT_INACTIVE (400)` (dừng ngay); tồn < tổng số lượng → ghi vào danh sách thiếu.
  5. Có thiếu và **không** `allowNegativeStock` → `INSUFFICIENT_STOCK (409)`, `details` = danh sách `{productId, productName, requested, available}`. Giao diện hiện danh sách, cho chọn **sửa đơn** hoặc **vẫn bán** (gửi lại với `allowNegativeStock=true`).
     - "Vẫn bán" tồn tại vì sổ sách có thể lệch thực tế (hàng có thật trên kệ nhưng hệ thống ghi 0). Khi đó tồn được phép âm, sửa sau bằng kiểm kê (D09).
  6. Tạo đơn, mỗi dòng **chụp**: tên, đơn vị, giá niêm yết (= giá bán hiện tại), **đơn giá thật** (= `unitPrice` gửi lên nếu có, đã làm tròn; nếu không = giá niêm yết), giá nhập hiện tại; `line_total = round(đơn giá × số lượng)`.
  7. `subtotal = Σ line_total`. `subtotal > 1.000 tỷ` → `ORDER_TOO_LARGE`.
  8. `discount = round(discountAmount hoặc 0)`; `discount > subtotal` → `INVALID_DISCOUNT`. `total = subtotal − discount`.
  9. `paid = paidAmount` (làm tròn) **nếu có gửi**, **không gửi thì coi như trả đủ** (`paid = total`). `paid > total` → `INVALID_PAYMENT`. Trạng thái theo INV-09.
  10. Lưu đơn → sinh mã **`HDyyMMdd-xxxxx`** (ngày của đơn + id 5 chữ số, ví dụ `HD261205-00015`).
  11. Mỗi dòng ghi sổ kho loại `SALE`, thay đổi = **−số lượng**, tham chiếu `SALES_ORDER` + id + mã đơn.
  12. Tất cả trong **một transaction** (INV-04). Lỗi ở bất kỳ bước nào → không có gì được lưu.
- **Ví dụ số:** 2 vòi sen × 500.000 (sửa giá còn 450.000) + 3 m² gạch × 180.000; giảm 50.000; khách trả 1.000.000 tiền mặt.
  → line 1 = 900.000; line 2 = 540.000; subtotal = 1.440.000; total = 1.390.000; paid 1.000.000 → `PARTIAL`, còn nợ 390.000. Sổ kho: vòi sen −2, gạch −3. Dòng 1 lưu `list_price = 500.000`, `unit_price = 450.000`.
- **⚠️ Lưu ý / bẫy:**
  - **Không** kiểm tra tồn trước khi khoá rồi mới khoá (race condition: 2 máy cùng bán món cuối đều thấy "còn 1"). Phải **khoá rồi mới đọc tồn**.
  - **Không** tính giá theo giá do client gửi cho trường `list_price` / `cost_price` – hai trường này luôn lấy từ CSDL.
  - "Không gửi paidAmount = trả đủ" là **hành vi hợp đồng** – giao diện cũ dựa vào nó. Đừng đổi thành "không gửi = 0".
  - Giảm giá là **trên cả đơn**, không phân bổ xuống từng dòng. Báo cáo bán chạy theo doanh thu dùng `line_total` (trước giảm giá đơn) – xem 6.17.
  - Huỷ đơn **không** phải xoá đơn (INV-11).
- **Test nên có:** đủ/thiếu hàng; "vẫn bán" → tồn âm; sản phẩm ngừng; gộp 2 dòng cùng sản phẩm; giảm giá > tổng; trả > tổng; không gửi paid → PAID; tồn sau = tồn trước − số bán; số dòng sổ kho = số sản phẩm; rollback khi lỗi giữa chừng.

### 6.9. Tra cứu đơn (lịch sử đơn)
- **Mục đích & nguồn:** thay việc lật nhiều quyển sổ (PV-6); xem khách nào còn nợ (PV-11); tra "lần trước mua món X ngày nào, giá bao nhiêu" (F18 – D21).
- **Ai:** CHỦ, NHÂN VIÊN.
- **Bộ lọc** (`GET /api/orders`): `from`, `to` (mặc định hôm nay; chỉ có `from` thì `to = from`), `sellerId`, `paymentStatus`, `unpaidOnly`, `productId`.
- **Quy tắc:**
  1. `to < from` → `INVALID_RANGE`; khoảng > 366 ngày → `RANGE_TOO_LARGE`.
  2. Khoảng ngày tính **cả ngày cuối** (`order_date < to + 1 ngày`).
  3. `unpaidOnly=true` = trạng thái ≠ PAID **và** đơn chưa huỷ (đơn huỷ không còn "nợ").
  4. `productId` = đơn có **ít nhất một dòng** là sản phẩm đó; mỗi đơn chỉ hiện **1 lần** (dùng `exists`, không `join` – nếu join, đơn có 2 dòng cùng sản phẩm sẽ hiện 2 lần).
  5. Sắp xếp mới nhất trước. Chi tiết đơn: `GET /api/orders/{id}` kèm các dòng.
- **⚠️ Lưu ý:** "còn nợ" = `total − paid` tính ở hiển thị, **không** lưu cột riêng.

### 6.10. Thu nợ / thu tiền còn lại
- **Mục đích & nguồn:** khách đặt cọc / mua chịu rồi trả sau (PV-11).
- **Ai:** CHỦ, NHÂN VIÊN (NV chỉ được **tăng**).
- **API:** `PATCH /api/orders/{id}/payment {paidAmount, note?}` – `paidAmount` là **TỔNG đã trả sau lần thu này**, **không** phải số tiền thu thêm.
  - Ví dụ: đơn 1.390.000, đã trả 1.000.000, khách đưa thêm 390.000 → gửi `paidAmount = 1.390.000`.
- **Các bước:** khoá dòng đơn (INV-06) → đơn đã huỷ → `ORDER_CANCELLED` → `paid > total` → `INVALID_PAYMENT` → `paid < đã trả` mà **không phải CHỦ** → `PAYMENT_DECREASE_FORBIDDEN (403)` → cập nhật trạng thái (INV-09) → có `note` thì ghi đè ghi chú.
- **⚠️ Lưu ý:**
  - **Chỉ CHỦ được giảm** số đã trả (sửa khi ghi nhầm). NV giảm được = xoá được tiền đã thu → lỗi nghiêm trọng (kịch bản xấu 5.3).
  - Không có bảng lịch sử từng lần thu (requirements §4: "không làm sổ công nợ đầy đủ"). Thu nợ **không** đổi doanh thu (doanh thu = tổng đơn).
  - Đổi hợp đồng "tổng đã trả" sang "số thu thêm" = **đổi API** → phải sửa frontend và tài liệu; khuyến nghị **không đổi**.

### 6.11. Huỷ đơn đã hoàn thành (hoàn kho)
- **Mục đích:** khách trả hàng / lập nhầm đơn → huỷ và **hoàn lại tồn** (PGNV, D18).
- **Ai:** **chỉ CHỦ** (`POST /api/orders/{id}/cancel`).
- **Các bước:** **khoá dòng đơn** → đã huỷ → `ORDER_CANCELLED` "Đơn đã huỷ trước đó" → khoá các sản phẩm trong đơn (thứ tự id) → mỗi dòng ghi sổ kho `CANCEL_SALE`, thay đổi **+số lượng**, ghi chú "Huỷ HD…" → `status = CANCELLED`, `cancelled_at = bây giờ`.
- **⚠️ Lưu ý:**
  - Thứ tự "khoá đơn **rồi** kiểm tra đã huỷ chưa" là bắt buộc – đây là chỗ đã sửa lỗi **hoàn kho 2 lần** (kịch bản xấu 4.1).
  - Huỷ **không** đổi `paid_amount`; giao diện nhắc "Khách đã trả … – nhớ hoàn tiền". Không ghi sổ khoản hoàn tiền (hạn chế đã biết).
  - Đơn huỷ biến mất khỏi mọi báo cáo (INV-10) và khỏi "còn nợ".
  - Hoàn kho cả sản phẩm **đã ngừng kinh doanh** (không chặn) – hàng thật đã về kho.
  - Không có "huỷ một phần đơn". Trả 1 món trong đơn 3 món = huỷ cả đơn rồi lập đơn mới (hạn chế, chấp nhận).

### 6.12. Nhập hàng (phiếu nhập)
- **Mục đích & nguồn:** cộng tồn khi NPP giao hàng; cập nhật giá nhập (PV-15, PGNV, D17).
- **Ai:** CHỦ, NHÂN VIÊN.
- **API:** `POST /api/inventory/receipts {supplierId?, note?, updateCostPrice?, items:[{productId, quantity, costPrice}]}`.
- **Các bước:** khoá các sản phẩm → NPP (nếu có) phải **đang hợp tác** → `SUPPLIER_INACTIVE` → từng dòng: sản phẩm đã ngừng → `PRODUCT_INACTIVE`; `line_total = round(giá nhập × SL)` → tổng > 1.000 tỷ → `RECEIPT_TOO_LARGE` → lưu, mã **`PNyyMMdd-xxxxx`** → mỗi dòng ghi sổ kho `RECEIPT` **+SL** → nếu `updateCostPrice` (mặc định **true** khi không gửi) thì `product.cost_price = giá nhập dòng này`.
- **⚠️ Lưu ý:**
  - Giá nhập sản phẩm = giá **của lần nhập gần nhất** (ghi đè), không tính bình quân. Cùng một phiếu có 2 dòng cùng sản phẩm → dòng **sau** thắng.
  - Phiếu nhập **không huỷ được** (hạn chế đã biết – nhập sai thì CHỦ dùng kiểm kê). Muốn thêm "huỷ phiếu nhập" → loại sổ kho mới (ví dụ `CANCEL_RECEIPT`) qua migration sửa CHECK, khoá phiếu, chống huỷ 2 lần như 6.11.
  - NPP trên phiếu **không bắt buộc** trùng NPP gắn trên sản phẩm.
- **Test nên có (chưa có):** cộng tồn đúng; cập nhật / không cập nhật giá nhập; NPP ngừng; sản phẩm ngừng; tổng quá lớn.

### 6.13. Kiểm kê (điều chỉnh tồn)
- **Mục đích:** đếm thực tế rồi sửa tồn hệ thống cho khớp (PGNV, F17); cũng là cách sửa tồn âm sau "vẫn bán" và sửa phiếu nhập sai.
- **Ai:** **chỉ CHỦ** (`POST /api/inventory/adjustments {productId, actualQty, note?}`).
- **Các bước:** khoá sản phẩm → `chênh = số thực tế − tồn hệ thống` → chênh = 0 → `NO_CHANGE (400)` → ghi sổ kho `ADJUSTMENT` với thay đổi = chênh (âm hoặc dương), ghi chú mặc định "Kiểm kê".
- **⚠️ Lưu ý:** người dùng nhập **số thực tế**, không nhập số chênh. Không đổi giá nhập. Số thực tế ≥ 0.

### 6.14. Sổ kho (lịch sử biến động)
- **Mục đích:** trả lời "vì sao tồn là X?" – truy vết từng lần bán / huỷ / nhập / kiểm kê (D10). Quán chưa từng theo dõi tồn (PV-12) nên khi số lệch cần giải thích được.
- **5 loại biến động:** `OPENING` tồn đầu (tạo sản phẩm) · `SALE` bán (−) · `CANCEL_SALE` huỷ đơn (+) · `RECEIPT` nhập (+) · `ADJUSTMENT` kiểm kê (±).
- **Mỗi dòng:** sản phẩm, loại, thay đổi, **tồn sau**, tham chiếu (loại chứng từ + id), ghi chú, thời gian.
- **Quy tắc trong `StockLedger.record`:** `tồn mới = tồn cũ + thay đổi`; |tồn mới| > 1 tỷ → `STOCK_OUT_OF_RANGE`; set tồn; lưu dòng sổ. **Người gọi phải khoá sản phẩm trước** (StockLedger không tự khoá).
- **Xem:** `GET /api/inventory/movements?productId=` – 100 dòng mới nhất.
- **⚠️ Lưu ý:** thêm loại biến động mới = sửa enum `MovementType` **và** CHECK `ck_stock_movement_type` bằng migration mới (INV-17). Không bao giờ sửa / xoá dòng sổ kho cũ.

### 6.15. Cảnh báo sắp hết / hết hàng
- **Mục đích & nguồn:** khách xác nhận cần (PV-18). **Không** có cảnh báo "hàng đầy" (D17 – bỏ hẳn).
- **Quy tắc:** sản phẩm **đang kinh doanh** có `tồn ≤ ngưỡng` (bao gồm hết hàng), xếp tồn tăng dần rồi theo tên (`GET /api/inventory/low-stock`).
- **⚠️ Lưu ý:** ngưỡng 0 → chỉ cảnh báo khi hết (tồn ≤ 0). Định nghĩa này phải **khớp** `stockStatus` (6.6) – sửa một chỗ phải sửa cả hai.

### 6.16. Báo cáo doanh thu ngày / tuần / tháng
- **Mục đích & nguồn:** PV-16, 17. **Chỉ CHỦ** (PV-20).
- **API:** `GET /api/reports/revenue?from=&to=&groupBy=DAY|WEEK|MONTH`.
- **Cách tính:** lấy doanh thu **theo ngày** từ đơn `COMPLETED` (`SUM(total_amount)`, `COUNT(*)`) trong `[from, to]` → gộp theo kỳ:
  - DAY: mỗi ngày; WEEK: tuần bắt đầu **thứ Hai** (nhãn "Tuần dd/MM – dd/MM"); MONTH: ngày 1 của tháng (nhãn "Tháng MM/yyyy").
  - Chỉ trả kỳ **có** đơn (không chèn dòng 0). Có tổng số đơn, tổng doanh thu.
- `to < from` → `INVALID_RANGE`.
- **⚠️ Lưu ý:** tuần cắt theo **thứ Hai** kể cả khi `from` không phải thứ Hai → tuần đầu/cuối có thể là tuần không đủ 7 ngày (đúng, vì chỉ đếm trong khoảng). Doanh thu = tổng đơn sau giảm giá, **gồm cả phần khách còn nợ**.

### 6.17. Hàng bán chạy
- **Mục đích & nguồn:** PV-17. Chỉ CHỦ.
- **API:** `GET /api/reports/best-sellers?from=&to=&limit=&rankBy=QUANTITY|REVENUE` (limit 1–100 → ngoài khoảng `INVALID_LIMIT`).
- **Cách tính:** gộp dòng đơn của đơn `COMPLETED` theo sản phẩm: tổng số lượng, tổng `line_total`, số đơn (đếm khác nhau). Xếp theo số lượng (rồi doanh thu) hoặc theo doanh thu (rồi số lượng). Tên / đơn vị lấy từ **bản chụp** trong dòng đơn (INV-07). Có cột hạng 1, 2, 3…
- **⚠️ Lưu ý:** doanh thu ở đây là **trước giảm giá cả đơn** (tổng `line_total`), nên tổng cột này có thể **lớn hơn** báo cáo doanh thu 6.16. Đây là hành vi hiện tại – nếu đổi phải ghi quyết định và giải thích trong báo cáo đồ án. Sản phẩm đã ngừng vẫn có thể xuất hiện (lịch sử thật).

### 6.18. Hàng bán chậm
- **Mục đích & nguồn:** PV-18. Tiêu chí "không bán trong **30 ngày**" do SV đề xuất, SV đồng ý (F14). Cấu hình `app.report.slow-moving-days`, ghi đè bằng `?days=`.
- **API:** `GET /api/reports/slow-moving?days=` (days < 1 → `INVALID_DAYS`).
- **Cách tính:**
  1. Lấy sản phẩm **đang kinh doanh và còn tồn > 0** (hết hàng thì không "đọng vốn").
  2. Ngày bán cuối = `MAX(order_date)` trong đơn `COMPLETED` (tất cả thời gian).
  3. Là "bán chậm" nếu **chưa bao giờ bán** hoặc ngày bán cuối **không sau** `bây giờ − N ngày`.
  4. Giá trị tồn = `round(tồn × giá nhập hiện tại)`; có tổng giá trị đọng vốn.
  5. Sắp xếp: **chưa bán bao giờ lên đầu**, rồi số ngày chưa bán giảm dần, rồi giá trị tồn giảm dần.
- **⚠️ Lưu ý:** dùng **thời điểm hiện tại** (giờ VN). Test truyền `now` cố định (`slowMoving(days, now)`) – giữ hàm này khi refactor để test được.

### 6.19. Lợi nhuận gộp
- **Mục đích & nguồn:** PGNV / SV giới thiệu (F15, D06) – quán chưa từng tính lợi nhuận (PV-16). Chỉ CHỦ.
- **API:** `GET /api/reports/gross-profit?from=&to=&groupBy=`.
- **Cách tính theo kỳ:** doanh thu = Σ `total_amount` (đơn COMPLETED, như 6.16); giá vốn = Σ `cost_price × quantity` của **dòng đơn** (giá nhập **chụp lúc bán**); lợi nhuận = doanh thu − giá vốn; tỷ suất = lợi nhuận / doanh thu × 100, làm tròn 1 chữ số (doanh thu 0 → 0).
- **⚠️ Lưu ý:** doanh thu đã trừ giảm giá, giá vốn thì không có giảm giá → đúng nghĩa lợi nhuận gộp. Giá vốn làm tròn từng ngày. Vì giá nhập là "gần nhất" (6.12) nên đây là **ước lượng** – nói rõ khi bảo vệ.

### 6.20. Xuất sổ doanh thu Excel mẫu S1a-HKD
- **Mục đích & nguồn:** kê khai thuế hộ kinh doanh < 1 tỷ (PV-22), khách xác nhận **Excel** (PV-23, **không** PDF). Mẫu S1a-HKD theo TT 152/2025/TT-BTC (D05, D20).
- **API:** `GET /api/reports/revenue/export?from=&to=` → file `.xlsx`. Chỉ CHỦ.
- **Nội dung:** phần đầu (tên hộ, địa chỉ, MST – từ cấu hình `app.shop.*` / `APP_SHOP_*`; trống → dòng chấm để ghi tay), tên sổ, kỳ, đơn vị tính; bảng 3 cột Ngày tháng / Diễn giải / Số tiền; **mỗi ngày có bán 1 dòng** "Bán hàng hóa ngày dd/MM/yyyy (N đơn)"; dòng Tổng cộng; ngày lập + chữ ký.
- **⚠️ Lưu ý:** số liệu **PHẢI** lấy từ cùng hàm doanh thu theo ngày (6.16) để Excel luôn khớp màn hình. Ô ngày là kiểu ngày, ô tiền là số `#,##0` (không phải chuỗi). Mẫu khác → chỉ sửa `ExcelExportService`.

### 6.21. Xử lý lỗi và nhật ký lỗi
- **Mục đích:** người dùng lớn tuổi phải hiểu thông báo (N01); lỗi bất ngờ không được "im lặng" (kịch bản xấu nhóm 3); quản trị viên tra được lỗi theo mã (D22).
- **Quy tắc:**
  1. Lỗi nghiệp vụ: code nghiệp vụ ném `ApiException(status, CODE, "câu tiếng Việt", details?)` – **không** tự bắt rồi trả 500 trong controller.
  2. `GlobalExceptionHandler` đổi mọi loại lỗi thành `{code, message, details}` – bảng đầy đủ ở `frontendInstruction.md` §3.2. Tên trường kỹ thuật đổi sang tiếng Việt qua `FieldLabels` ("items[0].quantity" → "Dòng 1 – Số lượng").
  3. Lỗi bất ngờ → `INTERNAL_ERROR (500)`, message chứa mã `E-XXXXXX`, `details.errorCode`; ghi bảng `error_log` bằng **transaction riêng** (`REQUIRES_NEW`) để không bị rollback cùng nghiệp vụ; ghi thất bại thì vẫn trả mã và ghi file log. Client ngắt kết nối giữa chừng → bỏ qua, không ghi.
  4. ADMIN: `GET /api/admin/errors?unresolvedOnly=`, `GET /api/admin/errors/{id}` (kèm stack trace), `POST /api/admin/errors/{id}/resolve {resolved}`.
- **⚠️ Lưu ý:** mã `E-XXXXXX` dùng bộ ký tự **không có ký tự dễ nhầm** (0/O, 1/I/L) vì người dùng đọc qua điện thoại. Giữ khi refactor.

### 6.22. Giới hạn giá trị đầu vào (áp dụng cho mọi nghiệp vụ trên)
| Loại | Giới hạn | Nơi định nghĩa | Lý do |
|---|---|---|---|
| Tiền (giá, giảm giá, đã trả, đơn giá) | Số nguyên, 0 … 10.000.000.000 | `Limits.MAX_MONEY`, `@Digits(11,0)` | Quán nhỏ; chặn gõ thừa số 0; vừa `DECIMAL(15,0)` |
| Số lượng | > 0 (dòng đơn / phiếu), ≤ 1.000.000, ≤ 2 số lẻ | `Limits.MAX_QTY`, `@Digits(7,2)` | Gạch m², ống mét; khớp `DECIMAL(12,2)`, không để CSDL tự làm tròn |
| Tổng một đơn / phiếu | ≤ 1.000 tỷ | `Limits.MAX_DOCUMENT_TOTAL` | Phát hiện nhập nhầm |
| Tồn | |tồn| ≤ 1 tỷ | `Limits.MAX_STOCK` | Vừa cột, phát hiện nhập nhầm |
| Số dòng một đơn | ≤ 200 | `@Size(max=200)` | Chống request khổng lồ |
| Khoảng tra cứu đơn | ≤ 366 ngày | `Limits.MAX_SEARCH_DAYS` | Hiệu năng |
| SĐT | chữ số, khoảng trắng, `+ - . ( )` | `Limits.PHONE_REGEX` | |

Kiểm tra ở **cả hai phía** (frontend để báo sớm, backend để không tin client). Thêm trường số mới → dùng lại hằng số trong `Limits`, thêm nhãn vào `FieldLabels`.

---

## 7. Ma trận phân quyền

| Chức năng | ADMIN | CHỦ | NHÂN VIÊN | Chặn ở đâu |
|---|:-:|:-:|:-:|---|
| Quản lý tài khoản, nhật ký lỗi | ✅ | ❌ | ❌ | `/api/admin/**` |
| Xem sản phẩm / nhóm / NPP / tồn / cảnh báo | ❌ | ✅ | ✅ | `/api/**` OWNER, STAFF |
| Thêm / sửa / ẩn / khôi phục sản phẩm, nhóm, NPP | ❌ | ✅ | ❌ | POST/PUT/DELETE catalog → OWNER |
| Lập & xác nhận đơn | ❌ | ✅ | ✅ | |
| Tra cứu đơn | ❌ | ✅ | ✅ | |
| Thu nợ – tăng số đã trả | ❌ | ✅ | ✅ | |
| Thu nợ – **giảm** số đã trả | ❌ | ✅ | ❌ | trong `OrderService` (`canDecrease`) |
| Huỷ đơn đã hoàn thành | ❌ | ✅ | ❌ | `POST /api/orders/*/cancel` → OWNER |
| Nhập hàng | ❌ | ✅ | ✅ | |
| Kiểm kê | ❌ | ✅ | ❌ | `POST /api/inventory/adjustments` → OWNER |
| Báo cáo, xuất Excel | ❌ | ✅ | ❌ | `/api/reports/**` → OWNER |
| Đổi người bằng PIN, đổi mật khẩu / PIN của mình | – (không PIN) | ✅ | ✅ | `/api/session/**`, `/api/me/**` |

**⚠️ Thứ tự các dòng `requestMatchers` trong `SecurityConfig` có ý nghĩa** (luật cụ thể đứng trước luật chung `/api/**`). Refactor đảo thứ tự = có thể mở quyền cho NV.

---

## 8. Hợp đồng API phải giữ nguyên

- Danh sách endpoint, JSON mẫu, mã lỗi: **`docs/frontendInstruction.md` mục 3–4 và 8** là hợp đồng. Frontend hiện tại phụ thuộc vào đúng tên trường, mã lỗi và các hành vi mặc định sau:
  - `paidAmount` không gửi = trả đủ (6.8); `paidAmount` khi thu nợ = **tổng** đã trả (6.10).
  - Lỗi `INSUFFICIENT_STOCK` có `details` là danh sách thiếu hàng; gửi lại với `allowNegativeStock=true` để "vẫn bán".
  - `DELETE /api/suppliers/{id}` trả `{productCount}`.
  - Ngày giờ dạng ISO không múi giờ (`2026-12-05T20:15:03`), hiểu là giờ VN; tiền là số (không phải chuỗi).
  - 401 `ACCOUNT_DISABLED` → frontend chuyển trang đăng nhập.
- Đổi hợp đồng là được, nhưng **phải**: sửa frontend cùng lúc, cập nhật `frontendInstruction.md`, ghi quyết định.

---

## 9. Hướng dẫn refactor

### 9.1. Nguyên tắc
1. **Hành vi trước, cấu trúc sau.** Viết / bổ sung test chụp hành vi (mục 3 cột "Test hiện có" – những chỗ ghi "chưa có" là ưu tiên) **trước** khi đụng code.
2. **Từng bước nhỏ, luôn chạy được** (AGENTS luật 8). Mỗi bước: build + test xanh + commit.
3. **Không sửa migration cũ** (INV-17). Đổi schema = migration mới; nhớ profile demo có V9xx nên cần `out-of-order: true` ở `application-demo.yml` (đã bật).
4. **Giữ ranh giới module** (mục 2.3). Nếu tách thành nhiều Maven module / microservice: đọc lại D13 – **lưu đơn + trừ kho phải cùng transaction**, nên `sales` và kho lõi phải ở cùng một service/CSDL.
5. **Giữ comment tiếng Việt chi tiết** theo AGENTS luật 9 (phong cách B + C). Code refactor xong mà mất comment = chưa xong.
6. **Mọi thay đổi tồn đi qua một cửa** (`StockLedger`); **mọi thay đổi trạng thái thanh toán đi qua một cửa** (`applyPayment`). Đừng "tiện tay" set trực tiếp.

### 9.2. Thứ tự đề xuất (rủi ro thấp → cao)
1. `common`, `errorlog`, DTO, đổi tên biến / tách hàm nhỏ – rủi ro thấp.
2. `report` (chỉ đọc) – có test tốt (`ReportServiceTest`, `ExcelExportServiceTest`).
3. `catalog` – có `CatalogRulesTest`; nhớ bẫy NPP (6.5) ở cả frontend.
4. `auth` – cẩn thận `SecurityConfig` (thứ tự luật), filter làm mới tài khoản, bộ đếm PIN trong session.
5. `inventory` – **viết test trước** (6.12, 6.13 chưa có test).
6. `sales` – cuối cùng, cẩn thận nhất (6.8, 6.10, 6.11): khoá, thứ tự bước, transaction.
7. Frontend – có thể làm song song bất kỳ lúc nào **nếu không đổi API**; giữ đủ mục 8 của `frontendInstruction.md`.

### 9.3. Những chỗ "trông thừa" nhưng KHÔNG được bỏ
| Chỗ | Trông như | Thật ra để |
|---|---|---|
| Khoá sản phẩm theo thứ tự id | phức tạp thừa | chống deadlock khi 2 đơn chứa cùng 2 sản phẩm theo thứ tự khác nhau |
| Gộp số lượng theo sản phẩm trước khi kiểm tồn | thừa | đơn có 2 dòng cùng sản phẩm (2 giá khác nhau) phải kiểm **tổng** |
| `findByIdForUpdate` khi huỷ / thu nợ | `findById` là đủ | chống huỷ 2 lần (hoàn kho đôi), chống ghi đè tiền |
| Dòng đơn lưu lại tên, giá, giá nhập | trùng dữ liệu với `product` | báo cáo kỳ cũ không đổi khi sửa sản phẩm (D11) |
| Sổ kho có cả `stock_after` | tính lại được | xem nhanh lịch sử, phát hiện lệch (INV-03) |
| `sameSupplier` / `sameCategory` trong `apply()` | rắc rối | cho sửa sản phẩm đang gắn NPP/nhóm đã ẩn mà không mất liên kết |
| `REQUIRES_NEW` khi ghi `error_log` | thừa | nếu dùng chung transaction, lỗi rollback sẽ xoá luôn nhật ký lỗi |
| `SessionUserRefreshFilter` | tốn 1 truy vấn | khoá tài khoản có hiệu lực ngay |
| `TimeZone.setDefault("Asia/Ho_Chi_Minh")` | đã có trong yml | máy chủ cloud để UTC → đơn 6h sáng vào ngày hôm trước |
| `Money.round` ở mọi chỗ nhận tiền | thừa vì đã `@Digits` | gọi nội bộ / test có thể truyền số lẻ |
| `Limits` + `@Digits` + kiểm tra frontend | 3 lớp trùng | frontend để báo sớm, backend để không tin client, CSDL CHECK là lớp cuối |

### 9.4. Điểm có thể cải thiện khi refactor (không bắt buộc, ghi quyết định nếu làm)
- `OrderService` dùng thẳng `SellerRepository` (ngoại lệ D13) → có thể chuyển qua `SellerService`.
- `ReportService.checkRange` chưa giới hạn độ dài khoảng như tra cứu đơn → có thể thêm (ví dụ 3 năm).
- Logic `stockStatus` (6.6) và `findLowStock` (6.15) là 2 chỗ định nghĩa "sắp hết" → gom về một chỗ.
- Báo cáo bán chạy theo doanh thu dùng giá trước giảm giá đơn (6.17) → có thể phân bổ giảm giá, nhưng phải ghi rõ.
- Chưa có test cho nhập hàng, kiểm kê, cảnh báo sắp hết, huỷ đơn (ở mức service) → nên viết.
- Kiểm tra tiền / số lượng ở frontend lặp lại ở nhiều file → đã gom vào `Ui.checkMoney / checkQty`; framework mới nên giữ 1 hàm dùng chung.

### 9.5. Checklist trước khi merge
- [ ] `.\mvnw.cmd test` xanh, số test **không giảm**.
- [ ] Chạy demo, thử tay mục 11.
- [ ] INV-03 (SQL kiểm tra sổ kho) trả rỗng trên CSDL demo sau khi bán / huỷ / nhập / kiểm kê thử.
- [ ] Không còn `double`/`float` cho tiền; `setStockQty` chỉ trong `StockLedger`.
- [ ] Đăng nhập bằng `nhanvien` gọi API báo cáo / huỷ đơn / kiểm kê / sửa sản phẩm → 403.
- [ ] Không sửa file migration cũ.
- [ ] Comment tiếng Việt đầy đủ; cập nhật `PLAN.md`, `decisions.md`, `frontendInstruction.md` nếu có đổi.

---

## 10. Những thứ KHÔNG được tự ý thêm vào

Khách đã bỏ Sapo vì "nhiều chức năng, phức tạp" (PV-19). Các mục sau **khách chưa xác nhận** (PV phần IX, requirements §5) – **không làm** trừ khi khách yêu cầu và đã ghi quyết định:
- Số sê-ri, thời hạn bảo hành (PV-15 ghi chú).
- Xuất PDF (PV-23 chỉ Excel).
- Báo cáo doanh thu theo người bán / theo nhóm hàng (PV-18 ghi chú) – lưu ý: bảo mật doanh thu là lý do chính.
- Biến thể sản phẩm (D16), quy đổi đơn vị (D07), cảnh báo hàng đầy (D17).
- Đăng ký tài khoản, OTP SMS (D15), đồng bộ offline 2 chiều (D03).
- Lưu đơn nháp vào CSDL (D18).
- Sổ công nợ đầy đủ theo khách hàng, quản lý khách hàng (requirements §4).
- Phân quyền chi tiết hơn 3 vai trò (PV-20 chưa mô tả chi tiết).

---

## 11. Bộ kiểm thử hồi quy tối thiểu

Chạy trên profile demo (`.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"`), tài khoản `me/me123` (CHỦ), `nhanvien` (NV), `admin` – mật khẩu / PIN xem `scripts/gen_demo_users.py`.

| # | Kịch bản | Kết quả đúng | Quy tắc |
|---|---|---|---|
| R1 | Bán 2 món, trả đủ tiền mặt | Đơn PAID; tồn mỗi món giảm đúng; sổ kho 2 dòng SALE | 6.8, INV-03 |
| R2 | Bán vượt tồn | Báo thiếu hàng kèm danh sách; chọn "vẫn bán" → tồn âm | 6.8 b5 |
| R3 | Sửa đơn giá 1 dòng + giảm giá cả đơn, trả một phần | PARTIAL; `list_price` ≠ `unit_price`; còn nợ = total − paid | 6.8 b6–9 |
| R4 | Thu nợ đủ | PAID; doanh thu không đổi | 6.10, INV-10 |
| R5 | NV thu nợ với số nhỏ hơn số đã trả | 403 `PAYMENT_DECREASE_FORBIDDEN` | 6.10 |
| R6 | CHỦ huỷ đơn; bấm huỷ lần 2 (2 tab) | Tồn hoàn đúng **1 lần**; lần 2 báo đã huỷ; đơn biến mất khỏi doanh thu | 6.11, INV-06 |
| R7 | Nhập hàng 10 cái giá mới | Tồn +10; giá nhập sản phẩm = giá mới; sổ kho RECEIPT | 6.12 |
| R8 | Kiểm kê số thực tế khác hệ thống | Tồn = số thực tế; sổ kho ADJUSTMENT = chênh | 6.13 |
| R9 | Ngừng NPP đang có sản phẩm, rồi sửa giá sản phẩm đó | Sản phẩm vẫn giữ NPP "(ngừng hợp tác)" | 6.5 |
| R10 | Ẩn nhóm còn sản phẩm | Bị chặn, báo số sản phẩm | 6.4 |
| R11 | Sửa giá bán sản phẩm sau khi đã bán | Báo cáo kỳ cũ không đổi | INV-07 |
| R12 | NV gọi `/api/reports/revenue` | 403 | 7 |
| R13 | ADMIN khoá NV đang đăng nhập | NV bị đăng xuất ở thao tác tiếp theo | 6.3 |
| R14 | Đổi người: sai PIN 5 lần | Khoá đổi người 5 phút | 6.2 |
| R15 | Xuất Excel tháng | Mỗi ngày có bán 1 dòng; tổng = báo cáo doanh thu tháng đó | 6.20 |
| R16 | SQL INV-03 | Rỗng | INV-03 |

Kịch bản xấu đầy đủ (~45 trường hợp): `docs/review/kich-ban-xau.md`.

---

## 12. Câu hỏi còn mở với khách hàng

Không tự trả lời các câu này trong code; hỏi quán khi dùng thử (PV phần IX):
1. Gạch bán theo viên, hộp hay m²? Có cần quy đổi đơn vị không? (D07)
2. Có cần gom các biến thể (màu / kích thước) thành một mẫu không? (D16)
3. Vai trò CHỦ cho cả 3 người có đúng không? Ai được xem doanh thu? (D15, PV-20)
4. Mẫu Excel kê khai thực tế quán dùng có giống S1a-HKD không? (D20, PV-22)
5. Tiêu chí "bán chậm" 30 ngày có hợp lý không? (F14)
6. Có cần theo dõi lịch sử từng lần thu nợ / hoàn tiền khi huỷ đơn không?
7. Có cần huỷ phiếu nhập không, hay kiểm kê là đủ?
8. Triển khai cloud hay máy tại quán? Sao lưu thế nào? (D02, D03 – SV đề xuất, chưa xác nhận)
