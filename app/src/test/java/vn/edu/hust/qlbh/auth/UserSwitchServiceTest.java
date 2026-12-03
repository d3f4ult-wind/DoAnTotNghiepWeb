package vn.edu.hust.qlbh.auth;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.config.AppProperties;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST: đổi người bằng PIN trên máy chung (D15) – UserSwitchService.verify.
 * Không cần CSDL: AppUserRepository là mock; phiên (session) dùng MockHttpSession của Spring Test.
 * Chạy: .\mvnw.cmd test
 */
class UserSwitchServiceTest {

    private final AppUserRepository repo = mock(AppUserRepository.class);
    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    // Cấu hình: sai 3 lần thì khoá 5 phút (số nhỏ cho test ngắn).
    private final AppProperties props = new AppProperties(null, new AppProperties.Pin(3, 5), null, null, null);
    private final UserSwitchService service = new UserSwitchService(repo, encoder, props);

    /** Tạo nhanh một tài khoản giả. */
    private AppUser user(long id, String name, Role role, String pin, boolean active) {
        AppUser u = new AppUser();
        u.setId(id);
        u.setUsername(name.toLowerCase());
        u.setDisplayName(name);
        u.setRole(role);
        u.setPasswordHash(encoder.encode("matkhau"));
        u.setPinHash(pin == null ? null : encoder.encode(pin));
        u.setActive(active);
        u.setSellerId(role == Role.ADMIN ? null : id);
        return u;
    }

    @Test
    void correctPinSwitchesUser() {
        when(repo.findById(3L)).thenReturn(Optional.of(user(3, "Mẹ", Role.OWNER, "2222", true)));
        AppUserPrincipal p = service.verify(new MockHttpSession(), 3L, "2222");
        assertThat(p.displayName()).isEqualTo("Mẹ");
        assertThat(p.role()).isEqualTo(Role.OWNER);
        assertThat(p.sellerId()).isEqualTo(3L);
    }

    @Test
    void wrongPinIsRejected() {
        when(repo.findById(3L)).thenReturn(Optional.of(user(3, "Mẹ", Role.OWNER, "2222", true)));
        assertThatThrownBy(() -> service.verify(new MockHttpSession(), 3L, "9999"))
                .isInstanceOf(ApiException.class).hasMessageContaining("PIN không đúng");
    }

    @Test
    void cannotSwitchToAdminOrInactiveUser() {
        when(repo.findById(1L)).thenReturn(Optional.of(user(1, "Admin", Role.ADMIN, null, true)));
        when(repo.findById(5L)).thenReturn(Optional.of(user(5, "Nhân viên nghỉ", Role.STAFF, "4444", false)));
        MockHttpSession session = new MockHttpSession();
        assertThatThrownBy(() -> service.verify(session, 1L, "0000")).hasMessageContaining("PIN không đúng");
        assertThatThrownBy(() -> service.verify(session, 5L, "4444")).hasMessageContaining("PIN không đúng");
    }

    @Test
    void tooManyWrongPinsBlocksEvenCorrectPin() {
        when(repo.findById(3L)).thenReturn(Optional.of(user(3, "Mẹ", Role.OWNER, "2222", true)));
        MockHttpSession session = new MockHttpSession();
        // Sai 3 lần (đúng ngưỡng cấu hình) -> bị khoá
        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> service.verify(session, 3L, "0000")).isInstanceOf(ApiException.class);
        }
        // Lần 4 dù đúng PIN vẫn bị từ chối vì đang bị khoá
        assertThatThrownBy(() -> service.verify(session, 3L, "2222")).hasMessageContaining("quá nhiều lần");
    }
}
