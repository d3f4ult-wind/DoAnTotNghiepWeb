package vn.edu.hust.qlbh.auth;

// jakarta.persistence.* = bộ annotation JPA (chuẩn Java để ánh xạ class <-> bảng CSDL).
// Dấu * nghĩa là import tất cả class trong package đó.
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * ENTITY "Tài khoản đăng nhập" – ánh xạ 1-1 với bảng app_user trong MySQL.
 *
 * Entity là gì? Một class Java mà mỗi đối tượng (object) tương ứng MỘT DÒNG trong bảng,
 * mỗi trường (field) tương ứng MỘT CỘT. JPA/Hibernate tự sinh câu SQL SELECT/INSERT/UPDATE,
 * ta chỉ làm việc với đối tượng Java.
 *
 * Hiện tại: một tài khoản chung cho cả quán (D01, tạm cho demo).
 * Sau demo (D15): mỗi người một tài khoản, thêm cột vai trò (ADMIN/OWNER/STAFF) và PIN.
 */
// @Entity: đánh dấu class này là entity, JPA sẽ quản lý.
@Entity
// @Table(name = "app_user"): tên bảng trong CSDL (nếu bỏ, JPA tự đoán từ tên class).
@Table(name = "app_user")
// Lombok: tự sinh getXxx() / setXxx() cho mọi trường, và constructor rỗng (JPA bắt buộc phải có).
@Getter
@Setter
@NoArgsConstructor
public class AppUser {

    /** Khoá chính – cột id. */
    // @Id: đây là khoá chính.
    // @GeneratedValue(IDENTITY): giá trị do MySQL tự tăng (AUTO_INCREMENT), Java không tự đặt.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên đăng nhập, không trùng. */
    // @Column: mô tả cột – nullable=false (bắt buộc), unique=true (không trùng), length=50 (tối đa 50 ký tự).
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Mật khẩu ĐÃ BĂM (BCrypt), không bao giờ lưu mật khẩu gốc. Trường Java passwordHash -> cột password_hash. */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    /** Thời điểm tạo tài khoản. */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * Chạy tự động NGAY TRƯỚC khi JPA INSERT dòng mới vào bảng -> tự điền thời điểm tạo.
     * (Không phải "public" vì chỉ JPA gọi.)
     */
    // @PrePersist: "trước khi lưu lần đầu".
    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
