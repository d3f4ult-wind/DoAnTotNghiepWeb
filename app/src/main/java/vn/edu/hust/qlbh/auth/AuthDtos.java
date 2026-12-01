package vn.edu.hust.qlbh.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * CÁC DTO của module Tài khoản (giải thích DTO: catalog/CatalogDtos).
 * Ví dụ JSON: docs/frontendInstruction.md mục 4.1, 4.2, 4.10.
 *
 * Ràng buộc chung:
 *   - Mật khẩu tối thiểu 6 ký tự.
 *   - PIN: 4 đến 6 CHỮ SỐ. @Pattern(regexp = "\\d{4,6}"): biểu thức chính quy, \d = một chữ số, {4,6} = 4 đến 6 lần.
 *   - Tên đăng nhập: chữ thường không dấu, số, dấu chấm / gạch dưới, 3–50 ký tự (dễ gõ trên điện thoại).
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** Biểu thức kiểm tra PIN: 4–6 chữ số. */
    static final String PIN_REGEX = "\\d{4,6}";

    /**
     * Người đang đăng nhập – trả về từ GET /api/me.
     * Ví dụ: {"userId":3,"username":"me","displayName":"Mẹ","role":"OWNER","sellerId":2,"ownerUnlocked":true}
     *
     * @param ownerUnlocked GIỮ ĐỂ TƯƠNG THÍCH với frontend cũ (cơ chế PIN chủ D01): = true khi vai trò là OWNER.
     *                      Frontend mới nên dùng "role". Sẽ xoá khi frontend cập nhật xong.
     */
    public record MeResponse(Long userId, String username, String displayName, Role role, Long sellerId,
                             boolean ownerUnlocked) {
        static MeResponse from(AppUserPrincipal p) {
            return new MeResponse(p.userId(), p.username(), p.displayName(), p.role(), p.sellerId(),
                    p.role() == Role.OWNER);
        }
    }

    /** Một người có thể đổi sang trên máy chung (hiện thành nút bấm). Ví dụ: {"userId":3,"displayName":"Mẹ","role":"OWNER"} */
    public record SwitchableUser(Long userId, String displayName, Role role) {
    }

    /** Đổi người bằng PIN. Ví dụ: {"userId":3,"pin":"2222"} */
    public record SwitchRequest(@NotNull Long userId, @NotBlank String pin) {
    }

    /** Tự đổi mật khẩu của mình (phải nhập mật khẩu hiện tại). */
    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Size(min = 6, max = 100) String newPassword) {
    }

    /** Tự đổi PIN của mình (phải nhập mật khẩu hiện tại để chứng minh là chính chủ). */
    public record ChangePinRequest(@NotBlank String currentPassword,
                                   @NotBlank @Pattern(regexp = PIN_REGEX, message = "PIN phải gồm 4–6 chữ số") String newPin) {
    }

    // ===================== ADMIN quản lý tài khoản =====================

    /**
     * ADMIN tạo tài khoản. Ví dụ:
     * {"username":"nhanvien2","displayName":"Nhân viên B","role":"STAFF","password":"matkhau123","pin":"5555"}
     *
     * @param pin bắt buộc với OWNER / STAFF (để đổi người trên máy chung); bỏ qua với ADMIN
     */
    public record CreateUserRequest(
            @NotBlank @Pattern(regexp = "[a-z0-9._]{3,50}",
                    message = "Tên đăng nhập 3–50 ký tự: chữ thường không dấu, số, dấu chấm, gạch dưới") String username,
            @NotBlank @Size(max = 50) String displayName,
            @NotNull Role role,
            @NotBlank @Size(min = 6, max = 100) String password,
            @Pattern(regexp = PIN_REGEX, message = "PIN phải gồm 4–6 chữ số") String pin) {
    }

    /**
     * ADMIN sửa tài khoản: tên hiển thị, vai trò (chỉ đổi giữa OWNER và STAFF), khoá / mở khoá.
     * Trường null = giữ nguyên.
     */
    public record UpdateUserRequest(@Size(max = 50) String displayName, Role role, Boolean active) {
    }

    /** ADMIN đặt lại mật khẩu cho người dùng (khi họ quên). */
    public record ResetPasswordRequest(@NotBlank @Size(min = 6, max = 100) String newPassword) {
    }

    /** ADMIN đặt lại PIN cho người dùng. */
    public record ResetPinRequest(@NotBlank @Pattern(regexp = PIN_REGEX, message = "PIN phải gồm 4–6 chữ số") String newPin) {
    }

    /**
     * Một tài khoản trong danh sách của ADMIN (không bao giờ trả mật khẩu / PIN).
     *
     * @param hasPin đã đặt PIN chưa
     */
    public record UserResponse(Long id, String username, String displayName, Role role, boolean active,
                               boolean hasPin, Long sellerId) {
        static UserResponse from(AppUser u) {
            return new UserResponse(u.getId(), u.getUsername(), u.getDisplayName(), u.getRole(), u.isActive(),
                    u.getPinHash() != null, u.getSellerId());
        }
    }
}
