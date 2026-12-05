package vn.edu.hust.qlbh.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import vn.edu.hust.qlbh.errorlog.ErrorLogService;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * BỘ BẮT LỖI CHUNG (D22): đổi MỌI lỗi xảy ra trong các API thành JSON cùng một khuôn (ApiError)
 * với thông báo TIẾNG VIỆT dễ hiểu, để:
 *   - người dùng biết mình nhập sai ở đâu (thay vì "Lỗi 400" khó hiểu);
 *   - ứng dụng KHÔNG BAO GIỜ "sập" vì một lỗi: lỗi chỉ làm hỏng đúng yêu cầu đó, các yêu cầu khác vẫn chạy;
 *   - lỗi BẤT NGỜ (lỗi lập trình, mất CSDL…) được GHI LẠI vào nhật ký lỗi kèm mã ngắn (E-XXXXXX)
 *     để quản trị viên xem ở trang Quản trị → "Nhật ký lỗi".
 *
 * Bảng các loại lỗi (đọc từ trên xuống – Spring chọn hàm khớp loại lỗi CỤ THỂ nhất):
 *   ApiException (lỗi nghiệp vụ do ta ném)          -> mã HTTP + code của lỗi đó
 *   Dữ liệu sai ràng buộc (@NotNull, @Positive…)    -> 400 VALIDATION_ERROR (chỉ rõ trường nào)
 *   JSON sai kiểu (gõ chữ vào ô số, enum lạ…)        -> 400 INVALID_FORMAT
 *   Tham số URL sai kiểu / thiếu                     -> 400 INVALID_PARAM / MISSING_PARAM
 *   Trùng dữ liệu / vượt giới hạn cột CSDL          -> 409 DATA_CONFLICT / 400 VALUE_OUT_OF_RANGE
 *   Hai người sửa cùng lúc (khoá dữ liệu)          -> 409 CONCURRENT_UPDATE
 *   Không đủ quyền                                   -> 403 FORBIDDEN
 *   Sai method / sai kiểu nội dung / sai đường dẫn  -> 405 / 415 / 404
 *   MỌI LỖI KHÁC (bất ngờ)                           -> 500 INTERNAL_ERROR + ghi nhật ký + mã lỗi
 */
