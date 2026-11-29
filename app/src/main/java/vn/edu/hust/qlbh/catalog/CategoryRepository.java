package vn.edu.hust.qlbh.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** REPOSITORY bảng category. Chỉ module catalog được dùng (D13). */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** SELECT * FROM category WHERE active = true ORDER BY name ASC */
    List<Category> findByActiveTrueOrderByNameAsc();
}
