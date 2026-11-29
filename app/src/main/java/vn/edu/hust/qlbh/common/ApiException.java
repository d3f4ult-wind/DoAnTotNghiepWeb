package vn.edu.hust.qlbh.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * LỖI NGHIỆP VỤ dùng chung cho toàn ứng dụng.
 *
 * Khi Service phát hiện điều gì sai (không tìm thấy sản phẩm, không đủ hàng, giảm giá quá tổng tiền…)
 * thì "ném" (throw) lỗi này. GlobalExceptionHandler sẽ bắt nó và đổi thành JSON gửi về frontend:
 *   { "code": "INSUFFICIENT_STOCK", "message": "Không đủ hàng trong kho", "details": [...] }
 *
 * Ví dụ dùng:
 *   throw ApiException.notFound("Sản phẩm", 15);   // -> HTTP 404, "Sản phẩm không tồn tại: 15"
 *
 * Tại sao có "code" riêng ngoài "message"?
 *   - message là câu tiếng Việt để HIỂN THỊ cho người dùng, có thể đổi chữ bất cứ lúc nào.
 *   - code là mã cố định để frontend VIẾT CODE xử lý (ví dụ code = INSUFFICIENT_STOCK thì hiện bảng thiếu hàng).
 * Danh sách mã lỗi: docs/frontendInstruction.md mục 3.2.
 */
// @Getter (thư viện Lombok): tự sinh các hàm getStatus(), getCode(), getDetails() lúc biên dịch,
// đỡ phải viết tay. (Lombok đọc annotation và "chèn" code vào class – xem pom.xml.)
@Getter
// "extends RuntimeException": lỗi này là một loại RuntimeException của Java.
// RuntimeException không bắt buộc phải khai báo "throws" ở mọi hàm, nên code gọn hơn.
// Ngoài ra Spring mặc định ROLLBACK transaction khi gặp RuntimeException -> dữ liệu không bị lưu dở dang.
public class ApiException extends RuntimeException {

    /** Mã HTTP trả về, ví dụ 404 NOT_FOUND, 400 BAD_REQUEST, 409 CONFLICT. */
    private final HttpStatus status;

    /** Mã lỗi cố định cho frontend, ví dụ "NOT_FOUND", "INSUFFICIENT_STOCK". */
    private final String code;

    /**
     * Dữ liệu chi tiết kèm lỗi (có thể null), ví dụ danh sách sản phẩm bị thiếu hàng.
     * "transient": báo Java không cần lưu trường này khi "tuần tự hoá" (serialize) đối tượng lỗi
     * – chi tiết kỹ thuật, chỉ để trình biên dịch không cảnh báo.
     */
    private final transient Object details;

    /**
     * Tạo lỗi không kèm chi tiết.
     *
     * @param status  mã HTTP
     * @param code    mã lỗi cho frontend
     * @param message câu thông báo tiếng Việt
     */
    public ApiException(HttpStatus status, String code, String message) {
        // this(...) = gọi sang hàm khởi tạo (constructor) bên dưới, truyền details = null.
        this(status, code, message, null);
    }

    /**
     * Tạo lỗi có kèm chi tiết.
     *
     * @param details dữ liệu kèm theo (danh sách, map…) – sẽ nằm ở trường "details" của JSON
     */
    public ApiException(HttpStatus status, String code, String message, Object details) {
        // super(message) = gọi constructor của lớp cha RuntimeException để lưu message
        // (lấy lại bằng getMessage()).
        super(message);
        this.status = status;
        this.code = code;
        this.details = details;
    }

    // ===== Các hàm "static" tạo nhanh lỗi hay dùng =====
    // static = gọi thẳng qua tên class (ApiException.notFound(...)), không cần tạo đối tượng trước.

    /**
     * Lỗi 404 – không tìm thấy dữ liệu.
     *
     * Ví dụ: notFound("Sản phẩm", 15) -> message "Sản phẩm không tồn tại: 15"
     *
     * @param what tên thứ bị thiếu (tiếng Việt)
     * @param id   mã đã tìm
     */
    public static ApiException notFound(String what, Object id) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", what + " không tồn tại: " + id);
    }

    /**
     * Lỗi 400 – dữ liệu gửi lên không hợp lệ về mặt nghiệp vụ.
     *
     * Ví dụ: badRequest("INVALID_DISCOUNT", "Giảm giá không được lớn hơn tổng tiền hàng")
     */
    public static ApiException badRequest(String code, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, code, message);
    }

    /**
     * Lỗi 501 – chức năng đã có API nhưng chưa làm (thường là giai đoạn 2).
     * Frontend gặp mã NOT_IMPLEMENTED thì hiện "Đang phát triển".
     */
    public static ApiException notImplemented(String feature) {
        return new ApiException(HttpStatus.NOT_IMPLEMENTED, "NOT_IMPLEMENTED", "Chức năng chưa làm: " + feature);
    }
}
