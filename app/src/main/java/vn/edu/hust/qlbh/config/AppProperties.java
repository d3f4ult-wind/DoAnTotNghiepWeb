package vn.edu.hust.qlbh.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * ĐỌC CẤU HÌNH RIÊNG CỦA ỨNG DỤNG – khối "app:" trong src/main/resources/application.yml.
 *
 * Ví dụ trong application.yml:
 *   app:
 *     pin:
 *       max-attempts: 5
 * thì trong Java đọc được bằng: props.pin().maxAttempts()  (= 5)
 *
 * Spring tự đổi tên kiểu "max-attempts" (gạch nối, trong YAML) thành "maxAttempts" (Java).
 * Muốn dùng ở class nào thì "tiêm" (inject) AppProperties vào constructor của class đó.
 *
 * @param initialUser tài khoản ADMIN tạo ở lần chạy đầu (khi CSDL chưa có tài khoản nào)
 * @param pin         cấu hình đổi người bằng PIN (D15)
 * @param report      cấu hình báo cáo
 * @param security    cấu hình bảo mật
 */
// prefix = "app": chỉ đọc các khoá bắt đầu bằng "app." trong application.yml
@ConfigurationProperties(prefix = "app")
public record AppProperties(InitialUser initialUser, Pin pin, Report report, Security security, Shop shop) {

    /**
     * app.initial-user.* – tài khoản ADMIN tạo ở lần chạy đầu tiên (auth/InitialDataRunner).
     *
     * @param username tên đăng nhập (biến môi trường APP_USERNAME, mặc định "admin")
     * @param password mật khẩu (biến môi trường APP_PASSWORD) – không ghi thẳng vào file để khỏi lộ
     */
    public record InitialUser(String username, String password) {
    }

    /**
     * app.pin.* – chống đoán mò PIN khi đổi người (auth/UserSwitchService).
     *
     * @param maxAttempts  sai PIN bao nhiêu lần liên tiếp thì bị khoá tạm
     * @param blockMinutes khoá tạm bao nhiêu phút
     */
    public record Pin(int maxAttempts, int blockMinutes) {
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

    /**
     * app.shop.* – thông tin hộ kinh doanh in ở phần đầu sổ doanh thu mẫu S1a-HKD (F16, report/ExcelExportService).
     * Đặt bằng biến môi trường khi triển khai (APP_SHOP_NAME, APP_SHOP_ADDRESS, APP_SHOP_TAX_CODE, APP_SHOP_LOCATION).
     * Để trống thì trên sổ in dòng chấm "......" để chủ cửa hàng tự ghi tay (D20).
     *
     * @param name     tên hộ / cá nhân kinh doanh
     * @param address  địa chỉ (theo đăng ký)
     * @param taxCode  mã số thuế
     * @param location địa điểm kinh doanh (thường trùng địa chỉ cửa hàng)
     */
    public record Shop(String name, String address, String taxCode, String location) {
    }
}
