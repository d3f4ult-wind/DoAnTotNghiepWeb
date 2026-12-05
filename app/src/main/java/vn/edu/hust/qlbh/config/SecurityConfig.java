package vn.edu.hust.qlbh.config;

import vn.edu.hust.qlbh.auth.SessionUserRefreshFilter;
import vn.edu.hust.qlbh.auth.AppUserRepository;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import java.nio.charset.StandardCharsets;

/**
 * CẤU HÌNH BẢO MẬT (Spring Security): ai được gọi API nào, đăng nhập thế nào, ghi nhớ bao lâu.
 *
 * PHÂN QUYỀN THEO VAI TRÒ (D15) – TẤT CẢ luật nằm tập trung ở hàm securityFilterChain bên dưới:
 *   - Không cần đăng nhập : trang đăng nhập, file CSS/JS/ảnh, /api/csrf
 *   - Mọi vai trò         : /api/me/**, /api/session/** (xem mình là ai, đổi người bằng PIN)
 *   - Chỉ ADMIN           : /api/admin/** (quản lý tài khoản)
 *   - Chỉ OWNER (chủ)     : báo cáo; huỷ đơn; kiểm kê; thêm / sửa / ẩn nhóm hàng, nhà phân phối, sản phẩm, người bán
 *   - OWNER + STAFF       : mọi API nghiệp vụ còn lại (bán hàng, thu nợ, nhập hàng, xem sản phẩm / kho / đơn)
 *   => ADMIN KHÔNG gọi được API nghiệp vụ nào (đúng D15: admin chỉ quản lý tài khoản).
 *
 * Đăng nhập:
 *   - Form (trang login.html) + giữ PHIÊN + cookie "ghi nhớ đăng nhập" 30 ngày.
 *   - Trên máy dùng chung: đổi người bằng PIN (auth/AuthController.switchUser), không phải đăng xuất.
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

    // Tên vai trò dùng trong luật (Spring tự thêm tiền tố "ROLE_" khi so với quyền của người dùng).
    private static final String ADMIN = "ADMIN";
    private static final String OWNER = "OWNER";
    private static final String STAFF = "STAFF";

    /**
     * Khai báo "chuỗi bộ lọc bảo mật": mọi yêu cầu HTTP đi qua chuỗi này trước khi tới controller.
     *
     * Spring tự truyền vào các tham số (gọi là "dependency injection" – tiêm phụ thuộc):
     *
     * @param http                      công cụ để mô tả luật bảo mật
     * @param userDetailsService        nơi lấy tài khoản từ CSDL (auth/DbUserDetailsService)
     * @param props                     cấu hình app.* (lấy chuỗi bí mật cho "ghi nhớ đăng nhập")
     * @param securityContextRepository nơi lưu "ai đang đăng nhập" vào phiên (bean bên dưới)
     * @param appUserRepository         đọc lại tài khoản ở mỗi yêu cầu (SessionUserRefreshFilter)
     * @return bộ lọc đã cấu hình xong
     * @throws Exception theo khai báo của Spring Security (không cần xử lý)
     */
    // @Bean: giá trị trả về của hàm được Spring giữ lại và dùng (ở đây: bộ lọc bảo mật).
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   UserDetailsService userDetailsService,
                                                   AppProperties props,
                                                   SecurityContextRepository securityContextRepository,
                                                   AppUserRepository appUserRepository) throws Exception {
        // Cú pháp "http.a(...).b(...)" gọi là "fluent API": gọi nối tiếp nhiều hàm cấu hình.
        // Bên trong mỗi hàm là một lambda "x -> x...." mô tả chi tiết phần đó.
        http
            // Bước 1: PHÂN QUYỀN THEO ĐƯỜNG DẪN. Spring xét luật TỪ TRÊN XUỐNG, gặp luật khớp đầu tiên thì dừng
            //         -> luật cụ thể phải đặt TRƯỚC luật chung.
            .authorizeHttpRequests(auth -> auth
                // 1a. Không cần đăng nhập: trang đăng nhập, CSS/JS/ảnh, trang lỗi, lấy CSRF token.
                //     "/assets/**", "/img/**": thư mục mà công cụ build frontend (Vite, Vue CLI…) hay sinh ra (D19).
                //     Nếu frontend là SPA có màn hình đăng nhập RIÊNG nằm trong index.html thì thêm "/" và "/index.html"
                //     vào danh sách này (dữ liệu vẫn an toàn vì mọi /api/** khác vẫn bắt buộc đăng nhập).
                .requestMatchers("/login.html", "/css/**", "/js/**", "/assets/**", "/img/**",
                                 "/favicon.ico", "/error", "/api/csrf").permitAll()

                // 1b. Mọi vai trò (đã đăng nhập): xem mình là ai, tự đổi mật khẩu/PIN, đổi người bằng PIN.
                .requestMatchers("/api/me", "/api/me/**", "/api/session/**").authenticated()

                // 1c. Chỉ ADMIN: quản lý tài khoản.
                .requestMatchers("/api/admin/**").hasRole(ADMIN)

                // 1d. Chỉ CHỦ CỬA HÀNG.
                .requestMatchers("/api/reports/**").hasRole(OWNER)                             // báo cáo doanh thu, lợi nhuận…
                .requestMatchers(HttpMethod.POST, "/api/orders/*/cancel").hasRole(OWNER)       // huỷ đơn đã hoàn thành
                .requestMatchers(HttpMethod.POST, "/api/inventory/adjustments").hasRole(OWNER) // kiểm kê
                // Thêm / sửa / ẩn danh mục (POST, PUT, DELETE); xem (GET) thì nhân viên vẫn được.
                .requestMatchers(HttpMethod.POST, "/api/categories/**", "/api/suppliers/**", "/api/products/**", "/api/sellers/**").hasRole(OWNER)
                .requestMatchers(HttpMethod.PUT, "/api/categories/**", "/api/suppliers/**", "/api/products/**", "/api/sellers/**").hasRole(OWNER)
                .requestMatchers(HttpMethod.DELETE, "/api/categories/**", "/api/suppliers/**", "/api/products/**", "/api/sellers/**").hasRole(OWNER)

                // 1e. Mọi API nghiệp vụ còn lại: chủ cửa hàng + nhân viên (ADMIN thì KHÔNG).
                .requestMatchers("/api/**").hasAnyRole(OWNER, STAFF)

                // 1f. Các trang HTML còn lại: chỉ cần đã đăng nhập.
                .anyRequest().authenticated())

            // Bước 2: Đăng nhập bằng form HTML.
            .formLogin(form -> form
                .loginPage("/login.html")          // trang hiển thị form
                .loginProcessingUrl("/login")       // form gửi POST tới đây, Spring tự kiểm tra mật khẩu
                .defaultSuccessUrl("/", true)       // đúng -> về trang chủ (frontend tự chuyển ADMIN sang trang quản lý)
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

            // Bước 5: Dùng chung một "kho lưu phiên" với AuthController (để đổi người bằng PIN được ghi nhớ).
            .securityContext(sc -> sc.securityContextRepository(securityContextRepository))

            // Bước 6: Trả lỗi dạng JSON cho API thay vì trang HTML.
            .exceptionHandling(ex -> ex
                // 6a. CHƯA đăng nhập mà gọi /api/... -> 401 (api.js tự chuyển về trang đăng nhập).
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    request -> request.getRequestURI().startsWith("/api/"))
                // 6b. Đã đăng nhập nhưng KHÔNG ĐỦ QUYỀN -> 403 + JSON {code: "FORBIDDEN"}.
                .accessDeniedHandler(jsonAccessDeniedHandler()));

        // Bước 7: Đọc lại tài khoản ở mỗi yêu cầu, NGAY TRƯỚC bước xét quyền (AuthorizationFilter):
        //         tài khoản bị khoá -> đăng xuất ngay; đổi vai trò -> có hiệu lực ngay (D22).
        http.addFilterBefore(new SessionUserRefreshFilter(appUserRepository, securityContextRepository),
                AuthorizationFilter.class);

        // build(): "đóng gói" cấu hình thành bộ lọc thật.
        return http.build();
    }

    /**
     * Xử lý "không đủ quyền" (403):
     *   - Gọi API (/api/...) -> JSON cùng khuôn với lỗi nghiệp vụ: {"code":"FORBIDDEN","message":"...","details":null}
     *     để frontend hiển thị thông báo, ví dụ nhân viên mở trang báo cáo.
     *   - Thiếu / sai CSRF token cũng ra 403 nhưng KHÔNG kèm code -> api.js tự lấy token mới và thử lại.
     *     Vì vậy chỉ gắn code FORBIDDEN khi lỗi không phải do CSRF.
     *   - Trang HTML -> xử lý mặc định của Spring.
     */
    private static AccessDeniedHandler jsonAccessDeniedHandler() {
        AccessDeniedHandler fallback = new AccessDeniedHandlerImpl();
        // Lambda (request, response, ex) -> {...}: cài đặt nhanh interface AccessDeniedHandler (chỉ có 1 hàm).
        return (request, response, ex) -> {
            boolean isApi = request.getRequestURI().startsWith("/api/");
            boolean isCsrf = ex instanceof org.springframework.security.web.csrf.CsrfException;
            if (!isApi || isCsrf) {
                if (isApi) {
                    response.sendError(HttpStatus.FORBIDDEN.value());   // 403 không kèm code -> api.js thử lại
                } else {
                    fallback.handle(request, response, ex);
                }
                return;
            }
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(
                    "{\"code\":\"FORBIDDEN\",\"message\":\"Bạn không có quyền thực hiện thao tác này\",\"details\":null}");
        };
    }

    /**
     * "Kho lưu phiên": lưu thông tin người đang đăng nhập vào HttpSession (phiên trên máy chủ).
     * Khai báo thành bean để dùng chung giữa Spring Security và AuthController (đổi người bằng PIN).
     */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /**
     * Bộ mã hoá (băm) mật khẩu và PIN. Mật khẩu / PIN KHÔNG BAO GIỜ được lưu nguyên văn trong CSDL.
     *
     * Ví dụ: mật khẩu "me123" được lưu thành "{bcrypt}$2a$10$Xyz..." (chuỗi băm một chiều).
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
