package vn.edu.hust.qlbh.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import vn.edu.hust.qlbh.auth.AuthDtos.*;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.seller.SellerService;

import java.util.List;

/**
 * NGHIỆP VỤ TÀI KHOẢN (D15):
 *   1. ADMIN quản lý tài khoản: tạo, sửa (tên / vai trò / khoá), đặt lại mật khẩu, đặt lại PIN.
 *   2. Mỗi người tự đổi mật khẩu / PIN của mình.
 *
 * Quy tắc:
 *   - Tài khoản OWNER / STAFF luôn gắn với một "người bán" (bảng seller, qua SellerService – D13),
 *     tên người bán = tên hiển thị -> đơn hàng ghi đúng tên.
 *   - OWNER / STAFF bắt buộc có PIN (để đổi người trên máy chung). ADMIN không có PIN.
 *   - Không đổi vai trò từ / sang ADMIN (ADMIN không có người bán); muốn thì tạo tài khoản mới.
 *   - Không được khoá ADMIN cuối cùng (nếu không sẽ không còn ai quản lý tài khoản).
 *   - Mật khẩu và PIN luôn được BĂM trước khi lưu.
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SellerService sellerService;

    // =====================================================================
    // 1. ADMIN quản lý tài khoản
    // =====================================================================

    /** Danh sách mọi tài khoản (không kèm mật khẩu / PIN). */
    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAllByOrderByIdAsc().stream().map(UserResponse::from).toList();
    }

    /**
     * Tạo tài khoản mới.
     *
     * Ví dụ: quán thuê thêm người -> ADMIN tạo {"username":"nhanvien2","displayName":"Nhân viên B",
     *        "role":"STAFF","password":"matkhau123","pin":"5555"} -> có tài khoản + người bán "Nhân viên B".
     *
     * @throws ApiException USERNAME_TAKEN, SELLER_NAME_TAKEN, PIN_REQUIRED (400)
     */
    @Transactional
    public UserResponse createUser(CreateUserRequest req) {
        // Bước 1: Kiểm tra trùng tên đăng nhập.
        if (userRepository.existsByUsername(req.username())) {
            throw ApiException.badRequest("USERNAME_TAKEN", "Tên đăng nhập \"" + req.username() + "\" đã có người dùng");
        }
        String displayName = req.displayName().trim();

        // Bước 2: Tạo tài khoản, băm mật khẩu.
        AppUser u = new AppUser();
        u.setUsername(req.username());
        u.setDisplayName(displayName);
        u.setRole(req.role());
        u.setPasswordHash(passwordEncoder.encode(req.password()));

        // Bước 3: OWNER / STAFF: bắt buộc có PIN + tạo người bán tương ứng.
        if (req.role() != Role.ADMIN) {
            if (!StringUtils.hasText(req.pin())) {
                throw ApiException.badRequest("PIN_REQUIRED", "Chủ cửa hàng / nhân viên phải có PIN để đổi người trên máy chung");
            }
            u.setPinHash(passwordEncoder.encode(req.pin()));
            u.setSellerId(sellerService.createSeller(displayName));
        }
        return UserResponse.from(userRepository.save(u));
    }

    /**
     * Sửa tài khoản: tên hiển thị, vai trò (OWNER <-> STAFF), khoá / mở khoá. Trường null = giữ nguyên.
     *
     * Ví dụ: nhân viên nghỉ việc -> {"active": false} -> không đăng nhập / đổi người sang được nữa,
     *        nhưng các đơn cũ vẫn giữ tên người bán.
     *
     * @param currentAdminId id ADMIN đang thao tác (không cho tự khoá chính mình)
     * @throws ApiException NOT_FOUND; ROLE_CHANGE_NOT_ALLOWED, CANNOT_DEACTIVATE_SELF, LAST_ADMIN (400)
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest req, Long currentAdminId) {
        AppUser u = findUser(id);

        // Bước 1: Đổi vai trò – chỉ cho đổi giữa OWNER và STAFF.
        if (req.role() != null && req.role() != u.getRole()) {
            if (req.role() == Role.ADMIN || u.getRole() == Role.ADMIN) {
                throw ApiException.badRequest("ROLE_CHANGE_NOT_ALLOWED",
                        "Không đổi vai trò từ / sang ADMIN được. Hãy tạo tài khoản mới.");
            }
            u.setRole(req.role());
        }

        // Bước 2: Khoá / mở khoá.
        if (req.active() != null && req.active() != u.isActive()) {
            if (!req.active()) {
                if (u.getId().equals(currentAdminId)) {
                    throw ApiException.badRequest("CANNOT_DEACTIVATE_SELF", "Không thể tự khoá tài khoản của mình");
                }
                if (u.getRole() == Role.ADMIN && userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1) {
                    throw ApiException.badRequest("LAST_ADMIN", "Không thể khoá ADMIN cuối cùng");
                }
            }
            u.setActive(req.active());
        }

        // Bước 3: Đổi tên hiển thị.
        if (StringUtils.hasText(req.displayName())) {
            u.setDisplayName(req.displayName().trim());
        }

        // Bước 4: Đồng bộ sang người bán (tên + trạng thái) nếu có.
        if (u.getSellerId() != null) {
            sellerService.updateSeller(u.getSellerId(),
                    StringUtils.hasText(req.displayName()) ? u.getDisplayName() : null, req.active());
        }
        return UserResponse.from(u);   // dirty checking tự UPDATE
    }

    /** ADMIN đặt lại mật khẩu (người dùng quên mật khẩu). @throws ApiException NOT_FOUND */
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        findUser(id).setPasswordHash(passwordEncoder.encode(newPassword));
    }

    /** ADMIN đặt lại PIN. @throws ApiException NOT_FOUND; PIN_NOT_ALLOWED (400) – ADMIN không dùng PIN */
    @Transactional
    public void resetPin(Long id, String newPin) {
        AppUser u = findUser(id);
        requirePinAllowed(u);
        u.setPinHash(passwordEncoder.encode(newPin));
    }

    // =====================================================================
    // 2. Tự đổi mật khẩu / PIN
    // =====================================================================

    /**
     * Tự đổi mật khẩu – phải nhập đúng mật khẩu hiện tại.
     *
     * @throws ApiException WRONG_PASSWORD (400)
     */
    @Transactional
    public void changeOwnPassword(Long userId, String currentPassword, String newPassword) {
        AppUser u = findUser(userId);
        requireCurrentPassword(u, currentPassword);
        u.setPasswordHash(passwordEncoder.encode(newPassword));
    }

    /**
     * Tự đổi PIN – phải nhập đúng MẬT KHẨU hiện tại (chứng minh chính chủ, vì PIN ngắn dễ bị nhìn trộm).
     *
     * @throws ApiException WRONG_PASSWORD, PIN_NOT_ALLOWED (400)
     */
    @Transactional
    public void changeOwnPin(Long userId, String currentPassword, String newPin) {
        AppUser u = findUser(userId);
        requirePinAllowed(u);
        requireCurrentPassword(u, currentPassword);
        u.setPinHash(passwordEncoder.encode(newPin));
    }

    // ===== Hàm phụ =====

    private AppUser findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> ApiException.notFound("Tài khoản", id));
    }

    private void requireCurrentPassword(AppUser u, String currentPassword) {
        if (!passwordEncoder.matches(currentPassword, u.getPasswordHash())) {
            throw ApiException.badRequest("WRONG_PASSWORD", "Mật khẩu hiện tại không đúng");
        }
    }

    private static void requirePinAllowed(AppUser u) {
        if (u.getRole() == Role.ADMIN) {
            throw ApiException.badRequest("PIN_NOT_ALLOWED", "Tài khoản ADMIN không dùng PIN");
        }
    }
}
