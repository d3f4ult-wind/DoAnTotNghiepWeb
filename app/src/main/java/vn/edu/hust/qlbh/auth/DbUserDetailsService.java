package vn.edu.hust.qlbh.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * CẦU NỐI giữa Spring Security và bảng tài khoản của ta.
 *
 * Khi người dùng gửi form đăng nhập (hoặc trình duyệt có cookie "ghi nhớ đăng nhập"),
 * Spring Security gọi loadUserByUsername(tên), nhận về AppUserPrincipal (kèm mật khẩu đã băm),
 * rồi TỰ so khớp mật khẩu và kiểm tra tài khoản còn hoạt động (isEnabled).
 */
// @Service: đánh dấu đây là một "dịch vụ" để Spring tự tạo và quản lý đối tượng.
@Service
// @RequiredArgsConstructor (Lombok): tự sinh constructor nhận các trường "final" -> Spring truyền repository vào.
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    /**
     * Tìm tài khoản theo tên đăng nhập.
     *
     * @param username tên người dùng gõ vào form
     * @return thông tin tài khoản theo khuôn của Spring Security
     * @throws UsernameNotFoundException không có tài khoản -> Spring báo "sai tên đăng nhập hoặc mật khẩu"
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        // orElseThrow: nếu Optional rỗng thì ném lỗi được tạo bởi lambda "() -> new ...".
        return userRepository.findByUsername(username)
                .map(AppUserPrincipal::from)          // có thì đổi entity -> principal
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }
}
