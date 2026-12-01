package vn.edu.hust.qlbh.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

/**
 * CẤU HÌNH BẢO MẬT (Spring Security): ai được vào trang nào, đăng nhập thế nào, ghi nhớ bao lâu.
 *
 * Cơ chế hiện tại (tạm thời cho demo – D01; thiết kế chính thức D15 làm sau demo):
 *   - Một tài khoản chung, đăng nhập bằng form (trang login.html).
 *   - Đăng nhập xong được giữ PHIÊN (session) + cookie "ghi nhớ đăng nhập" 30 ngày,
 *     để máy ở quán không phải đăng nhập lại liên tục.
 *   - Báo cáo doanh thu cần thêm PIN chủ (xem auth/OwnerPinInterceptor).
 *   - Bật chống CSRF: mọi yêu cầu POST/PUT/PATCH/DELETE phải kèm CSRF token
 *     (frontend lấy token qua GET /api/csrf – file static/js/api.js đã tự làm).
 *
 * CSRF là gì? Một trang web độc hại có thể lén gửi yêu cầu (ví dụ "huỷ đơn") tới ứng dụng
 * bằng cookie đăng nhập sẵn có trên trình duyệt. CSRF token là một mã bí mật chỉ trang của ta biết,
 * yêu cầu không có mã này sẽ bị từ chối.
 */
// @Configuration: class chứa cấu hình; các hàm @Bean bên trong tạo ra đối tượng cho Spring quản lý.
@Configuration
public class SecurityConfig {

    /** 30 ngày tính bằng giây: 30 ngày × 24 giờ × 60 phút × 60 giây. */
    private static final int REMEMBER_ME_SECONDS = 30 * 24 * 60 * 60;

    /**
     * Khai báo "chuỗi bộ lọc bảo mật": mọi yêu cầu HTTP đi qua chuỗi này trước khi tới controller.
     *
     * Spring tự truyền vào các tham số (gọi là "dependency injection" – tiêm phụ thuộc):
     *
     * @param http               công cụ để mô tả luật bảo mật
     * @param userDetailsService nơi lấy tài khoản từ CSDL (auth/DbUserDetailsService)
     * @param props              cấu hình app.* (lấy chuỗi bí mật cho "ghi nhớ đăng nhập")
     * @return bộ lọc đã cấu hình xong
     * @throws Exception theo khai báo của Spring Security (không cần xử lý)
     */
    // @Bean: giá trị trả về của hàm được Spring giữ lại và dùng (ở đây: bộ lọc bảo mật).
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   UserDetailsService userDetailsService,
                                                   AppProperties props) throws Exception {
        // Cú pháp "http.a(...).b(...)" gọi là "fluent API": gọi nối tiếp nhiều hàm cấu hình.
        // Bên trong mỗi hàm là một lambda "x -> x...." mô tả chi tiết phần đó.
        http
            // Bước 1: Phân quyền theo đường dẫn.
            .authorizeHttpRequests(auth -> auth
                // Các đường dẫn KHÔNG cần đăng nhập: trang đăng nhập, CSS/JS/ảnh, trang lỗi, lấy CSRF token.
                // "/assets/**", "/img/**": thư mục mà các công cụ build frontend (Vite, Vue CLI…) hay sinh ra (D19)
                //   -> màn hình đăng nhập của frontend tải được CSS/JS trước khi đăng nhập.
                // Nếu frontend là SPA có màn hình đăng nhập RIÊNG nằm trong index.html thì thêm "/" và "/index.html"
                //   vào danh sách này (dữ liệu vẫn an toàn vì mọi /api/** khác vẫn bắt buộc đăng nhập).
                .requestMatchers("/login.html", "/css/**", "/js/**", "/assets/**", "/img/**",
                                 "/favicon.ico", "/error", "/api/csrf")
                    .permitAll()
                // Mọi đường dẫn khác: bắt buộc đã đăng nhập.
                .anyRequest().authenticated())

            // Bước 2: Đăng nhập bằng form HTML.
            .formLogin(form -> form
                .loginPage("/login.html")          // trang hiển thị form
                .loginProcessingUrl("/login")       // form gửi POST tới đây, Spring tự kiểm tra mật khẩu
                .defaultSuccessUrl("/", true)       // đúng -> về trang chủ (bán hàng)
                .failureUrl("/login.html?error")    // sai -> quay lại trang đăng nhập kèm ?error
                .permitAll())

            // Bước 3: "Ghi nhớ đăng nhập" – cookie có hạn 30 ngày, tắt trình duyệt mở lại vẫn còn đăng nhập.
            .rememberMe(rm -> rm
                .key(props.security().rememberMeKey())   // chuỗi bí mật để ký cookie
                .tokenValiditySeconds(REMEMBER_ME_SECONDS)
                .userDetailsService(userDetailsService))

            // Bước 4: Đăng xuất.
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?logout"))

            // Bước 5: Khi CHƯA đăng nhập mà gọi API (/api/...) -> trả 401 thay vì chuyển hướng sang trang HTML.
            // Tại sao? JavaScript gọi API cần nhận mã 401 rõ ràng để tự chuyển về trang đăng nhập
            // (api.js làm việc này). Nếu Spring trả về nguyên trang HTML login, JS sẽ không hiểu.
            .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                request -> request.getRequestURI().startsWith("/api/")));

        // build(): "đóng gói" cấu hình thành bộ lọc thật.
        return http.build();
    }

    /**
     * Bộ mã hoá (băm) mật khẩu và PIN. Mật khẩu KHÔNG BAO GIỜ được lưu nguyên văn trong CSDL.
     *
     * Ví dụ: mật khẩu "demo123" được lưu thành "{bcrypt}$2a$10$Xyz..." (chuỗi băm một chiều).
     * Khi đăng nhập, Spring băm mật khẩu vừa gõ rồi so với chuỗi đã lưu.
     *
     * Tại sao dùng "DelegatingPasswordEncoder"? Nó ghi tên thuật toán ở đầu chuỗi ({bcrypt}),
     * sau này đổi thuật toán khác thì mật khẩu cũ vẫn kiểm tra được.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
