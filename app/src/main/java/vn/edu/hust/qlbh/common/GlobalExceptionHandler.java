package vn.edu.hust.qlbh.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * BỘ BẮT LỖI CHUNG: đổi mọi lỗi xảy ra trong các API thành JSON có cùng một khuôn (ApiError),
 * để frontend chỉ cần xử lý một kiểu lỗi duy nhất.
 *
 * Không có class này, Spring sẽ trả về trang lỗi mặc định (khó đọc, lộ thông tin kỹ thuật).
 */
// @Slf4j (Lombok): tự tạo biến "log" để ghi nhật ký, dùng: log.warn("...", giá_trị).
@Slf4j
// @RestControllerAdvice: báo Spring "class này áp dụng cho MỌI controller".
// Khi một hàm controller ném lỗi, Spring tìm hàm @ExceptionHandler khớp loại lỗi ở đây để xử lý.
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Lỗi nghiệp vụ do chính ứng dụng ném ra (ApiException).
     *
     * Ví dụ: OrderService ném ApiException.notFound("Sản phẩm", 99)
     *   -> HTTP 404, body {"code":"NOT_FOUND","message":"Sản phẩm không tồn tại: 99","details":null}
     *
     * @param e lỗi đã ném
     * @return ResponseEntity = "gói" phản hồi HTTP gồm mã trạng thái + nội dung JSON
     */
    // @ExceptionHandler(ApiException.class): hàm này xử lý mọi lỗi kiểu ApiException
    // (kể cả lớp con như InsufficientStockException).
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApi(ApiException e) {
        // ResponseEntity.status(...).body(...): đặt mã HTTP rồi đặt nội dung (Spring tự đổi ApiError -> JSON).
        return ResponseEntity.status(e.getStatus())
                .body(new ApiError(e.getCode(), e.getMessage(), e.getDetails()));
    }

    /**
     * Lỗi kiểm tra dữ liệu đầu vào (validation): thiếu trường bắt buộc, số âm, chuỗi quá dài…
     * Lỗi này do Spring tự ném khi tham số controller có @Valid mà dữ liệu vi phạm
     * các ràng buộc như @NotBlank, @NotNull, @PositiveOrZero, @Size trong DTO.
     *
     * Ví dụ: gửi sản phẩm không có tên
     *   -> HTTP 400, {"code":"VALIDATION_ERROR","message":"Dữ liệu không hợp lệ","details":{"name":"must not be blank"}}
     *
     * @param e lỗi validation, chứa danh sách các trường sai
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException e) {
        // Bước 1: Tạo map "tên trường -> lý do sai".
        // LinkedHashMap = Map giữ đúng thứ tự thêm vào (HashMap thường thì không giữ thứ tự).
        Map<String, String> errors = new LinkedHashMap<>();

        // Bước 2: Duyệt từng trường bị sai.
        // ".forEach(f -> ...)" là cú pháp lambda: với MỖI phần tử f trong danh sách, chạy đoạn sau dấu ->.
        // putIfAbsent: chỉ thêm nếu trường đó chưa có (một trường sai nhiều luật thì chỉ lấy luật đầu tiên).
        e.getBindingResult().getFieldErrors()
                .forEach(f -> errors.putIfAbsent(f.getField(), f.getDefaultMessage()));

        // Bước 3: Trả về 400 kèm map lỗi trong "details" để frontend tô đỏ đúng ô.
        return ResponseEntity.badRequest()
                .body(new ApiError("VALIDATION_ERROR", "Dữ liệu không hợp lệ", errors));
    }

    /**
     * Lỗi vi phạm ràng buộc của CSDL: trùng giá trị UNIQUE (tên nhóm hàng, mã sản phẩm…),
     * vi phạm khoá ngoại, vi phạm CHECK.
     *
     * Tại sao không trả nguyên văn lỗi của MySQL? Vì nó chứa tên bảng, tên ràng buộc… – khó hiểu
     * với người dùng và lộ cấu trúc CSDL. Ta chỉ ghi chi tiết vào log (cho người phát triển xem).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException e) {
        // Ghi log mức cảnh báo; {} là chỗ trống được thay bằng tham số phía sau.
        log.warn("Vi phạm ràng buộc dữ liệu: {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError("DATA_CONFLICT", "Dữ liệu bị trùng hoặc đang được sử dụng", null));
    }
}
