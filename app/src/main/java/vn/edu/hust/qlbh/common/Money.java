package vn.edu.hust.qlbh.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TIỆN ÍCH TIỀN TỆ: mọi phép làm tròn tiền trong ứng dụng đều đi qua đây cho thống nhất.
 *
 * Quy ước của dự án (AGENTS.md): tiền là VND, KHÔNG có phần lẻ, luôn dùng BigDecimal.
 *
 * Tại sao không dùng double?
 *   double lưu số thực theo hệ nhị phân nên tính sai số lẻ: 0.1 + 0.2 = 0.30000000000000004.
 *   Cộng dồn hàng nghìn đơn hàng sẽ lệch tiền. BigDecimal tính chính xác như tính tay.
 */
// "final class": không cho class khác kế thừa (extends) class này – đây chỉ là hộp đựng hàm tiện ích.
public final class Money {

    /**
     * Constructor private: KHÔNG cho tạo đối tượng Money (new Money() sẽ báo lỗi biên dịch),
     * vì mọi hàm ở đây đều static, gọi thẳng Money.round(...).
     */
    private Money() {
    }

    /**
     * Làm tròn về số nguyên đồng, kiểu "làm tròn thông thường" (.5 làm tròn lên).
     *
     * Ví dụ: round(12345.5) = 12346 ; round(12345.4) = 12345
     *   Bán 2,5 m² gạch giá 280.001đ/m² -> 700.002,5 -> làm tròn 700.003đ.
     *
     * @param value số tiền có thể có phần lẻ
     * @return số tiền đã làm tròn, scale = 0 (0 chữ số sau dấu phẩy)
     */
    public static BigDecimal round(BigDecimal value) {
        // setScale(0, HALF_UP): giữ 0 chữ số thập phân, làm tròn "nửa lên".
        return value.setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * "nz" = "null thành zero": nếu giá trị null (frontend không gửi trường đó) thì coi là 0.
     *
     * Ví dụ: nz(null) = 0 ; nz(20000) = 20000
     * Dùng cho các trường không bắt buộc như giảm giá, ngưỡng sắp hết.
     */
    public static BigDecimal nz(BigDecimal value) {
        // Toán tử 3 ngôi: (điều kiện) ? giá_trị_nếu_đúng : giá_trị_nếu_sai
        return value == null ? BigDecimal.ZERO : value;
    }
}
