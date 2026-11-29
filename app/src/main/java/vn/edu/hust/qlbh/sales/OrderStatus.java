package vn.edu.hust.qlbh.sales;

/**
 * TRẠNG THÁI ĐƠN HÀNG lưu trong CSDL (quyết định D18).
 *
 * Đơn NHÁP không có ở đây: nháp chỉ nằm trên màn hình (giỏ hàng), bấm "Xác nhận" mới lưu vào CSDL
 * với trạng thái COMPLETED. Nếu sau này cần lưu nháp, thêm DRAFT + migration Flyway mới.
 */
public enum OrderStatus {
    /** Đã xác nhận: đã trừ kho, tính vào doanh thu. */
    COMPLETED,
    /** Đã huỷ sau khi hoàn thành: đã hoàn kho, KHÔNG tính doanh thu. */
    CANCELLED
}
