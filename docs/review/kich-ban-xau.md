# Rà soát "kịch bản xấu" (worst case) – 05/12/2026

> Bối cảnh: tester (đồng nghiệp) thử hệ thống – luồng bình thường (happy case) chạy tốt nhưng các trường hợp xấu
> xử lý kém. File này liệt kê **toàn bộ kịch bản đã rà soát**, **lỗi tìm thấy** và **cách xử lý hiện tại**,
> để: (1) tester kiểm lại theo đúng danh sách; (2) dùng làm bảng test case cho Chương Kiểm thử.
> Quyết định thiết kế liên quan: `docs/decisions.md` **D22** (xử lý lỗi tập trung, kiểm tra dữ liệu) và **D23** (quy tắc "xoá" danh mục).
>
> Cột **Kết quả mong đợi** là hành vi SAU khi sửa. Cột **Trước khi sửa** ghi lỗi cũ để đối chiếu.
> Mức: 🔴 sai dữ liệu / mất tiền · 🟠 người dùng bị kẹt / báo lỗi khó hiểu · 🟡 trải nghiệm.

## 1. Xoá (ẩn) dữ liệu đang được dùng

| # | Kịch bản | Trước khi sửa | Kết quả mong đợi | Mức |
|---|---|---|---|---|
| 1.1 | Ẩn **nhà phân phối** đang gắn với sản phẩm | Cho ẩn; sau đó **sửa sản phẩm** đó thì ô NPP trống → bấm Lưu là **âm thầm xoá NPP khỏi sản phẩm** | Cho ẩn ("ngừng hợp tác"). Sản phẩm **vẫn giữ tên NPP** (hiện "(ngừng hợp tác)"), vẫn bán bình thường. Sửa sản phẩm: ô NPP vẫn hiện NPP cũ → lưu không mất. Thông báo "N sản phẩm vẫn giữ tên NPP này" | 🔴 |
| 1.2 | Chọn NPP đã ngừng hợp tác cho **sản phẩm mới** / sản phẩm khác (gọi API trực tiếp) | Được | Lỗi `SUPPLIER_INACTIVE` "Nhà phân phối … đã ngừng hợp tác, không chọn được" | 🟠 |
| 1.3 | Lập **phiếu nhập** với NPP đã ngừng hợp tác | Được | Lỗi `SUPPLIER_INACTIVE` | 🟠 |
| 1.4 | Ẩn **nhóm hàng** còn sản phẩm đang kinh doanh | Cho ẩn → sản phẩm nằm trong nhóm "vô hình", không lọc được; sửa sản phẩm thì ô nhóm trống → không lưu được | **Chặn**: `CATEGORY_IN_USE` "Nhóm … còn N sản phẩm đang kinh doanh. Hãy chuyển sang nhóm khác hoặc ngừng kinh doanh chúng trước." | 🟠 |
| 1.5 | **Ngừng kinh doanh** sản phẩm đang nằm trong **giỏ hàng chưa xác nhận** (máy khác) | Báo "Sản phẩm không tồn tại: 12" (khó hiểu) | `PRODUCT_INACTIVE` "Sản phẩm "…" đã ngừng kinh doanh. Bỏ khỏi đơn rồi xác nhận lại."; danh sách hàng tự tải lại | 🟠 |
| 1.6 | Nhập hàng cho sản phẩm đã ngừng kinh doanh | Được | `PRODUCT_INACTIVE` "…không nhập hàng được. Kinh doanh lại sản phẩm trước nếu cần." | 🟡 |
| 1.7 | **Lỡ ẩn nhầm** sản phẩm / nhóm / NPP | **Không có cách khôi phục** | Trang Sản phẩm (CHỦ): công tắc "Hiện cả mục đã ẩn" → nút **Khôi phục / Kinh doanh lại** | 🟠 |
| 1.8 | Kinh doanh lại sản phẩm mà nhóm của nó đang bị ẩn | – | `CATEGORY_INACTIVE` "…Khôi phục nhóm hàng trước." | 🟡 |
| 1.9 | Đơn cũ / sổ kho cũ của sản phẩm, NPP đã ẩn | – | Giữ nguyên (không xoá thật bao giờ); đơn chụp sẵn tên + giá lúc bán (D11) | – |
| 1.10 | Khoá tài khoản nhân viên đã nghỉ | Đơn cũ vẫn giữ tên người bán (D15) | Như cũ + phiên đang mở bị đăng xuất ngay (xem 5.1) | – |

## 2. Nhập sai kiểu dữ liệu

