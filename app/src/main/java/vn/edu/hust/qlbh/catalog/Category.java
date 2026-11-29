package vn.edu.hust.qlbh.catalog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ENTITY "Nhóm hàng" – bảng category.
 * Ví dụ: Điện nước, Lọc nước, Bếp từ, Điện lạnh, Điện gia dụng, Thiết bị vệ sinh, Gạch ốp lát.
 *
 * Người dùng tự tạo nhóm, không gắn cứng trong code -> quán bán thêm loại hàng mới vẫn dùng được.
 * (Giải thích các annotation @Entity, @Id…: xem auth/AppUser.)
 */
@Entity
@Table(name = "category")
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên nhóm, không trùng. */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /** false = đã ẩn ("xoá"). Không xoá thật vì sản phẩm cũ vẫn thuộc nhóm này. */
    @Column(nullable = false)
    private boolean active = true;
}