// @Slf4j (Lombok): tự tạo biến "log" để ghi nhật ký, dùng: log.warn("...", giá_trị).
@Slf4j
// @RestControllerAdvice: báo Spring "class này áp dụng cho MỌI controller".
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final ErrorLogService errorLogService;

    // ================================================================== lỗi nghiệp vụ

    /**
     * Lỗi nghiệp vụ do chính ứng dụng ném ra (ApiException và lớp con như InsufficientStockException).
     *
     * Ví dụ: ApiException.notFound("Sản phẩm", 99)
     *   -> HTTP 404 {"code":"NOT_FOUND","message":"Sản phẩm không tồn tại: 99","details":null}
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApi(ApiException e) {
        return ResponseEntity.status(e.getStatus())
                .body(new ApiError(e.getCode(), e.getMessage(), e.getDetails()));
    }

    // ================================================================== dữ liệu đầu vào sai

    /**
     * Body JSON vi phạm ràng buộc trong DTO (@NotBlank, @Positive, @Digits…) – khi tham số có @Valid.
     *
     * Ví dụ: gửi đơn có số lượng 0
     *   -> 400 {"code":"VALIDATION_ERROR",
     *           "message":"Dòng 1 – Số lượng: phải lớn hơn 0",
     *           "details":{"items[0].quantity":"phải lớn hơn 0"}}
     * details giữ tên trường kỹ thuật để frontend tô đỏ đúng ô.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException e) {
        // Bước 1: Gom "tên trường -> lý do"; mỗi trường chỉ lấy lỗi đầu tiên (putIfAbsent).
        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> errors.putIfAbsent(f.getField(), f.getDefaultMessage()));
        // Lỗi gắn với cả đối tượng (không gắn trường cụ thể) – hiếm, nhưng không bỏ sót.
        e.getBindingResult().getGlobalErrors()
                .forEach(g -> errors.putIfAbsent(g.getObjectName(), g.getDefaultMessage()));
        return validationResponse(errors);
    }

    /**
     * Tham số trên URL vi phạm ràng buộc (ví dụ @Min trên @RequestParam) – Spring 6.1+.
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> handleMethodValidation(HandlerMethodValidationException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getParameterValidationResults().forEach(r -> {
            String name = r.getMethodParameter().getParameterName();
            r.getResolvableErrors().forEach(err -> errors.putIfAbsent(name, err.getDefaultMessage()));
        });
        return validationResponse(errors);
    }

    /** Ràng buộc vi phạm ở tầng service (jakarta.validation) – dự phòng. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraint(ConstraintViolationException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getConstraintViolations().forEach(v -> {
            String path = v.getPropertyPath().toString();
            String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            errors.putIfAbsent(field, v.getMessage());
        });
        return validationResponse(errors);
    }

    /**
     * Body không đọc được: JSON hỏng, GÕ CHỮ VÀO Ô SỐ, giá trị không có trong danh sách (enum)…
     *
     * Ví dụ: {"items":[{"productId":11,"quantity":"ba mươi"}]}
     *   -> 400 {"code":"INVALID_FORMAT","message":"Dòng 1 – Số lượng: phải là số (giá trị nhận được: \"ba mươi\")",
     *           "details":{"items[0].quantity":"phải là số"}}
     * Ví dụ: {"paymentMethod":"BITCOIN"}
     *   -> 400 "Hình thức thanh toán: giá trị \"BITCOIN\" không hợp lệ (chỉ nhận: CASH, TRANSFER)"
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException e) {
        Throwable cause = e.getCause();
        // "instanceof X x": vừa kiểm tra kiểu vừa ép kiểu sang biến x (Java 16+).
        if (cause instanceof MismatchedInputException mie && !mie.getPath().isEmpty()) {
            String field = jsonPath(mie.getPath());
            String reason = describeMismatch(mie);
            Map<String, String> details = Map.of(field, reason);
            return ResponseEntity.badRequest().body(new ApiError("INVALID_FORMAT",
                    FieldLabels.label(field) + ": " + reason + receivedValue(mie), details));
        }
        if (cause instanceof JsonProcessingException) {
            return ResponseEntity.badRequest().body(new ApiError("INVALID_FORMAT",
                    "Dữ liệu gửi lên không đúng định dạng JSON", null));
        }
        return ResponseEntity.badRequest().body(new ApiError("INVALID_FORMAT",
                "Thiếu dữ liệu gửi lên hoặc dữ liệu không đọc được", null));
    }

    /**
     * Tham số URL sai kiểu. Ví dụ: /api/orders?from=2026-13-01 hoặc /api/products/abc
     *   -> 400 {"code":"INVALID_PARAM","message":"Từ ngày: giá trị \"2026-13-01\" không hợp lệ"}
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String hint = "";
        Class<?> type = e.getRequiredType();
        if (type != null && type.isEnum()) {
            hint = " (chỉ nhận: " + enumValues(type) + ")";
        } else if (type != null && type.getSimpleName().startsWith("Local")) {
            hint = " (định dạng ngày: YYYY-MM-DD)";
        } else if (type != null && Number.class.isAssignableFrom(type) || type == int.class || type == long.class) {
            hint = " (phải là số)";
        }
        return ResponseEntity.badRequest().body(new ApiError("INVALID_PARAM",
                FieldLabels.label(e.getName()) + ": giá trị \"" + e.getValue() + "\" không hợp lệ" + hint,
                Map.of(e.getName(), "không hợp lệ")));
    }

    /** Thiếu tham số bắt buộc trên URL. Ví dụ: /api/reports/revenue không có ?from= */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException e) {
        return ResponseEntity.badRequest().body(new ApiError("MISSING_PARAM",
                "Thiếu tham số bắt buộc: " + FieldLabels.label(e.getParameterName()),
                Map.of(e.getParameterName(), "không được để trống")));
    }

    // ================================================================== CSDL

    /**
     * Vi phạm ràng buộc CSDL: trùng giá trị UNIQUE, khoá ngoại, giá trị vượt giới hạn cột…
     * (phần lớn đã được service kiểm tra trước; đây là lớp bảo vệ cuối).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException e) {
        String msg = String.valueOf(e.getMostSpecificCause().getMessage());
        log.warn("Vi phạm ràng buộc dữ liệu: {}", msg);
        String lower = msg.toLowerCase();
        if (lower.contains("duplicate")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("DATA_CONFLICT",
                    "Dữ liệu bị trùng: tên hoặc mã này đã tồn tại (có thể đang bị ẩn)", null));
        }
        if (lower.contains("out of range") || lower.contains("too long") || lower.contains("truncat")) {
            return ResponseEntity.badRequest().body(new ApiError("VALUE_OUT_OF_RANGE",
                    "Giá trị quá lớn hoặc quá dài so với giới hạn cho phép", null));
        }
        if (lower.contains("foreign key")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("DATA_IN_USE",
                    "Dữ liệu đang được sử dụng ở nơi khác nên không thể thực hiện", null));
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("DATA_CONFLICT",
                "Dữ liệu không hợp lệ hoặc xung đột với dữ liệu đã có", null));
    }

    /**
     * Hai người cùng sửa một dữ liệu đúng lúc (khoá dòng chờ quá lâu, deadlock…).
     * ConcurrencyFailureException là lớp cha của PessimisticLockingFailureException,
     * CannotAcquireLockException, ObjectOptimisticLockingFailureException.
     */
    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ApiError> handleConcurrency(ConcurrencyFailureException e) {
        log.warn("Xung đột cập nhật đồng thời: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("CONCURRENT_UPDATE",
                "Dữ liệu vừa được người khác thay đổi. Vui lòng tải lại trang rồi thử lại.", null));
    }

    // ================================================================== HTTP / quyền

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError("FORBIDDEN",
                "Bạn không có quyền thực hiện chức năng này", null));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethod(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(new ApiError("METHOD_NOT_ALLOWED",
                "Đường dẫn này không hỗ trợ phương thức " + e.getMethod(), null));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleMediaType(HttpMediaTypeNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(new ApiError("UNSUPPORTED_MEDIA_TYPE",
                "Dữ liệu phải gửi dạng JSON (Content-Type: application/json)", null));
    }

    /** Đường dẫn không tồn tại (ví dụ /api/khong-co). */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError("NOT_FOUND",
                "Không tìm thấy đường dẫn: /" + e.getResourcePath(), null));
    }

    // ================================================================== lỗi bất ngờ

    /**
     * MỌI LỖI CÒN LẠI (không lường trước): lỗi lập trình (NullPointerException…), mất kết nối CSDL…
     *
     * Ứng dụng KHÔNG sập: chỉ yêu cầu này thất bại (transaction của nó tự rollback, dữ liệu không lưu dở),
     * người dùng nhận thông báo kèm mã lỗi; lỗi được ghi vào nhật ký để quản trị viên xử lý.
     *
     * Ví dụ: -> 500 {"code":"INTERNAL_ERROR",
     *                "message":"Đã xảy ra lỗi hệ thống (mã E-7K3M9Q). Lỗi đã được ghi lại cho quản trị viên...",
     *                "details":{"errorCode":"E-7K3M9Q"}}
     * Không trả về chi tiết kỹ thuật (tên class, câu SQL) cho người dùng – tránh lộ thông tin.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e, HttpServletRequest request) {
        // Trình duyệt đóng kết nối giữa chừng (tắt tab khi đang tải): không phải lỗi của ứng dụng, bỏ qua.
        if (isClientAbort(e)) {
            log.debug("Client ngắt kết nối: {}", e.getMessage());
            return null;
        }
        // Các lỗi HTTP 4xx chuẩn khác của Spring (ví dụ thiếu header, sai đường dẫn biến) – không phải lỗi hệ thống.
        // "ErrorResponse": giao diện chung của các lỗi web Spring có sẵn mã HTTP.
        if (e instanceof ErrorResponse er && er.getStatusCode().is4xxClientError()) {
            return ResponseEntity.status(er.getStatusCode()).body(new ApiError("BAD_REQUEST",
                    "Yêu cầu không hợp lệ", null));
        }
        String code = errorLogService.record(e, request);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiError("INTERNAL_ERROR",
                "Đã xảy ra lỗi hệ thống (mã " + code + "). Lỗi đã được ghi lại cho quản trị viên. "
                        + "Vui lòng thử lại; nếu vẫn lỗi, báo mã này cho quản trị viên.",
                Map.of("errorCode", code)));
    }

    // ================================================================== tiện ích

    /** Tạo phản hồi VALIDATION_ERROR: message = lỗi đầu tiên kèm tên trường tiếng Việt. */
    private static ResponseEntity<ApiError> validationResponse(Map<String, String> errors) {
        String message = errors.entrySet().stream().findFirst()
                .map(en -> FieldLabels.label(en.getKey()) + ": " + en.getValue())
                .orElse("Dữ liệu không hợp lệ");
        if (errors.size() > 1) {
            message += " (và " + (errors.size() - 1) + " lỗi khác)";
        }
        return ResponseEntity.badRequest().body(new ApiError("VALIDATION_ERROR", message, errors));
    }

    /** Đường dẫn trường trong JSON, ví dụ [items, 0, quantity] -> "items[0].quantity". */
    private static String jsonPath(List<JsonMappingException.Reference> path) {
        StringBuilder sb = new StringBuilder();
        for (JsonMappingException.Reference ref : path) {
            if (ref.getFieldName() != null) {
                if (!sb.isEmpty()) {
                    sb.append('.');
                }
                sb.append(ref.getFieldName());
            } else if (ref.getIndex() >= 0) {
                sb.append('[').append(ref.getIndex()).append(']');
            }
        }
        return sb.toString();
    }

    /** Lý do sai theo kiểu dữ liệu mong đợi. */
    private static String describeMismatch(MismatchedInputException e) {
        Class<?> type = e.getTargetType();
        if (type == null) {
            return "sai định dạng";
        }
        if (type.isEnum()) {
            return "giá trị không hợp lệ (chỉ nhận: " + enumValues(type) + ")";
        }
        if (Number.class.isAssignableFrom(type) || type.isPrimitive() && type != boolean.class) {
            return "phải là số";
        }
        if (type == Boolean.class || type == boolean.class) {
            return "phải là true hoặc false";
        }
        if (type.getSimpleName().startsWith("Local")) {
            return "phải là ngày dạng YYYY-MM-DD";
        }
        if (java.util.Collection.class.isAssignableFrom(type)) {
            return "phải là danh sách";
        }
        return "sai định dạng";
    }

    /** Thêm " (giá trị nhận được: "abc")" nếu biết giá trị sai. */
    private static String receivedValue(MismatchedInputException e) {
        if (e instanceof InvalidFormatException ife && ife.getValue() != null) {
            String v = String.valueOf(ife.getValue());
            return " (giá trị nhận được: \"" + (v.length() > 30 ? v.substring(0, 30) + "…" : v) + "\")";
        }
        return "";
    }

    private static String enumValues(Class<?> enumType) {
        return Arrays.stream(enumType.getEnumConstants()).map(String::valueOf).collect(Collectors.joining(", "));
    }

    /** Lỗi do trình duyệt ngắt kết nối (Tomcat ClientAbortException / "Broken pipe"). */
    private static boolean isClientAbort(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String name = t.getClass().getSimpleName();
            String msg = String.valueOf(t.getMessage());
            if (name.equals("ClientAbortException") || name.equals("AsyncRequestNotUsableException")
                    || msg.contains("Broken pipe") || msg.contains("Connection reset by peer")) {
                return true;
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return false;
    }
}