| # | Kịch bản | Trước khi sửa | Kết quả mong đợi | Mức |
|---|---|---|---|---|
| 2.1 | Gõ **chữ** vào ô tiền ("abc", "1tr5", "15k") | Frontend **âm thầm bỏ chữ**: "abc" → 0 đ, "1tr5" → 15 đ; lưu giá bán 0 đ không báo gì | Ô tiền **không gõ được chữ**; dán vào cũng bị lọc. Nếu vẫn lọt: ô đỏ + "Giá bán: chỉ được nhập chữ số (ví dụ 1500000 hoặc 1.500.000), không có số lẻ." | 🔴 |
| 2.2 | Ô "Tiền khách trả" gõ chữ | "abc" → 0 → đơn thành **"Nợ toàn bộ"** | Báo lỗi dưới ô, không gửi đơn | 🔴 |
| 2.3 | Ô đơn giá trong giỏ gõ "1.5" | Thành **15 đ** | Lỗi "Đơn giá: … không có số lẻ" | 🔴 |
| 2.4 | Số lượng có **3 chữ số lẻ** (0,125 m²) | CSDL tự làm tròn 0,13 → **sổ kho lệch với thành tiền** | Lỗi "Số lượng: … tối đa 2 chữ số sau dấu phẩy" (frontend + backend `@Digits`) | 🔴 |
| 2.5 | Số **quá lớn** (giá 99.999.999.999, số lượng 10.000.000) | Tràn cột CSDL → báo **"Dữ liệu bị trùng"** (sai) | Lỗi rõ: "không được lớn hơn 10 tỷ đồng" / "không được lớn hơn 1.000.000" | 🟠 |
| 2.6 | Tổng đơn / phiếu nhập quá lớn (gõ thừa vài số 0) | Tràn cột | `ORDER_TOO_LARGE` / `RECEIPT_TOO_LARGE` kèm số tiền để kiểm tra lại | 🟠 |
| 2.7 | Số âm, số 0 ở số lượng | Backend chặn nhưng báo tiếng Anh "must be greater than 0" | "Dòng 1 – Số lượng: phải lớn hơn 0" | 🟡 |
| 2.8 | Gọi API với JSON sai kiểu (`"quantity":"ba"`) | Spring trả lỗi mặc định, frontend hiện "Lỗi 400" | `INVALID_FORMAT` "Dòng 1 – Số lượng: phải là số (giá trị nhận được: "ba")" | 🟠 |
| 2.9 | Giá trị lạ cho danh sách cố định (`"paymentMethod":"BITCOIN"`) | "Lỗi 400" | "Hình thức thanh toán: giá trị không hợp lệ (chỉ nhận: CASH, TRANSFER)" | 🟡 |
| 2.10 | Tham số URL sai (`/api/orders?from=2026-13-01`, `/api/products/abc`) | Lỗi 500 hoặc 400 khó hiểu | `INVALID_PARAM` "Từ ngày: giá trị "2026-13-01" không hợp lệ (định dạng ngày: YYYY-MM-DD)" | 🟡 |
| 2.11 | Danh sách hàng chứa phần tử rỗng (`"items":[null]`) | **Lỗi 500 (NullPointerException)** | `VALIDATION_ERROR` "Dòng 1: không được để trống" | 🟠 |
| 2.12 | Số điện thoại có chữ ("09xx abc") | Được lưu | Ô SĐT chỉ gõ được chữ số, + - . ( ) khoảng trắng; backend kiểm tra `@Pattern` | 🟡 |
| 2.13 | Trùng tên nhóm hàng (khác hoa thường: "Gạch" / "gạch ") | Báo chung "Dữ liệu bị trùng" | `CATEGORY_NAME_TAKEN` "Đã có nhóm hàng tên "Gạch"" (+ "(đang bị ẩn – có thể khôi phục)" nếu nhóm đó đã ẩn) | 🟡 |
| 2.14 | Trùng mã sản phẩm | Báo chung | `PRODUCT_CODE_TAKEN` "Mã "SP001" đã dùng cho sản phẩm "…"" | 🟡 |
| 2.15 | Hai NPP đang hợp tác trùng tên | Được → dễ chọn nhầm | `SUPPLIER_NAME_TAKEN` | 🟡 |
| 2.16 | Giá bán < giá nhập | Không cảnh báo | Hỏi lại "Giá bán thấp hơn giá nhập – bán sẽ bị lỗ. Vẫn lưu?" (vẫn cho lưu – bán xả hàng) | 🟡 |
| 2.17 | Tra lịch sử đơn khoảng ngày ngược / quá dài | Ngược: trả rỗng không báo; dài: tải rất nhiều | `INVALID_RANGE` / `RANGE_TOO_LARGE` (tối đa 366 ngày) | 🟡 |

