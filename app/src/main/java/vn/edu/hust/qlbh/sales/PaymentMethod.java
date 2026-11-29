package vn.edu.hust.qlbh.sales;

/**
 * HÌNH THỨC THANH TOÁN – khách đã xác nhận quán nhận 2 hình thức (phỏng vấn câu 10).
 * Lưu trong CSDL dưới dạng chữ "CASH" / "TRANSFER".
 */
public enum PaymentMethod {
    /** Tiền mặt. */
    CASH,
    /** Chuyển khoản ngân hàng. */
    TRANSFER
}
