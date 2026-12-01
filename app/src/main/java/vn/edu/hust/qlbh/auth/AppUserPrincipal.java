package vn.edu.hust.qlbh.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * "NGƯỜI ĐANG ĐĂNG NHẬP" theo khuôn của Spring Security.
 *
 * Sau khi đăng nhập (hoặc đổi người bằng PIN), Spring Security giữ đối tượng này trong phiên (session).
 * Controller lấy ra bằng annotation @AuthenticationPrincipal, ví dụ:
 *   public OrderResponse create(..., @AuthenticationPrincipal AppUserPrincipal me) { me.sellerId() ... }
 *
 * Là "record" (giải thích record: common/ApiError) và "implements UserDetails" (interface chuẩn của Spring Security).
 * Chỉ chứa dữ liệu cần dùng thường xuyên, KHÔNG chứa PIN.
 *
 * Lưu ý: thông tin được "chụp" lúc đăng nhập – ADMIN đổi vai trò / khoá tài khoản thì người đó cần
 * đăng nhập lại (hoặc đổi người) mới có hiệu lực đầy đủ.
 *
 * @param userId       id tài khoản
 * @param username     tên đăng nhập
 * @param passwordHash mật khẩu đã băm (Spring Security cần để kiểm tra lúc đăng nhập / ghi nhớ đăng nhập)
 * @param displayName  tên hiển thị, ví dụ "Mẹ"
 * @param role         vai trò
 * @param sellerId     người bán tương ứng (null với ADMIN)
 * @param active       tài khoản còn hoạt động không
 */
public record AppUserPrincipal(Long userId, String username, String passwordHash, String displayName,
                               Role role, Long sellerId, boolean active) implements UserDetails {

    /** Tạo từ entity AppUser. */
    public static AppUserPrincipal from(AppUser u) {
        return new AppUserPrincipal(u.getId(), u.getUsername(), u.getPasswordHash(), u.getDisplayName(),
                u.getRole(), u.getSellerId(), u.isActive());
    }

    /**
     * Quyền của người dùng: một quyền duy nhất "ROLE_<vai trò>", ví dụ "ROLE_OWNER".
     * SecurityConfig dùng hasRole("OWNER") – Spring tự thêm tiền tố "ROLE_" khi so sánh.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // 3 hàm dưới: dự án không dùng "hết hạn tài khoản / khoá do sai mật khẩu / hết hạn mật khẩu" -> luôn true.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** Tài khoản bị khoá (active = false) -> Spring Security từ chối đăng nhập. */
    @Override
    public boolean isEnabled() {
        return active;
    }
}
