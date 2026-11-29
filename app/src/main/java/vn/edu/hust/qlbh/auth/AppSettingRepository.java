package vn.edu.hust.qlbh.auth;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * REPOSITORY bảng app_setting. Khoá chính kiểu String (tên thiết lập).
 * Chỉ dùng các hàm có sẵn: findById("OWNER_PIN_HASH"), existsById(...), save(...).
 */
public interface AppSettingRepository extends JpaRepository<AppSetting, String> {
}
