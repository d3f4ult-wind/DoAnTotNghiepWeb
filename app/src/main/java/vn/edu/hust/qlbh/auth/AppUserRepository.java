package vn.edu.hust.qlbh.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY tài khoản: đọc / ghi bảng app_user.
 *
 * Repository là gì? Một "interface" (chỉ khai báo, không có thân hàm). Spring Data JPA
 * TỰ VIẾT phần thân lúc chạy:
 *   - Kế thừa JpaRepository<AppUser, Long> là có sẵn: findById, findAll, save, delete, count…
 *     (AppUser = entity, Long = kiểu khoá chính)
 *   - Hàm tự đặt tên theo quy tắc "findBy + TênTrường" -> Spring tự sinh câu SQL.
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /**
     * Tìm tài khoản theo tên đăng nhập.
     * Spring tự sinh: SELECT * FROM app_user WHERE username = ?
     *
     * @return Optional – "hộp" có thể chứa tài khoản hoặc RỖNG (không tìm thấy).
     *         Dùng Optional thay vì trả null để người gọi buộc phải xử lý trường hợp không có.
     */
    Optional<AppUser> findByUsername(String username);

    /** Có tài khoản nào dùng tên đăng nhập này chưa (kiểm tra trùng khi tạo mới). */
    boolean existsByUsername(String username);

    /**
     * Những người có thể "đổi người" sang trên máy chung: đang hoạt động, KHÔNG phải vai trò cho trước (ADMIN),
     * đã đặt PIN. Sắp theo id (thứ tự tạo).
     * Spring tự sinh: SELECT * FROM app_user WHERE active = true AND role <> ? AND pin_hash IS NOT NULL ORDER BY id
     */
    List<AppUser> findByActiveTrueAndRoleNotAndPinHashIsNotNullOrderByIdAsc(Role role);

    /** Toàn bộ tài khoản, sắp theo id (cho màn hình quản lý tài khoản của ADMIN). */
    List<AppUser> findAllByOrderByIdAsc();

    /** Đếm số ADMIN đang hoạt động (không cho khoá ADMIN cuối cùng). */
    long countByRoleAndActiveTrue(Role role);
}
