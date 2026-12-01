package vn.edu.hust.qlbh.seller;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ENTITY "Người bán" – bảng seller (Bố, Mẹ, Con gái).
 *
 * Mỗi đơn hàng ghi lại ai bán (cột sales_order.seller_id).
 *
 * Từ D15: mỗi tài khoản CHỦ / NHÂN VIÊN (bảng app_user) gắn với đúng một người bán (app_user.seller_id).
 * Người bán được tạo / đổi tên / ngừng tự động khi ADMIN quản lý tài khoản (seller/SellerService).
 * Giữ bảng riêng (không gộp vào app_user) để đơn hàng cũ và dữ liệu demo không phải đổi.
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
