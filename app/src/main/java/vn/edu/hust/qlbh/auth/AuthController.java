package vn.edu.hust.qlbh.auth;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

/**
 * CONTROLLER Đăng nhập / phiên / PIN chủ.
 *
 * Controller là gì? Lớp nhận yêu cầu HTTP từ frontend, kiểm tra dữ liệu vào, gọi Service,
 * rồi trả kết quả (Spring tự đổi thành JSON). Controller KHÔNG chứa nghiệp vụ.
 *
 * Lưu ý: POST /login và POST /logout do Spring Security tự xử lý (config/SecurityConfig),
 * không nằm ở đây.
 *
 * API (chi tiết: docs/frontendInstruction.md mục 4.1, 4.2):
 *   GET  /api/csrf          lấy CSRF token
 *   GET  /api/me            người đang đăng nhập
 *   POST /api/owner/unlock  nhập PIN chủ
 *   POST /api/owner/lock    khoá lại
 */
// @RestController: controller trả về DỮ LIỆU (JSON), không trả về trang HTML.
@RestController
// @RequestMapping("/api"): mọi đường dẫn trong class đều bắt đầu bằng /api.
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final OwnerPinService ownerPinService;

    /**
     * Trả về CSRF token để frontend gửi kèm các yêu cầu POST/PUT/PATCH/DELETE.
     * (Giải thích CSRF: config/SecurityConfig.)
     *
     * Ví dụ trả về: {"headerName":"X-CSRF-TOKEN","parameterName":"_csrf","token":"a1b2..."}
     *
     * @param token Spring Security tự truyền token của phiên hiện tại vào
     */
    // @GetMapping("/csrf"): xử lý yêu cầu GET /api/csrf
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        // Map.of(k1, v1, k2, v2, ...): tạo nhanh một Map cố định -> thành JSON object.
        return Map.of(
                "headerName", token.getHeaderName(),
                "parameterName", token.getParameterName(),
                "token", token.getToken());
    }

    /**
     * Thông tin người đang đăng nhập.
     *
     * Ví dụ trả về: {"username":"demo","ownerUnlocked":false}
     *
     * @param auth    thông tin đăng nhập hiện tại (Spring Security tự truyền)
     * @param session phiên hiện tại (để biết đã nhập PIN chưa)
     */
    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth, HttpSession session) {
        return Map.of(
                "username", auth.getName(),
                "ownerUnlocked", ownerPinService.isUnlocked(session));
    }

    /**
     * Dữ liệu gửi lên khi nhập PIN: {"pin":"1234"}.
     * @NotBlank: bắt buộc có và không được toàn khoảng trắng.
     */
    public record PinRequest(@NotBlank String pin) {
    }

    /**
     * Nhập PIN chủ để mở khoá báo cáo.
     *
     * Ví dụ: POST /api/owner/unlock {"pin":"1234"} -> {"unlockedUntil":"2026-11-29T13:10:00Z"}
     *
     * @param req     body JSON (@RequestBody: đổi JSON thành PinRequest; @Valid: kiểm tra @NotBlank)
     * @param session phiên hiện tại
     * @throws vn.edu.hust.qlbh.common.ApiException PIN_INVALID (403), PIN_BLOCKED (429)
     */
    @PostMapping("/owner/unlock")
    public Map<String, Instant> unlock(@Valid @RequestBody PinRequest req, HttpSession session) {
        return Map.of("unlockedUntil", ownerPinService.unlock(session, req.pin()));
    }

    /** Khoá lại báo cáo ngay. Trả về rỗng (HTTP 200). */
    @PostMapping("/owner/lock")
    public void lock(HttpSession session) {
        ownerPinService.lock(session);
    }
}
