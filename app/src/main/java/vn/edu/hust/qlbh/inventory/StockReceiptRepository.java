package vn.edu.hust.qlbh.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** REPOSITORY phiếu nhập. Chỉ module inventory dùng. */
public interface StockReceiptRepository extends JpaRepository<StockReceipt, Long> {

    /** 50 phiếu nhập gần nhất (LIMIT 50, ORDER BY receipt_date DESC). */
    List<StockReceipt> findTop50ByOrderByReceiptDateDesc();
}
