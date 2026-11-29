package vn.edu.hust.qlbh.auth;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.config.AppProperties;

import java.time.Instant;

/**
 * PIN CHỦ CỬA HÀNG – mở khoá xem báo cáo doanh thu trong một thời gian ngắn.
 * (Cơ chế TẠM THỜI theo D01 cho bản demo. Theo D15: báo cáo chỉ dành cho vai trò OWNER,
 *  còn PIN sẽ dùng để đổi người nhanh trên máy chung.)
 *
 * Cách hoạt động – trạng thái lưu trong SESSION (phiên đăng nhập trên máy chủ, mỗi trình duyệt một phiên):
 *   - Nhập PIN đúng -> ghi "mở khoá đến lúc X" (mặc định 10 phút).
 *   - Nhập sai -> tăng bộ đếm; sai 5 lần -> khoá 5 phút (chống đoán mò PIN 4 số).
 *
 * Ví dụ: chị con gái nhập PIN lúc 20:00 -> xem báo cáo được tới 20:10, sau đó phải nhập lại.
 */
@Service
@RequiredArgsConstructor
public class OwnerPinService {

    // Tên các "ngăn" lưu trong session. Không ghi "private" -> chỉ các class cùng package dùng được.
    static final String UNLOCKED_UNTIL = "OWNER_UNLOCKED_UNTIL";
    static final String FAILED_ATTEMPTS = "OWNER_PIN_FAILED";
    static final String BLOCKED_UNTIL = "OWNER_PIN_BLOCKED_UNTIL";

    /** Thời gian khoá khi sai PIN quá nhiều: 5 phút = 300 giây. */
    private static final long BLOCK_SECONDS = 5 * 60;

    private final AppSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    /**
     * Kiểm tra PIN và mở khoá báo cáo cho phiên hiện tại.
     *
     * Ví dụ: unlock(session, "1234") -> trả về thời điểm hết hạn, ví dụ 2026-11-29T13:10:00Z
     *
     * @param session phiên đăng nhập hiện tại (Spring tự truyền vào từ controller)
     * @param pin     PIN người dùng gõ
     * @return thời điểm hết hiệu lực mở khoá (Instant = một thời điểm tuyệt đối theo giờ UTC)
     * @throws ApiException PIN_BLOCKED (429) đang bị khoá; PIN_INVALID (403) sai PIN
     */
    public Instant unlock(HttpSession session, String pin) {
        // Bước 1: Đang bị khoá do sai nhiều lần -> từ chối ngay, không kiểm tra PIN.
        // getAttribute trả về Object nên phải "ép kiểu" (Instant) sang đúng kiểu đã lưu.
        Instant blockedUntil = (Instant) session.getAttribute(BLOCKED_UNTIL);
        if (blockedUntil != null && Instant.now().isBefore(blockedUntil)) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "PIN_BLOCKED",
                    "Nhập sai PIN quá nhiều lần, vui lòng thử lại sau ít phút");
        }

        // Bước 2: Lấy PIN chủ (đã băm) từ bảng app_setting.
        // .map(AppSetting::getSettingValue): nếu có thì lấy ra trường settingValue.
        // "AppSetting::getSettingValue" là "tham chiếu hàm" – viết gọn của lambda s -> s.getSettingValue().
        String hash = settingRepository.findById(AppSetting.OWNER_PIN_HASH)
                .map(AppSetting::getSettingValue)
                .orElseThrow(() -> new IllegalStateException("Chưa thiết lập PIN chủ cửa hàng"));

        // Bước 3: So khớp. passwordEncoder.matches(gốc, băm) băm chuỗi gốc rồi so với chuỗi đã lưu.
        if (pin == null || !passwordEncoder.matches(pin, hash)) {
            // Sai -> tăng bộ đếm. Integer (chữ hoa) có thể null, int (chữ thường) thì không.
            Integer previous = (Integer) session.getAttribute(FAILED_ATTEMPTS);
            int failed = (previous == null ? 0 : previous) + 1;
            session.setAttribute(FAILED_ATTEMPTS, failed);
            // Đủ số lần sai cho phép -> khoá 5 phút và đặt lại bộ đếm.
            if (failed >= props.owner().maxPinAttempts()) {
                session.setAttribute(BLOCKED_UNTIL, Instant.now().plusSeconds(BLOCK_SECONDS));
                session.removeAttribute(FAILED_ATTEMPTS);
            }
            throw new ApiException(HttpStatus.FORBIDDEN, "PIN_INVALID", "PIN không đúng");
        }

        // Bước 4: Đúng -> xoá bộ đếm sai, ghi thời điểm hết hạn mở khoá.
        session.removeAttribute(FAILED_ATTEMPTS);
        Instant until = Instant.now().plusSeconds(props.owner().unlockMinutes() * 60L); // 60L: số kiểu long
        session.setAttribute(UNLOCKED_UNTIL, until);
        return until;
    }

    /**
     * Phiên này còn đang được mở khoá báo cáo không?
     *
     * @param session phiên hiện tại; có thể null (trình duyệt chưa có phiên)
     * @return true nếu đã nhập PIN đúng và chưa hết hạn
     */
    public boolean isUnlocked(HttpSession session) {
        if (session == null) {
            return false;
        }
        Instant until = (Instant) session.getAttribute(UNLOCKED_UNTIL);
        return until != null && Instant.now().isBefore(until);
    }

    /**
     * Khoá lại ngay (ví dụ chủ xem xong báo cáo, bấm "Khoá" trước khi đưa máy cho người khác).
     */
    public void lock(HttpSession session) {
        session.removeAttribute(UNLOCKED_UNTIL);
    }

    // TODO (D15): thay toàn bộ cơ chế này bằng phân quyền theo vai trò + PIN đổi người.
}
