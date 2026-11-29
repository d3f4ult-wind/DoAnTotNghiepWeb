package vn.edu.hust.qlbh.catalog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ENTITY "Nhà phân phối" – bảng supplier. Khách đã xác nhận cần quản lý (phỏng vấn câu 15).
 * Dùng khi khai báo sản phẩm (nhập từ ai) và khi lập phiếu nhập hàng.
 */
@Entity
@Table(name = "supplier")
@Getter
@Setter
@NoArgsConstructor
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên nhà phân phối, bắt buộc. */
    @Column(nullable = false, length = 150)
    private String name;

    /** Số điện thoại (không bắt buộc). */
    @Column(length = 20)
    private String phone;

    /** Địa chỉ (không bắt buộc). Không ghi @Column -> mặc định VARCHAR(255), cho phép null. */
    private String address;

    /** Ghi chú tự do, ví dụ "giao hàng thứ 3 hằng tuần". */
    @Column(length = 500)
    private String note;

    /** false = ngừng hợp tác (ẩn). */
    @Column(nullable = false)
    private boolean active = true;
}
