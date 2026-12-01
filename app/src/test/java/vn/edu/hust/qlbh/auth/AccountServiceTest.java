package vn.edu.hust.qlbh.auth;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.edu.hust.qlbh.auth.AuthDtos.CreateUserRequest;
import vn.edu.hust.qlbh.auth.AuthDtos.UpdateUserRequest;
import vn.edu.hust.qlbh.auth.AuthDtos.UserResponse;
import vn.edu.hust.qlbh.seller.SellerService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UNIT TEST: quy tắc quản lý tài khoản của ADMIN (D15) – AccountService.
 * Không cần CSDL: repository và SellerService là mock.
 */
class AccountServiceTest {

    private final AppUserRepository repo = mock(AppUserRepository.class);
    private final SellerService sellerService = mock(SellerService.class);
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private final AccountService service = new AccountService(repo, encoder, sellerService);

    @Test
    void createStaffAlsoCreatesSellerAndHashesSecrets() {
        when(repo.existsByUsername("nhanvien2")).thenReturn(false);
        when(sellerService.createSeller("Nhân viên B")).thenReturn(7L);
        // save(x) trả về chính x: thenAnswer(inv -> inv.getArgument(0))
        when(repo.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse r = service.createUser(new CreateUserRequest("nhanvien2", "Nhân viên B", Role.STAFF, "matkhau123", "5555"));

        assertThat(r.role()).isEqualTo(Role.STAFF);
        assertThat(r.sellerId()).isEqualTo(7L);
        assertThat(r.hasPin()).isTrue();
        // verify(...): kiểm tra hàm đã được gọi đúng 1 lần với tham số này
        verify(sellerService).createSeller("Nhân viên B");
    }

    @Test
    void staffWithoutPinIsRejected() {
        when(repo.existsByUsername("x")).thenReturn(false);
        assertThatThrownBy(() -> service.createUser(new CreateUserRequest("xyz", "X", Role.STAFF, "matkhau123", null)))
                .hasMessageContaining("PIN");
    }

    @Test
    void duplicateUsernameIsRejected() {
        when(repo.existsByUsername("me")).thenReturn(true);
        assertThatThrownBy(() -> service.createUser(new CreateUserRequest("me", "Mẹ 2", Role.OWNER, "matkhau123", "1234")))
                .hasMessageContaining("đã có người dùng");
    }

    @Test
    void cannotPromoteToAdmin() {
        AppUser u = new AppUser();
        u.setId(5L);
        u.setRole(Role.STAFF);
        u.setActive(true);
        when(repo.findById(5L)).thenReturn(Optional.of(u));
        assertThatThrownBy(() -> service.updateUser(5L, new UpdateUserRequest(null, Role.ADMIN, null), 1L))
                .hasMessageContaining("ADMIN");
    }

    @Test
    void cannotDeactivateSelf() {
        AppUser admin = new AppUser();
        admin.setId(1L);
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        when(repo.findById(1L)).thenReturn(Optional.of(admin));
        assertThatThrownBy(() -> service.updateUser(1L, new UpdateUserRequest(null, null, false), 1L))
                .hasMessageContaining("tự khoá");
    }
}
