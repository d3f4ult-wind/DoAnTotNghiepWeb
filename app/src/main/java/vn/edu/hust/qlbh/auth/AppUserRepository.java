package vn.edu.hust.qlbh.auth;

import org.springframework.data.jpa.repository.JpaRepository;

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
     * @param username tên đăng nhập
     * @return Optional – "hộp" có thể chứa tài khoản hoặc RỖNG (không tìm thấy).
     *         Dùng Optional thay vì trả null để người gọi buộc phải xử lý trường hợp không có.
     */
    Optional<AppUser> findByUsername(String username);
}
