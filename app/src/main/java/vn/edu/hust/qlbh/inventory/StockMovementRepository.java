package vn.edu.hust.qlbh.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** REPOSITORY sổ kho (bảng stock_movement). Chỉ module inventory dùng. */
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    /**
     * 100 dòng sổ kho gần nhất của một sản phẩm, mới nhất lên đầu.
     * Spring tự hiểu tên hàm: "Top100" = LIMIT 100, "ByProductId" = WHERE product_id = ?,
     * "OrderByIdDesc" = ORDER BY id DESC.
     */
    List<StockMovement> findTop100ByProductIdOrderByIdDesc(Long productId);
}
