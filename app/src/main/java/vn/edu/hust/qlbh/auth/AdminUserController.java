package vn.edu.hust.qlbh.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.auth.AuthDtos.*;

import java.util.List;

/**
 * CONTROLLER QUẢN LÝ TÀI KHOẢN – /api/admin/users. CHỈ vai trò ADMIN (luật ở config/SecurityConfig – D15).
 * Mô tả cho frontend: docs/frontendInstruction.md mục 4.10.
 *
 *   GET  /api/admin/users                        danh sách
 *   POST /api/admin/users                        tạo mới (201)
 *   PUT  /api/admin/users/{id}                   sửa tên / vai trò / khoá
 *   POST /api/admin/users/{id}/reset-password    đặt lại mật khẩu (204)
 *   POST /api/admin/users/{id}/reset-pin         đặt lại PIN (204)
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AccountService accountService;

    @GetMapping
    public List<UserResponse> list() {
        return accountService.listUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest req) {
        return accountService.createUser(req);
    }

    /** @param me ADMIN đang thao tác – không cho tự khoá chính mình */
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req,
                               @AuthenticationPrincipal AppUserPrincipal me) {
        return accountService.updateUser(id, req, me.userId());
    }

    @PostMapping("/{id}/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest req) {
        accountService.resetPassword(id, req.newPassword());
    }

    @PostMapping("/{id}/reset-pin")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPin(@PathVariable Long id, @Valid @RequestBody ResetPinRequest req) {
        accountService.resetPin(id, req.newPin());
    }
}