## 3. Lỗi chưa bắt được – ứng dụng có "sập" không?

| # | Kịch bản | Trước khi sửa | Kết quả mong đợi | Mức |
|---|---|---|---|---|
| 3.1 | Lỗi lập trình bất ngờ (NullPointerException…) trong một API | Không sập (Spring vẫn chạy) nhưng người dùng thấy **"Lỗi 500"**, không ai biết lỗi gì, **không được ghi lại** | Chỉ yêu cầu đó thất bại; transaction **rollback** (không lưu dở). Người dùng thấy: "Đã xảy ra lỗi hệ thống (mã **E-7K3M9Q**). Lỗi đã được ghi lại cho quản trị viên…". Lỗi lưu vào bảng `error_log` kèm người dùng, chức năng, vết lỗi | 🔴 |
| 3.2 | Quản trị viên cần biết có lỗi | Không có | Trang **Quản trị → Nhật ký lỗi hệ thống**: danh sách lỗi (số lỗi chưa xử lý), xem vết lỗi, sao chép, bấm "Đã xử lý" | 🟠 |
| 3.3 | Mất kết nối CSDL lúc ghi nhật ký lỗi | – | Vẫn trả mã lỗi cho người dùng; ghi ra file log của ứng dụng | 🟡 |
| 3.4 | Không trả chi tiết kỹ thuật cho người dùng | Có thể lộ câu SQL / tên class | Chỉ trả câu thông báo + mã; chi tiết chỉ quản trị viên xem | 🟠 |
| 3.5 | **Mất mạng** / máy chủ tắt khi đang bấm Lưu | "Failed to fetch" (tiếng Anh) | "Không kết nối được máy chủ. Kiểm tra mạng… rồi thử lại." | 🟠 |
| 3.6 | Máy chủ trả lỗi không phải JSON (502 khi đang khởi động lại) | "Lỗi 502" | "Máy chủ đang gặp sự cố (lỗi 502). Vui lòng thử lại sau ít phút." | 🟡 |
| 3.7 | Lỗi JS không có try/catch (promise bị từ chối) | Nút "không phản hồi", không báo gì | Hiện thông báo lỗi (`unhandledrejection` trong `ui.js`) | 🟡 |
| 3.8 | Gọi sai method / sai đường dẫn API | Lỗi mặc định / có thể ghi nhầm thành lỗi 500 | 405 `METHOD_NOT_ALLOWED`, 404 `NOT_FOUND` – không ghi vào nhật ký lỗi | 🟡 |
| 3.9 | Trình duyệt đóng tab giữa chừng | Có thể bị ghi nhầm là lỗi hệ thống | Bỏ qua, không ghi nhật ký | 🟡 |

## 4. Thao tác đồng thời / bấm 2 lần

| # | Kịch bản | Trước khi sửa | Kết quả mong đợi | Mức |
|---|---|---|---|---|
| 4.1 | **Huỷ đơn** 2 lần liên tiếp / 2 máy cùng huỷ | Cả hai cùng đọc "đã hoàn thành" → **hoàn kho 2 lần** | Dòng đơn bị **khoá** khi huỷ: yêu cầu thứ hai chờ, rồi thấy "đã huỷ" → `ORDER_CANCELLED` | 🔴 |
| 4.2 | Hai máy cùng **thu nợ** một đơn | Ghi đè lẫn nhau | Khoá dòng đơn: chạy lần lượt; máy sau báo lỗi / tải lại số mới | 🔴 |
| 4.3 | Hai máy cùng bán món cuối cùng | (đã xử lý từ trước – khoá sản phẩm D09) | Máy sau thấy "không đủ hàng" | – |
| 4.4 | Bấm "Xác nhận đơn" / "Lưu phiếu nhập" 2 lần | (đã có) nút bị khoá khi đang gửi | – | – |
| 4.5 | Khoá chờ quá lâu / deadlock | Lỗi 500 | `CONCURRENT_UPDATE` "Dữ liệu vừa được người khác thay đổi. Tải lại trang rồi thử lại." | 🟡 |

## 5. Tài khoản, quyền, tiền

