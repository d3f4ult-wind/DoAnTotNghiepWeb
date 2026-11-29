package vn.edu.hust.qlbh.seller;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ENTITY "Người bán" – bảng seller (Bố, Mẹ, Con gái).
 *
 * Mỗi đơn hàng ghi lại ai bán. Hiện người bán được CHỌN trên màn hình bán hàng,
 * không phải tài khoản đăng nhập.
 *
 * TODO (D15 – sau demo): gộp vào bảng tài khoản app_user. Người bán = người đang đăng nhập,
 * bảng seller và module này sẽ bỏ.
 */
@Entity
@Table(name = "seller")
@Getter
@Setter
@NoArgsConstructor
public class Seller {

    /** Khoá chính, MySQL tự tăng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên hiển thị, ví dụ "Mẹ". Không trùng. */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    /** false = đã nghỉ, không hiện trong danh sách chọn (nhưng đơn cũ vẫn giữ tên). */
    @Column(nullable = false)
    private boolean active = true;   // "= true": giá trị mặc định khi tạo đối tượng mới
}
