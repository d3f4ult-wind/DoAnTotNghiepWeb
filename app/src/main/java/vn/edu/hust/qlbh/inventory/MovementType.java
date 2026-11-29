package vn.edu.hust.qlbh.inventory;

/**
 * LOẠI BIẾN ĐỘNG KHO – mỗi dòng trong sổ kho (stock_movement) có một loại.
 * Lưu trong CSDL dưới dạng chữ (ví dụ "SALE"), xem @Enumerated trong StockMovement.
 *
 * "enum" là kiểu dữ liệu chỉ nhận một trong các giá trị liệt kê sẵn – gõ sai tên sẽ bị báo lỗi biên dịch,
 * an toàn hơn dùng chuỗi tự do.
 */
public enum MovementType {
    /** Tồn đầu kỳ khi khai báo sản phẩm (số dương). */
    OPENING,
    /** Bán hàng (số ÂM, ví dụ -5). */
    SALE,
    /** Huỷ đơn đã hoàn thành -> hoàn lại kho (số dương). */
    CANCEL_SALE,
    /** Nhập hàng từ nhà phân phối (số dương). */
    RECEIPT,
    /** Kiểm kê điều chỉnh: âm nếu thực tế ít hơn hệ thống, dương nếu nhiều hơn. */
    ADJUSTMENT
}