| # | Kịch bản | Trước khi sửa | Kết quả mong đợi | Mức |
|---|---|---|---|---|
| 5.1 | ADMIN **khoá** tài khoản nhân viên đang dùng | Nhân viên **vẫn dùng tiếp tới 12 giờ** (phiên cũ) | Yêu cầu tiếp theo: bị đăng xuất ngay, cookie "ghi nhớ" bị xoá, trang đăng nhập báo "Tài khoản của bạn vừa bị khoá" | 🔴 |
| 5.2 | ADMIN **đổi vai trò** (STAFF → OWNER hoặc ngược lại) | Phải đăng nhập lại mới có hiệu lực | Có hiệu lực ngay ở yêu cầu tiếp theo | 🟠 |
| 5.3 | Nhân viên **giảm số tiền khách đã trả** (gọi API thu nợ với số nhỏ hơn) | Được → **xoá được tiền đã thu** | `PAYMENT_DECREASE_FORBIDDEN` (403). Chỉ **CHỦ** được giảm (sửa khi ghi nhầm) | 🔴 |
| 5.4 | Huỷ đơn khách **đã trả tiền** | Không nhắc | Hộp xác nhận nhắc "Khách đã trả … – nhớ HOÀN LẠI TIỀN cho khách" | 🟠 |
| 5.5 | Máy chủ cloud để giờ **UTC** | Đơn lúc 6h sáng bị ghi vào **ngày hôm trước** → báo cáo lệch | Ứng dụng luôn chạy giờ Việt Nam (`Asia/Ho_Chi_Minh`) | 🔴 |
| 5.6 | Nhân viên gọi API của CHỦ / ADMIN | (đã có) 403 `FORBIDDEN` | – | – |

## 6. Việc CHƯA làm (ghi nhận – hạn chế đưa vào báo cáo)

| # | Kịch bản | Hiện tại | Hướng xử lý sau |
|---|---|---|---|
| 6.1 | **Phiếu nhập lỡ nhập sai** | Không huỷ được phiếu; CHỦ sửa tồn bằng **Kiểm kê** | Thêm "Huỷ phiếu nhập" (trừ lại tồn, cần loại biến động kho mới) |
| 6.2 | Hoàn tiền khi huỷ đơn đã trả | Chỉ nhắc, không ghi sổ khoản hoàn | Ghi khoản hoàn tiền nếu quán cần theo dõi |
| 6.3 | Thử mật khẩu đăng nhập liên tục | Chưa giới hạn số lần sai mật khẩu (PIN thì đã có) | Thêm khi đưa lên cloud (giới hạn theo IP / tài khoản) |
| 6.4 | Báo lỗi cho quản trị viên **ngay lập tức** (Telegram / email) | Chỉ lưu nhật ký trong hệ thống | Thêm lúc triển khai cloud (gửi tin từ `ErrorLogService.record`) |
| 6.5 | Lỗi JS trên trình duyệt | Hiện thông báo cho người dùng, **không** gửi về máy chủ | Có thể thêm API nhận lỗi phía trình duyệt |
| 6.6 | Đơn vị "cái" mà nhập số lẻ (1,5 cái) | Cho phép (gạch m², ống mét cần số lẻ) | Thêm cờ "chỉ số nguyên" cho từng đơn vị tính nếu quán muốn |

## 7. Cách tester kiểm lại nhanh (demo, tài khoản `me` / `me123`)

1. **1.1**: Sản phẩm → tab Nhà phân phối → Ẩn một NPP đang có hàng → mở sửa một sản phẩm của NPP đó → ô NPP hiện "(ngừng hợp tác)" → Lưu → mở lại vẫn còn NPP.
2. **1.4**: tab Nhóm hàng → Ẩn nhóm "Gạch" → bị chặn, báo số sản phẩm.
3. **1.7**: bật "Hiện cả mục đã ẩn" → Khôi phục NPP vừa ẩn.
4. **2.1–2.3**: thử gõ chữ vào ô giá / tiền khách trả / đơn giá trong giỏ (gõ không được); dán "1tr5" → bị lọc; gõ "1.5" vào đơn giá → báo lỗi.
5. **2.4**: số lượng "0,125" → báo lỗi.
6. **3.1–3.2**: (cần lập trình viên) tạm thêm `throw new RuntimeException("test")` vào một API, gọi thử → thấy mã lỗi; đăng nhập `admin` → Nhật ký lỗi có dòng đó.
7. **4.1**: mở cùng một đơn ở 2 tab trình duyệt, bấm Huỷ ở cả hai → tab sau báo "Đơn đã huỷ trước đó", tồn kho chỉ cộng 1 lần (xem sổ kho).
8. **5.1**: máy A đăng nhập `nhanvien`; máy B (`admin`) khoá `nhanvien` → máy A bấm bất kỳ → về trang đăng nhập với thông báo bị khoá.
9. **5.3**: dùng công cụ gọi API (hoặc DevTools) với tài khoản `nhanvien`: `PATCH /api/orders/{id}/payment` paidAmount nhỏ hơn số đã trả → 403.
