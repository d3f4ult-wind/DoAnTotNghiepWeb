package vn.edu.hust.qlbh.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** REPOSITORY bảng category. Chỉ module catalog được dùng (D13). */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** SELECT * FROM category WHERE active = true ORDER BY name ASC */
    List<Category> findByActiveTrueOrderByNameAsc();

    /** Tất cả nhóm (cả nhóm đã ẩn): nhóm đang dùng lên trước, rồi theo tên. */
    List<Category> findAllByOrderByActiveDescNameAsc();

    /**
     * Nhóm có tên này (so sánh theo collation của CSDL: không phân biệt hoa thường, bỏ khoảng trắng cuối).
     * Optional = "có thể có hoặc không": .isPresent(), .orElseThrow(...), .ifPresent(...).
     */
    Optional<Category> findFirstByName(String name);
}
