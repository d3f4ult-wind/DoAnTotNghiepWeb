package vn.edu.hust.qlbh.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * KIỂM TRA LẠI TÀI KHOẢN Ở MỖI YÊU CẦU (D22) – để thay đổi của ADMIN có hiệu lực NGAY.
 *
 * Vấn đề trước đây: thông tin người dùng được lưu trong phiên lúc đăng nhập. ADMIN khoá tài khoản một nhân viên
 * vừa nghỉ việc, nhưng phiên đang mở của nhân viên đó vẫn dùng được tới 12 giờ; đổi vai trò cũng phải đăng nhập lại.
 *
 * Cách làm: trước khi xét quyền, đọc lại tài khoản từ CSDL (1 câu SELECT theo khoá chính – rất nhanh):
 *   - Tài khoản bị khoá / bị xoá  -> huỷ phiên + xoá cookie "ghi nhớ đăng nhập",
 *                                    API trả 401 {"code":"ACCOUNT_DISABLED"}, trang HTML chuyển về đăng nhập.
 *   - Vai trò / tên / mật khẩu đổi -> cập nhật thông tin trong phiên (không phải đăng nhập lại).
 *
 * "OncePerRequestFilter": bộ lọc Spring đảm bảo chỉ chạy MỘT lần cho mỗi yêu cầu HTTP.
 * KHÔNG đánh dấu @Component (nếu có, Spring Boot sẽ gắn nó thêm một lần nữa bên ngoài chuỗi bảo mật);
 * SecurityConfig tự tạo và gắn vào đúng chỗ (ngay trước bước xét quyền).
 */
@RequiredArgsConstructor
public class SessionUserRefreshFilter extends OncePerRequestFilter {

    private final AppUserRepository userRepository;
    private final SecurityContextRepository securityContextRepository;

    /** Không kiểm tra với file tĩnh (CSS, JS, ảnh) – không cần và tránh truy vấn CSDL thừa. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/assets/")
                || uri.startsWith("/img/") || uri.equals("/favicon.ico");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        // Bước 1: Chỉ xử lý khi đã đăng nhập bằng tài khoản của hệ thống.
        if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal current) {
            // Bước 2: Đọc lại tài khoản từ CSDL.
            Optional<AppUser> fromDb = userRepository.findById(current.userId());
            // Bước 3a: Bị khoá / không còn -> đăng xuất cưỡng bức.
            if (fromDb.isEmpty() || !fromDb.get().isActive()) {
                forceLogout(request, response);
                return;   // dừng, không cho yêu cầu đi tiếp
            }
            // Bước 3b: Thông tin đã đổi (record so sánh TẤT CẢ các trường) -> cập nhật phiên.
            AppUserPrincipal fresh = AppUserPrincipal.from(fromDb.get());
            if (!fresh.equals(current)) {
                SecurityContext ctx = SecurityContextHolder.createEmptyContext();
                ctx.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        fresh, null, fresh.getAuthorities()));
                SecurityContextHolder.setContext(ctx);
                securityContextRepository.saveContext(ctx, request, response);
            }
        }
        // Bước 4: Cho yêu cầu đi tiếp (tới bước xét quyền rồi tới controller).
        chain.doFilter(request, response);
    }

    /** Huỷ phiên, xoá cookie ghi nhớ đăng nhập, trả 401 (API) hoặc chuyển về trang đăng nhập (trang HTML). */
    private static void forceLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);   // false = không tạo phiên mới nếu chưa có
        if (session != null) {
            session.invalidate();
        }
        Cookie rememberMe = new Cookie("remember-me", "");   // tên cookie mặc định của Spring Security
        rememberMe.setMaxAge(0);                              // 0 = xoá ngay
        rememberMe.setPath("/");
        response.addCookie(rememberMe);

        if (request.getRequestURI().startsWith("/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write("{\"code\":\"ACCOUNT_DISABLED\","
                    + "\"message\":\"Tài khoản đã bị khoá. Liên hệ quản trị viên.\",\"details\":null}");
        } else {
            response.sendRedirect("/login.html?disabled");
        }
    }
}
