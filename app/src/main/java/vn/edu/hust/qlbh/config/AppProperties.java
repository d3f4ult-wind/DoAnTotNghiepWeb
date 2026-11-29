package vn.edu.hust.qlbh.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * ĐỌC CẤU HÌNH RIÊNG CỦA ỨNG DỤNG – khối "app:" trong src/main/resources/application.yml.
 *
 * Ví dụ trong application.yml:
 *   app:
 *     owner:
 *       unlock-minutes: 10
 * thì trong Java đọc được bằng: props.owner().unlockMinutes()  (= 10)
 *
 * Spring tự đổi tên kiểu "unlock-minutes" (gạch nối, trong YAML) thành "unlockMinutes" (Java).
 * Muốn dùng ở class nào thì "tiêm" (inject) AppProperties vào constructor của class đó.
 *
 * @param initialUser tài khoản tạo ở lần chạy đầu (khi CSDL chưa có tài khoản nào)
 * @param owner       cấu hình PIN chủ cửa hàng
 * @param report      cấu hình báo cáo
 * @param security    cấu hình bảo mật
 */
// prefix = "app": chỉ đọc các khoá bắt đầu bằng "app." trong application.yml
@ConfigurationProperties(prefix = "app")
public record AppProperties(InitialUser initialUser, Owner owner, Report report, Security security) {

    /**
     * app.initial-user.* – tài khoản đăng nhập tạo ở lần chạy đầu tiên.
     *
     * @param username tên đăng nhập (biến môi trường APP_USERNAME)
     * @param password mật khẩu (biến môi trường APP_PASSWORD) – không ghi thẳng vào file để khỏi lộ
     */
    public record InitialUser(String username, String password) {
    }

    /**
     * app.owner.* – PIN chủ cửa hàng (cơ chế tạm thời D01, sẽ thay bằng D15).
     *
     * @param pin            PIN lần đầu (biến môi trường APP_OWNER_PIN)
     * @param unlockMinutes  nhập PIN đúng thì xem báo cáo được trong bao nhiêu phút
     * @param maxPinAttempts sai PIN bao nhiêu lần thì bị khoá tạm
     */
    public record Owner(String pin, int unlockMinutes, int maxPinAttempts) {
    }

    /**
     * app.report.* – cấu hình báo cáo.
     *
     * @param slowMovingDays không bán được trong bao nhiêu ngày thì tính là "hàng bán chậm" (mặc định 30)
     */
    public record Report(int slowMovingDays) {
    }

    /**
     * app.security.* – bảo mật.
     *
     * @param rememberMeKey chuỗi bí mật dùng để ký cookie "ghi nhớ đăng nhập".
     *                      PHẢI đổi khi triển khai thật (biến môi trường APP_REMEMBER_ME_KEY),
     *                      nếu lộ chuỗi này người khác có thể giả cookie đăng nhập.
     */
    public record Security(String rememberMeKey) {
    }
}
