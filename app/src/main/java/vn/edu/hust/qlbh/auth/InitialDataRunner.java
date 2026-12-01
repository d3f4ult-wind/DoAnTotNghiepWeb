package vn.edu.hust.qlbh.auth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import vn.edu.hust.qlbh.config.AppProperties;

/**
 * KHỞI TẠO TÀI KHOẢN LẦN ĐẦU: chạy tự động một lần mỗi khi ứng dụng khởi động xong.
 *
 * - CSDL chưa có tài khoản nào -> tạo tài khoản ADMIN từ biến môi trường APP_USERNAME (mặc định "admin")
 *   và APP_PASSWORD. Sau đó ADMIN đăng nhập và tạo tài khoản cho bố, mẹ, chị con gái (vai trò OWNER).
 * - Đã có tài khoản -> không làm gì (đổi biến môi trường sau này KHÔNG ghi đè mật khẩu cũ).
 * - Chế độ demo: V902__demo_users.sql đã tạo sẵn tài khoản nên bước này bỏ qua.
 *
 * Tại sao không ghi sẵn mật khẩu mặc định trong code? Vì code đưa lên GitHub, ai đọc cũng biết.
 * Nếu quên đặt APP_PASSWORD, ứng dụng DỪNG và báo lỗi rõ ràng thay vì chạy với mật khẩu yếu.
 */
@Slf4j
// @Component: đánh dấu để Spring tự tạo đối tượng (giống @Service, dùng cho class "không phải nghiệp vụ").
@Component
@RequiredArgsConstructor
// implements ApplicationRunner: Spring tự gọi hàm run() sau khi khởi động xong.
public class InitialDataRunner implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    /**
     * Tạo tài khoản ADMIN đầu tiên nếu CSDL chưa có tài khoản nào.
     *
     * @param args tham số dòng lệnh (không dùng)
     * @throws IllegalStateException chưa đặt APP_PASSWORD -> ứng dụng dừng
     */
    @Override
    // @Transactional: mọi lệnh ghi CSDL trong hàm nằm trong MỘT giao dịch – lỗi giữa chừng thì không lưu gì.
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;   // đã có tài khoản -> không làm gì
        }
        AppProperties.InitialUser cfg = props.initialUser();
        // StringUtils.hasText: true nếu chuỗi khác null và có ít nhất một ký tự không phải khoảng trắng.
        if (cfg == null || !StringUtils.hasText(cfg.password())) {
            throw new IllegalStateException(
                    "Chưa có tài khoản nào. Hãy đặt biến môi trường APP_PASSWORD (và APP_USERNAME) rồi chạy lại.");
        }
        AppUser admin = new AppUser();
        admin.setUsername(cfg.username());
        admin.setDisplayName("Quản trị viên");
        admin.setRole(Role.ADMIN);
        // Băm mật khẩu trước khi lưu – CSDL chỉ chứa chuỗi băm.
        admin.setPasswordHash(passwordEncoder.encode(cfg.password()));
        userRepository.save(admin);   // save() của entity mới -> câu INSERT
        log.info("Đã tạo tài khoản ADMIN '{}'. Hãy đăng nhập và tạo tài khoản cho chủ cửa hàng.", cfg.username());
    }
}
