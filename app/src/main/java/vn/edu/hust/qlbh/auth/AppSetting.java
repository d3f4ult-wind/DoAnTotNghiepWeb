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
 * Hiện chưa dùng (PIN chủ kiểu cũ đã bỏ ở D15 – migration V2 xoá dòng OWNER_PIN_HASH).
 * Dự kiến: tên hộ kinh doanh, địa chỉ, mã số thuế (để in vào Excel mẫu S1a – F16).
 */
@Entity
@Table(name = "app_setting")
@Getter
@Setter
@NoArgsConstructor
// @AllArgsConstructor (Lombok): sinh constructor nhận đủ mọi trường: new AppSetting(key, value).
@AllArgsConstructor
public class AppSetting {

    /** Khoá chính là chính tên thiết lập (chuỗi), không tự tăng. */
    @Id
    @Column(length = 50)
    private String settingKey;

    /** Giá trị của thiết lập. */
    @Column(nullable = false)
    private String settingValue;
}
