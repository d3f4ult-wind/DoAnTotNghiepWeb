package vn.edu.hust.qlbh.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.auth.AuthDtos.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * CONTROLLER Đăng nhập / phiên làm việc / người đang dùng.
 *
 * Controller là gì? Lớp nhận yêu cầu HTTP từ frontend, kiểm tra dữ liệu vào, gọi Service,
 * rồi trả kết quả (Spring tự đổi thành JSON). Controller KHÔNG chứa nghiệp vụ.
 *
 * Lưu ý: POST /login (đăng nhập bằng mật khẩu) và POST /logout do Spring Security tự xử lý
 * (config/SecurityConfig), không nằm ở đây.
 *
 * API (chi tiết: docs/frontendInstruction.md mục 4.1, 4.2):
 *   GET  /api/csrf             lấy CSRF token (không cần đăng nhập)
 *   GET  /api/me               người đang dùng
 *   POST /api/me/password      tự đổi mật khẩu
 *   POST /api/me/pin           tự đổi PIN
 *   GET  /api/session/users    danh sách người có thể đổi sang trên máy chung
 *   POST /api/session/switch   đổi người bằng PIN
 *   POST /api/owner/unlock, /api/owner/lock  – CHỈ ĐỂ TƯƠNG THÍCH frontend cũ (D01), sẽ xoá
 */
// @RestController: controller trả về DỮ LIỆU (JSON), không trả về trang HTML.
@RestController
// @RequestMapping("/api"): mọi đường dẫn trong class đều bắt đầu bằng /api.
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final UserSwitchService userSwitchService;
    private final AccountService accountService;
    /** Nơi lưu "ai đang đăng nhập" vào phiên (bean khai báo ở config/SecurityConfig). */
    private final SecurityContextRepository securityContextRepository;

    /**
     * Trả về CSRF token để frontend gửi kèm các yêu cầu POST/PUT/PATCH/DELETE.
     * (Giải thích CSRF: config/SecurityConfig.)
     *
     * Ví dụ trả về: {"headerName":"X-CSRF-TOKEN","parameterName":"_csrf","token":"a1b2..."}
     *
     * @param token Spring Security tự truyền token của phiên hiện tại vào
     */
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        // Map.of(k1, v1, k2, v2, ...): tạo nhanh một Map cố định -> thành JSON object.
        return Map.of(
                "headerName", token.getHeaderName(),
                "parameterName", token.getParameterName(),
                "token", token.getToken());
    }

    /**
     * Người đang dùng ứng dụng (sau đăng nhập hoặc sau khi đổi người).
     *
     * Ví dụ: {"userId":3,"username":"me","displayName":"Mẹ","role":"OWNER","sellerId":2,"ownerUnlocked":true}
     *
     * @param me người đang đăng nhập – @AuthenticationPrincipal: Spring Security tự lấy từ phiên và truyền vào
     */
    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal AppUserPrincipal me) {
        return MeResponse.from(me);
    }

    /** POST /api/me/password – tự đổi mật khẩu. Trả 204. @throws ApiException WRONG_PASSWORD (400) */
    @PostMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal AppUserPrincipal me,
                               @Valid @RequestBody ChangePasswordRequest req) {
        accountService.changeOwnPassword(me.userId(), req.currentPassword(), req.newPassword());
    }

    /** POST /api/me/pin – tự đổi PIN. Trả 204. @throws ApiException WRONG_PASSWORD (400), PIN_NOT_ALLOWED (400) */
    @PostMapping("/me/pin")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePin(@AuthenticationPrincipal AppUserPrincipal me,
                          @Valid @RequestBody ChangePinRequest req) {
        accountService.changeOwnPin(me.userId(), req.currentPassword(), req.newPin());
    }

    /**
     * Danh sách người có thể đổi sang trên máy chung.
     * Ví dụ: [{"userId":2,"displayName":"Bố","role":"OWNER"}, {"userId":3,"displayName":"Mẹ","role":"OWNER"}, ...]
     */
    @GetMapping("/session/users")
    public List<SwitchableUser> switchableUsers() {
        return userSwitchService.switchableUsers();
    }

    /**
     * ĐỔI NGƯỜI BẰNG PIN: kiểm tra PIN rồi thay "người đang đăng nhập" trong phiên hiện tại.
     *
     * Ví dụ: đang là "Bố", gửi {"userId":3,"pin":"2222"} -> từ giờ phiên này là "Mẹ"; trả về MeResponse của Mẹ.
     *
     * Cách hoạt động (Spring Security):
     *   - SecurityContext = "hộp" chứa thông tin người đang đăng nhập của yêu cầu hiện tại.
     *   - Tạo hộp mới chứa người mới -> đặt vào SecurityContextHolder (cho yêu cầu này)
     *     -> lưu vào phiên bằng securityContextRepository (cho các yêu cầu sau).
     *
     * Lưu ý: cookie "ghi nhớ đăng nhập" vẫn của người đăng nhập bằng mật khẩu ban đầu; khi phiên hết hạn
     * (12 giờ) và trình duyệt tự đăng nhập lại bằng cookie thì sẽ là người đó.
     *
     * @throws vn.edu.hust.qlbh.common.ApiException PIN_INVALID (403), PIN_BLOCKED (429)
     */
    @PostMapping("/session/switch")
    public MeResponse switchUser(@Valid @RequestBody SwitchRequest req,
                                 HttpServletRequest request, HttpServletResponse response) {
        // Bước 1: Kiểm tra PIN (sai -> ném lỗi, phiên giữ nguyên người cũ).
        AppUserPrincipal target = userSwitchService.verify(request.getSession(), req.userId(), req.pin());

        // Bước 2: Tạo thông tin đăng nhập mới. authenticated(...): đánh dấu "đã xác thực"
        // (tham số giữa là mật khẩu – để null vì không cần giữ lại).
        UsernamePasswordAuthenticationToken auth =
                UsernamePasswordAuthenticationToken.authenticated(target, null, target.getAuthorities());

        // Bước 3: Đặt vào SecurityContext mới và lưu vào phiên.
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return MeResponse.from(target);
    }

    // ===================== TƯƠNG THÍCH FRONTEND CŨ (D01) – sẽ xoá =====================
    // Frontend hiện tại (reports.js) còn gọi 2 API này. Từ D15, báo cáo dựa vào VAI TRÒ (chỉ OWNER),
    // không còn "PIN chủ mở khoá". Giữ tạm để giao diện không lỗi; xoá khi frontend cập nhật.

    /** @deprecated D15: báo cáo theo vai trò. Trả về như "đã mở khoá" nếu là OWNER, ngược lại 403. */
    @Deprecated
    @PostMapping("/owner/unlock")
    public Map<String, Instant> legacyUnlock(@AuthenticationPrincipal AppUserPrincipal me) {
        if (me.role() != Role.OWNER) {
            throw new vn.edu.hust.qlbh.common.ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN",
                    "Chỉ chủ cửa hàng được xem báo cáo");
        }
        return Map.of("unlockedUntil", Instant.now().plusSeconds(12 * 3600));
    }

    /** @deprecated D15: không còn khoá báo cáo bằng PIN. Không làm gì, trả 204. */
    @Deprecated
    @PostMapping("/owner/lock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void legacyLock() {
        // cố ý để trống
    }
}
