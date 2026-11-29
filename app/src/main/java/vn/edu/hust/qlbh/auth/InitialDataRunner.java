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
 * KHỞI TẠO DỮ LIỆU LẦN ĐẦU: chạy tự động một lần mỗi khi ứng dụng khởi động xong.
 *
 * - CSDL chưa có tài khoản nào -> tạo tài khoản từ biến môi trường APP_USERNAME / APP_PASSWORD.
 * - Chưa có PIN chủ -> tạo PIN từ APP_OWNER_PIN.
 * - Đã có rồi -> không làm gì (đổi biến môi trường sau này KHÔNG ghi đè mật khẩu cũ).
 *
 * Ví dụ triển khai cho quán lần đầu:
 *   APP_USERNAME=cuahang  APP_PASSWORD=...  APP_OWNER_PIN=...  -> chạy ứng dụng -> có tài khoản.
 *
 * Tại sao không ghi sẵn mật khẩu mặc định trong code? Vì code sẽ đưa lên GitHub, ai đọc cũng biết.
 * Nếu quên đặt biến môi trường, ứng dụng DỪNG và báo lỗi rõ ràng thay vì chạy với mật khẩu yếu.
 */
@Slf4j
// @Component: đánh dấu để Spring tự tạo đối tượng (giống @Service, dùng cho class "không phải nghiệp vụ").
@Component
@RequiredArgsConstructor
// implements ApplicationRunner: Spring tự gọi hàm run() sau khi khởi động xong.
public class InitialDataRunner implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final AppSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    /**
     * Tạo tài khoản đầu tiên và PIN chủ nếu chưa có.
     *
     * @param args tham số dòng lệnh (không dùng)
     * @throws IllegalStateException chưa đặt APP_PASSWORD hoặc APP_OWNER_PIN -> ứng dụng dừng
     */
    @Override
    // @Transactional: mọi lệnh ghi CSDL trong hàm nằm trong MỘT giao dịch – lỗi giữa chừng thì không lưu gì.
    @Transactional
    public void run(ApplicationArguments args) {
        // Bước 1: Chưa có tài khoản nào thì tạo.
        if (userRepository.count() == 0) {
            AppProperties.InitialUser cfg = props.initialUser();
            // StringUtils.hasText: true nếu chuỗi khác null và có ít nhất một ký tự không phải khoảng trắng.
            if (!StringUtils.hasText(cfg.password())) {
                throw new IllegalStateException(
                        "Chưa có tài khoản. Hãy đặt biến môi trường APP_PASSWORD (và APP_USERNAME) rồi chạy lại.");
            }
            AppUser user = new AppUser();
            user.setUsername(cfg.username());
            // Băm mật khẩu trước khi lưu – CSDL chỉ chứa chuỗi băm.
            user.setPasswordHash(passwordEncoder.encode(cfg.password()));
            userRepository.save(user);   // save() của entity mới -> câu INSERT
            log.info("Đã tạo tài khoản đăng nhập '{}'", cfg.username());
        }

        // Bước 2: Chưa có PIN chủ thì tạo.
        if (!settingRepository.existsById(AppSetting.OWNER_PIN_HASH)) {
            String pin = props.owner().pin();
            if (!StringUtils.hasText(pin)) {
                throw new IllegalStateException(
                        "Chưa có PIN chủ cửa hàng. Hãy đặt biến môi trường APP_OWNER_PIN rồi chạy lại.");
            }
            settingRepository.save(new AppSetting(AppSetting.OWNER_PIN_HASH, passwordEncoder.encode(pin)));
            log.info("Đã thiết lập PIN chủ cửa hàng");
        }
    }
}
