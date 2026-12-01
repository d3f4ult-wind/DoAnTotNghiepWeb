package vn.edu.hust.qlbh.auth;

// jakarta.persistence.* = bộ annotation JPA (chuẩn Java để ánh xạ class <-> bảng CSDL).
// Dấu * nghĩa là import tất cả class trong package đó.
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * ENTITY "Tài khoản người dùng" – ánh xạ 1-1 với bảng app_user trong MySQL
 * (cấu trúc: db/migration/V1__init_schema.sql + V2__roles_and_pin.sql).
 *
 * Entity là gì? Một class Java mà mỗi đối tượng (object) tương ứng MỘT DÒNG trong bảng,
 * mỗi trường (field) tương ứng MỘT CỘT. JPA/Hibernate tự sinh câu SQL SELECT/INSERT/UPDATE,
 * ta chỉ làm việc với đối tượng Java.
 *
 * Theo D15: mỗi người một tài khoản, có vai trò (ADMIN / OWNER / STAFF) và PIN để đổi người nhanh.
 * Ví dụ dòng: username "me", tên hiển thị "Mẹ", vai trò OWNER, PIN (đã băm), gắn người bán id 2 ("Mẹ").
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

    /** Tên đăng nhập, không trùng, ví dụ "me". */
    // @Column: mô tả cột – nullable=false (bắt buộc), unique=true (không trùng), length=50 (tối đa 50 ký tự).
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** Tên hiển thị trên màn hình, ví dụ "Mẹ". Trường Java displayName -> cột display_name. */
    @Column(nullable = false, length = 50)
    private String displayName;

    /** Mật khẩu ĐÃ BĂM (BCrypt), không bao giờ lưu mật khẩu gốc. */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    /**
     * Vai trò. @Enumerated(STRING): lưu TÊN enum ("OWNER") thay vì số thứ tự,
     * nên thêm / đổi thứ tự enum sau này không làm sai dữ liệu cũ.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** PIN 4–6 số ĐÃ BĂM, dùng để đổi người nhanh trên máy chung. null = chưa đặt PIN (ADMIN luôn null). */
    @Column(length = 100)
    private String pinHash;

    /** false = đã khoá tài khoản (nghỉ việc…): không đăng nhập, không đổi người sang được. */
    @Column(nullable = false)
    private boolean active = true;

    /**
     * Người bán tương ứng (bảng seller) – đơn hàng ghi người bán theo cột này.
     * ADMIN không bán hàng nên null.
     * Lưu dạng số id (không dùng @ManyToOne) vì seller thuộc module khác (D13).
     */
    private Long sellerId;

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
