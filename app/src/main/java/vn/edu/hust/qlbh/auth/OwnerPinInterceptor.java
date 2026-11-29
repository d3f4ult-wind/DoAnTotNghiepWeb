package vn.edu.hust.qlbh.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * BỘ CHẶN API BÁO CÁO: chạy TRƯỚC mọi controller ở /api/reports/** (đăng ký trong config/WebConfig).
 *
 * Chưa nhập PIN chủ (hoặc đã hết hạn) -> trả ngay 403 kèm code PIN_REQUIRED, controller không được chạy.
 * Frontend nhận PIN_REQUIRED thì hiện hộp nhập PIN (hàm Api.withOwnerPin trong api.js).
 *
 * Tại sao dùng interceptor thay vì kiểm tra trong từng hàm báo cáo?
 *   Viết một chỗ, áp dụng cho mọi báo cáo – thêm báo cáo mới cũng tự được bảo vệ, không sợ quên.
 */
@Component
@RequiredArgsConstructor
public class OwnerPinInterceptor implements HandlerInterceptor {

    private final OwnerPinService ownerPinService;

    /**
     * Chạy trước controller.
     *
     * @return true = cho đi tiếp tới controller; false = dừng lại (đã tự ghi phản hồi lỗi)
     * @throws Exception lỗi ghi phản hồi (hiếm gặp)
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // getSession(false): lấy phiên hiện có, KHÔNG tạo phiên mới nếu chưa có (trả null).
        if (ownerPinService.isUnlocked(request.getSession(false))) {
            return true;
        }
        // Tự viết phản hồi JSON lỗi (ở đây chưa qua GlobalExceptionHandler nên phải tự làm).
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);               // 403
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);         // "application/json"
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());      // để hiển thị đúng tiếng Việt
        response.getWriter().write(
                "{\"code\":\"PIN_REQUIRED\",\"message\":\"Cần nhập PIN chủ cửa hàng\",\"details\":null}");
        return false;
    }
}
