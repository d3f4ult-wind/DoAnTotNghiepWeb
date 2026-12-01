package vn.edu.hust.qlbh.auth;

/**
 * VAI TRÒ NGƯỜI DÙNG (quyết định D15 – docs/decisions.md). Lưu trong cột app_user.role dưới dạng chữ.
 *
 * Quyền của từng vai trò được khai báo TẬP TRUNG ở config/SecurityConfig (theo đường dẫn API):
 *   ADMIN – sinh viên (người giữ server/CSDL): CHỈ quản lý tài khoản (/api/admin/**).
 *           Không bán hàng, không sửa kho, không xem doanh thu trong ứng dụng.
 *   OWNER – chủ cửa hàng (bố, mẹ, chị con gái): mọi nghiệp vụ + báo cáo + huỷ đơn + kiểm kê + sửa danh mục.
 *   STAFF – nhân viên (người ngoài nếu quán thuê): bán hàng, nhập hàng, xem sản phẩm / kho / đơn.
 *
 * Spring Security kiểm tra quyền qua "authority" dạng "ROLE_<tên>", ví dụ ROLE_OWNER
 * (xem AppUserPrincipal.getAuthorities).
 */
public enum Role {
    ADMIN,
    OWNER,
    STAFF
}
