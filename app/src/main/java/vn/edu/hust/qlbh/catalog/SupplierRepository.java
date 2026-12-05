package vn.edu.hust.qlbh.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** REPOSITORY bảng supplier. Chỉ module catalog được dùng (D13). */
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /** SELECT * FROM supplier WHERE active = true ORDER BY name ASC */
    List<Supplier> findByActiveTrueOrderByNameAsc();

    /** Tất cả NPP (cả NPP đã ngừng hợp tác): đang hợp tác lên trước, rồi theo tên. */
    List<Supplier> findAllByOrderByActiveDescNameAsc();

    /** NPP ĐANG hợp tác có tên này (dùng để chặn 2 NPP đang hợp tác trùng tên). */
    Optional<Supplier> findFirstByNameAndActiveTrue(String name);
}
