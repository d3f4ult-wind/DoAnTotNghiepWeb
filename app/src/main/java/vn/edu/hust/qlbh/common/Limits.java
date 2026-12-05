package vn.edu.hust.qlbh.common;

import java.math.BigDecimal;

/**
 * GIỚI HẠN GIÁ TRỊ NHẬP VÀO (D22) – một chỗ duy nhất, dùng trong annotation của các DTO và trong service.
 *
 * Tại sao cần: cột tiền trong CSDL là DECIMAL(15,0) (tối đa ~999 nghìn tỷ), cột số lượng là DECIMAL(12,2)
 * (2 chữ số lẻ). Không chặn trước thì:
 *   - gõ 0,001 m² -> CSDL tự làm tròn thành 0,00 -> sổ kho lệch với thành tiền;
 *   - gõ số rất lớn -> tràn cột -> lỗi khó hiểu;
 *   - gõ 1.500,5 đ -> tiền lẻ không có thật.
 * Giới hạn đặt rộng hơn nhiều so với thực tế cửa hàng (một món ~vài chục triệu, một đơn ~vài trăm triệu).
 *
 * Các hằng là String vì annotation (@DecimalMax) chỉ nhận hằng số lúc biên dịch.
 */
public final class Limits {

    private Limits() {
    }

    /** Tối đa cho MỘT số tiền nhập vào (giá, giảm giá, tiền trả…): 10 tỷ đồng. */
    public static final String MAX_MONEY = "10000000000";

    /** Tối đa cho MỘT số lượng nhập vào (một dòng hàng, tồn đầu kỳ, số kiểm kê): 1 triệu đơn vị. */
    public static final String MAX_QTY = "1000000";

    /** Tối đa tổng tiền MỘT đơn / MỘT phiếu nhập: 1.000 tỷ (an toàn với cột DECIMAL(15,0)). */
    public static final BigDecimal MAX_DOCUMENT_TOTAL = new BigDecimal("1000000000000");

    /** Tồn kho tuyệt đối tối đa (cột DECIMAL(12,2) chứa được ~10 tỷ). */
    public static final BigDecimal MAX_STOCK = new BigDecimal("1000000000");

    /** Số ngày tối đa cho một lần tra lịch sử đơn (tránh tải quá nhiều dữ liệu một lúc). */
    public static final int MAX_SEARCH_DAYS = 366;

    /** Số điện thoại: chữ số, dấu cách và + - . ( ) – ví dụ "0912 345 678", "+84 912-345-678". */
    public static final String PHONE_REGEX = "^[0-9+().\\s-]*$";
    public static final String PHONE_MESSAGE = "chỉ gồm chữ số, dấu cách và các ký tự + - . ( )";
}
