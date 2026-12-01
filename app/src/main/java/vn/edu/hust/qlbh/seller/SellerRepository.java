package vn.edu.hust.qlbh.seller;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * REPOSITORY bảng seller. (Giải thích repository: xem auth/AppUserRepository.)
 */
public interface SellerRepository extends JpaRepository<Seller, Long> {

    /**
     * Danh sách người bán còn làm, sắp theo id tăng dần.
     * Spring tự sinh từ tên hàm: SELECT * FROM seller WHERE active = true ORDER BY id ASC
     */
    List<Seller> findByActiveTrueOrderByIdAsc();

    /** Đã có người bán tên này chưa (tên là UNIQUE trong bảng seller). */
    boolean existsByName(String name);
}
