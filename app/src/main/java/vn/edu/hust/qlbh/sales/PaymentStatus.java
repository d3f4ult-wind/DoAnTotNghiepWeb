package vn.edu.hust.qlbh.sales;

/**
 * TRẠNG THÁI THANH TOÁN – phục vụ ghi nhận đặt cọc / mua chịu (phỏng vấn câu 11).
 * Hệ thống TỰ XÁC ĐỊNH từ số tiền khách đã trả (SalesOrder.applyPayment), người dùng không chọn tay.
 * Không làm sổ công nợ đầy đủ – chỉ trạng thái + số tiền đã trả (quyết định trong requirements.md).
 *
 * Ví dụ với đơn 805.000đ:
 *   khách trả 805.000 -> PAID ; trả 200.000 -> PARTIAL (còn nợ 605.000) ; trả 0 -> UNPAID
 */
public enum PaymentStatus {
    /** Đã trả đủ. */
    PAID,
    /** Trả một phần: đặt cọc hoặc còn nợ. */
    PARTIAL,
    /** Chưa trả đồng nào (mua chịu). */
    UNPAID
}
