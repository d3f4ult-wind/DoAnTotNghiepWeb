package vn.edu.hust.qlbh.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * CẦU NỐI giữa Spring Security và bảng tài khoản của ta.
 *
 * Khi người dùng gửi form đăng nhập, Spring Security gọi loadUserByUsername(tên vừa gõ),
 * nhận về tài khoản (kèm mật khẩu đã băm), rồi TỰ so khớp mật khẩu. Ta không phải tự viết
 * phần kiểm tra mật khẩu.
 */
// @Service: đánh dấu đây là một "dịch vụ" để Spring tự tạo và quản lý đối tượng.
@Service
@RequiredArgsConstructor
// implements UserDetailsService: cài đặt interface chuẩn của Spring Security.
public class DbUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    /**
     * Tìm tài khoản theo tên đăng nhập để Spring Security kiểm tra mật khẩu.
     *
     * @param username tên người dùng gõ vào form
     * @return thông tin tài khoản theo khuôn của Spring Security
     * @throws UsernameNotFoundException không có tài khoản -> Spring báo "sai tên đăng nhập hoặc mật khẩu"
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        // Bước 1: Tìm trong CSDL.
        // orElseThrow: nếu Optional rỗng thì ném lỗi được tạo bởi lambda "() -> new ...".
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));

        // Bước 2: Đổi sang đối tượng User của Spring Security.
        // roles("SHOP"): tạm gán một vai trò chung. D15 sẽ thay bằng ADMIN / OWNER / STAFF.
        return User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles("SHOP")
                .build();
    }
}
