package vn.edu.hust.qlbh.common;

/**
 * KHUÔN JSON LỖI trả về cho frontend: { "code": ..., "message": ..., "details": ... }.
 * Được tạo bởi GlobalExceptionHandler.
 *
 * "record" (có từ Java 16) là cách viết ngắn một class chỉ để CHỨA DỮ LIỆU:
 * khai báo 3 trường trong ngoặc là Java tự sinh constructor, các hàm code(), message(), details(),
 * equals/hashCode/toString. Thư viện Jackson của Spring tự đổi record thành JSON.
 *
 * @param code    mã lỗi cố định (frontend dùng để xử lý)
 * @param message câu thông báo tiếng Việt (hiển thị cho người dùng)
 * @param details dữ liệu chi tiết, có thể null
 */
public record ApiError(String code, String message, Object details) {
}
