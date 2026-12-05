package vn.edu.hust.qlbh.errorlog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * MỘT LỖI HỆ THỐNG ĐÃ XẢY RA (bảng error_log – migration V3, quyết định D22).
 *
 * Chỉ ghi lỗi BẤT NGỜ (HTTP 500 – lỗi lập trình, mất kết nối CSDL…), không ghi lỗi nghiệp vụ bình thường
 * như "không đủ hàng" hay "sai PIN" (những lỗi đó đã có thông báo rõ cho người dùng).
 *
 * Ví dụ một dòng: errorCode = "E-7K3M9Q", username = "me", httpMethod = "POST", path = "/api/orders",
 *                 exceptionType = "java.lang.NullPointerException", resolved = false.
 */
@Entity
@Table(name = "error_log")
@Getter
@Setter
@NoArgsConstructor
public class ErrorLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã ngắn hiện cho người dùng (họ đọc mã này cho quản trị viên). */
    @Column(name = "error_code", nullable = false, unique = true, length = 20)
    private String errorCode;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    /** Người đang dùng lúc xảy ra lỗi (null nếu chưa đăng nhập). */
    @Column(length = 50)
    private String username;

    @Column(name = "http_method", length = 10)
    private String httpMethod;

    @Column(length = 255)
    private String path;

    /** Tên đầy đủ của loại lỗi Java, ví dụ java.lang.NullPointerException. */
    @Column(name = "exception_type", nullable = false, length = 255)
    private String exceptionType;

    @Column(length = 1000)
    private String message;

    /** Vết lỗi (stack trace) – cho biết lỗi xảy ra ở dòng code nào; đã cắt bớt nếu quá dài. */
    @Column(name = "stack_trace", columnDefinition = "TEXT")
    private String stackTrace;

    /** Quản trị viên đã xử lý xong chưa. */
    @Column(nullable = false)
    private boolean resolved;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolved_by", length = 50)
    private String resolvedBy;
}
