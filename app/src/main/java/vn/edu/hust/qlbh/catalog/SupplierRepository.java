package vn.edu.hust.qlbh.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** REPOSITORY bảng supplier. Chỉ module catalog được dùng (D13). */
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /** SELECT * FROM supplier WHERE active = true ORDER BY name ASC */
    List<Supplier> findByActiveTrueOrderByNameAsc();
}
