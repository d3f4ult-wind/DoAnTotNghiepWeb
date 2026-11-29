package vn.edu.hust.qlbh.sales;

import org.springframework.http.HttpStatus;
import vn.edu.hust.qlbh.common.ApiException;

import java.util.List;

/**
 * LỖI "KHÔNG ĐỦ HÀNG" khi xác nhận đơn -> HTTP 409, code INSUFFICIENT_STOCK,
 * details = danh sách món thiếu (StockShortage).
 *
 * Frontend hiện bảng "Sản phẩm – Cần – Còn" và hỏi người bán:
 *   [Quay lại sửa đơn]  hoặc  [Vẫn bán] (gửi lại với allowNegativeStock = true).
 *
 * "extends ApiException": là một loại ApiException nên GlobalExceptionHandler tự xử lý, không cần viết thêm.
 */
public class InsufficientStockException extends ApiException {

    /** @param shortages các món bị thiếu */
    public InsufficientStockException(List<OrderDtos.StockShortage> shortages) {
        super(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", "Không đủ hàng trong kho", shortages);
    }
}
