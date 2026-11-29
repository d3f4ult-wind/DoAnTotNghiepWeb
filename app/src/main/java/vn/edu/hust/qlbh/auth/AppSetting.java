package vn.edu.hust.qlbh.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ENTITY "Cấu hình dạng khoá – giá trị" – bảng app_setting.
 *
 * Dùng để lưu các thiết lập lẻ không đáng tạo bảng riêng.
 * Ví dụ dòng: setting_key = "OWNER_PIN_HASH", setting_value = "{bcrypt}$2a$10$..." (PIN chủ đã băm).
 * Sau này có thể thêm: tên hộ kinh doanh, địa chỉ, mã số thuế (để in vào Excel mẫu S1a).
 */
@Entity
@Table(name = "app_setting")
@Getter
@Setter
@NoArgsConstructor
// @AllArgsConstructor (Lombok): sinh constructor nhận đủ mọi trường: new AppSetting(key, value).
@AllArgsConstructor
public class AppSetting {

    /** Tên khoá của PIN chủ cửa hàng. "static final" = hằng số dùng chung, không đổi. */
    public static final String OWNER_PIN_HASH = "OWNER_PIN_HASH";

    /** Khoá chính là chính tên thiết lập (chuỗi), không tự tăng. */
    @Id
    @Column(length = 50)
    private String settingKey;

    /** Giá trị của thiết lập. */
    @Column(nullable = false)
    private String settingValue;
}
