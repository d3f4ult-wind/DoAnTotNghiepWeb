package vn.edu.hust.qlbh.common;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ĐỔI TÊN TRƯỜNG KỸ THUẬT SANG TIẾNG VIỆT để thông báo lỗi dễ hiểu (D22).
 *
 * Ví dụ: label("salePrice")           -> "Giá bán"
 *        label("items[0].quantity")   -> "Dòng 1 – Số lượng"
 *        label("abcXyz")              -> "abcXyz" (không có trong bảng thì giữ nguyên)
 *
 * Dùng trong GlobalExceptionHandler. Thêm trường mới vào API thì thêm 1 dòng vào bảng LABELS.
 */
public final class FieldLabels {

    private FieldLabels() {
    }

    // Map.ofEntries(Map.entry(...), ...): tạo Map cố định (không sửa được) – dùng khi có hơn 10 cặp.
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("name", "Tên"), Map.entry("code", "Mã"),
            Map.entry("categoryId", "Nhóm hàng"), Map.entry("supplierId", "Nhà phân phối"),
            Map.entry("unit", "Đơn vị tính"), Map.entry("salePrice", "Giá bán"), Map.entry("costPrice", "Giá nhập"),
            Map.entry("lowStockThreshold", "Ngưỡng sắp hết"), Map.entry("initialStock", "Tồn đầu kỳ"),
            Map.entry("items", "Danh sách hàng"), Map.entry("productId", "Sản phẩm"),
            Map.entry("quantity", "Số lượng"), Map.entry("unitPrice", "Đơn giá"),
            Map.entry("discountAmount", "Giảm giá"), Map.entry("paidAmount", "Số tiền đã trả"),
            Map.entry("paymentMethod", "Hình thức thanh toán"), Map.entry("allowNegativeStock", "Cho phép bán âm kho"),
            Map.entry("customerName", "Tên khách"), Map.entry("customerPhone", "SĐT khách"),
            Map.entry("note", "Ghi chú"), Map.entry("phone", "Số điện thoại"), Map.entry("address", "Địa chỉ"),
            Map.entry("actualQty", "Số lượng thực tế"), Map.entry("updateCostPrice", "Cập nhật giá nhập"),
            Map.entry("username", "Tên đăng nhập"), Map.entry("displayName", "Tên hiển thị"),
            Map.entry("password", "Mật khẩu"), Map.entry("newPassword", "Mật khẩu mới"),
            Map.entry("currentPassword", "Mật khẩu hiện tại"), Map.entry("pin", "PIN"), Map.entry("newPin", "PIN mới"),
            Map.entry("role", "Vai trò"), Map.entry("active", "Trạng thái"), Map.entry("userId", "Người dùng"),
            Map.entry("from", "Từ ngày"), Map.entry("to", "Đến ngày"), Map.entry("groupBy", "Gộp theo"),
            Map.entry("limit", "Số dòng"), Map.entry("days", "Số ngày"), Map.entry("rankBy", "Xếp theo"),
            Map.entry("sellerId", "Người bán"), Map.entry("paymentStatus", "Trạng thái thanh toán"),
            Map.entry("id", "Mã bản ghi"));

    // Pattern: biểu thức chính quy (regex). "^(\w+)\[(\d+)\]\.(\w+)$" khớp "items[0].quantity":
    //   nhóm 1 = items, nhóm 2 = 0, nhóm 3 = quantity.
    private static final Pattern LIST_FIELD = Pattern.compile("^(\\w+)\\[(\\d+)\\]\\.(\\w+)$");

    /** Tên tiếng Việt của một trường (xem ví dụ ở đầu class). */
    public static String label(String field) {
        if (field == null || field.isBlank()) {
            return "Dữ liệu";
        }
        Matcher m = LIST_FIELD.matcher(field);
        if (m.matches()) {
            int row = Integer.parseInt(m.group(2)) + 1;   // chỉ số từ 0 -> dòng từ 1 cho người dùng
            return "Dòng " + row + " – " + LABELS.getOrDefault(m.group(3), m.group(3));
        }
        return LABELS.getOrDefault(field, field);
    }
}
