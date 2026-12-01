package vn.edu.hust.qlbh.auth;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.config.AppProperties;

import java.time.Instant;
import java.util.List;

/**
 * ĐỔI NGƯỜI BẰNG PIN trên máy dùng chung tại quán (quyết định D15).
 *
 * Bối cảnh: 3 người thay nhau bán trên 1 PC; đông khách không thể đăng xuất / đăng nhập liên tục.
 * Cách làm: máy đã đăng nhập sẵn (bằng tài khoản bất kỳ); muốn đổi người thì bấm tên mình + gõ PIN 4–6 số
 * -> phiên làm việc chuyển sang tài khoản đó (đơn bán sau đó ghi tên người này).
 *
 * An toàn:
 *   - Chỉ gọi được khi ĐÃ đăng nhập (người ngoài Internet không thể chỉ dùng PIN để vào).
 *   - Không đổi sang ADMIN được (ADMIN chỉ đăng nhập bằng mật khẩu).
 *   - Sai PIN quá app.pin.max-attempts lần (mặc định 5) -> khoá tính năng đổi người app.pin.block-minutes phút
 *     (mặc định 5) trong phiên này – chống đoán mò PIN 4 số.
 *
 * Phần "đổi phiên đăng nhập" (SecurityContext) nằm ở AuthController.switchUser; class này chỉ kiểm tra PIN.
 */
@Service
@RequiredArgsConstructor
public class UserSwitchService {

    // Tên các "ngăn" lưu trong session (phiên làm việc trên máy chủ, mỗi trình duyệt một phiên).
    static final String FAILED_ATTEMPTS = "PIN_SWITCH_FAILED";
    static final String BLOCKED_UNTIL = "PIN_SWITCH_BLOCKED_UNTIL";

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    /**
     * Danh sách người có thể đổi sang (để frontend hiện các nút "Bố", "Mẹ", "Con gái", "Nhân viên A").
     * Chỉ gồm tài khoản đang hoạt động, không phải ADMIN, đã đặt PIN.
     */
    @Transactional(readOnly = true)
    public List<AuthDtos.SwitchableUser> switchableUsers() {
        return userRepository.findByActiveTrueAndRoleNotAndPinHashIsNotNullOrderByIdAsc(Role.ADMIN).stream()
                .map(u -> new AuthDtos.SwitchableUser(u.getId(), u.getDisplayName(), u.getRole()))
                .toList();
    }

    /**
     * Kiểm tra PIN của người muốn đổi sang.
     *
     * Ví dụ: verify(session, 3, "2222") -> trả về thông tin tài khoản "Mẹ" nếu PIN đúng.
     *
     * @param session phiên hiện tại (để đếm số lần sai)
     * @param userId  tài khoản muốn đổi sang
     * @param pin     PIN người dùng gõ
     * @return thông tin đăng nhập của người đó (để AuthController đặt vào phiên)
     * @throws ApiException PIN_BLOCKED (429) đang bị khoá; PIN_INVALID (403) sai PIN hoặc tài khoản không hợp lệ
     */
    @Transactional(readOnly = true)
    public AppUserPrincipal verify(HttpSession session, Long userId, String pin) {
        // Bước 1: Đang bị khoá do sai nhiều lần -> từ chối ngay, không kiểm tra PIN.
        // getAttribute trả về Object nên phải "ép kiểu" (Instant) sang đúng kiểu đã lưu.
        Instant blockedUntil = (Instant) session.getAttribute(BLOCKED_UNTIL);
        if (blockedUntil != null && Instant.now().isBefore(blockedUntil)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "PIN_BLOCKED",
                    "Nhập sai PIN quá nhiều lần, vui lòng thử lại sau ít phút");
        }

        // Bước 2: Tìm tài khoản hợp lệ: tồn tại, đang hoạt động, không phải ADMIN, có PIN.
        // .filter(...): giữ lại nếu thoả điều kiện, không thoả thì Optional thành rỗng.
        AppUser target = userRepository.findById(userId)
                .filter(AppUser::isActive)
                .filter(u -> u.getRole() != Role.ADMIN && u.getPinHash() != null)
                .orElse(null);

        // Bước 3: So khớp PIN. Tài khoản không hợp lệ cũng báo chung "PIN không đúng"
        // (không tiết lộ tài khoản nào tồn tại) và cũng bị đếm là một lần sai.
        if (target == null || pin == null || !passwordEncoder.matches(pin, target.getPinHash())) {
            registerFailure(session);
            throw new ApiException(HttpStatus.FORBIDDEN, "PIN_INVALID", "PIN không đúng");
        }

        // Bước 4: Đúng -> xoá bộ đếm sai, trả về thông tin đăng nhập.
        session.removeAttribute(FAILED_ATTEMPTS);
        return AppUserPrincipal.from(target);
    }

    /** Tăng bộ đếm sai PIN; đủ số lần cho phép thì khoá tạm. */
    private void registerFailure(HttpSession session) {
        // Integer (chữ hoa) có thể null, int (chữ thường) thì không.
        Integer previous = (Integer) session.getAttribute(FAILED_ATTEMPTS);
        int failed = (previous == null ? 0 : previous) + 1;
        if (failed >= props.pin().maxAttempts()) {
            session.setAttribute(BLOCKED_UNTIL, Instant.now().plusSeconds(props.pin().blockMinutes() * 60L));
            session.removeAttribute(FAILED_ATTEMPTS);
        } else {
            session.setAttribute(FAILED_ATTEMPTS, failed);
        }
    }
}
