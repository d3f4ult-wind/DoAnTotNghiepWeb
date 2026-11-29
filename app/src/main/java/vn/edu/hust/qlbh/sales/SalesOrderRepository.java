package vn.edu.hust.qlbh.sales;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY đơn bán hàng (bảng sales_order). Chỉ module sales dùng (D13);
 * module báo cáo lấy số liệu qua OrderService.dailyRevenue.
 */
public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    /**
     * Tìm đơn trong khoảng thời gian, có thể lọc theo người bán / trạng thái thanh toán / chỉ đơn còn nợ.
     *
     * Ví dụ: search(1/11 0h, 30/11 0h, null, null, true) -> mọi đơn tháng 11 còn nợ (chưa trả đủ, chưa huỷ).
     *
     * Giải thích:
     *   - "join fetch o.seller": đọc luôn người bán trong cùng câu SQL.
     *   - "o.orderDate >= :from and o.orderDate < :to": dùng "< to" (không phải <=) với to = 0h ngày hôm sau
     *     để lấy trọn cả ngày cuối (kể cả 23:59:59).
     *   - Tham số null -> bỏ qua điều kiện đó.
     *   - Enum trong JPQL viết đủ tên package: vn.edu.hust.qlbh.sales.PaymentStatus.PAID.
     *
     * @param from          từ thời điểm (bao gồm)
     * @param to            đến thời điểm (không bao gồm)
     * @param sellerId      null = mọi người bán
     * @param paymentStatus null = mọi trạng thái
     * @param unpaidOnly    true = chỉ đơn còn nợ (PARTIAL hoặc UNPAID) và chưa huỷ
     * @return mới nhất lên đầu
     */
    @Query("""
            select o from SalesOrder o join fetch o.seller
            where o.orderDate >= :from and o.orderDate < :to
              and (:sellerId is null or o.seller.id = :sellerId)
              and (:paymentStatus is null or o.paymentStatus = :paymentStatus)
              and (:unpaidOnly = false
                   or (o.paymentStatus <> vn.edu.hust.qlbh.sales.PaymentStatus.PAID
                       and o.status = vn.edu.hust.qlbh.sales.OrderStatus.COMPLETED))
            order by o.orderDate desc
            """)
    List<SalesOrder> search(@Param("from") LocalDateTime from,
                            @Param("to") LocalDateTime to,
                            @Param("sellerId") Long sellerId,
                            @Param("paymentStatus") PaymentStatus paymentStatus,
                            @Param("unpaidOnly") boolean unpaidOnly);

    /**
     * Đọc một đơn KÈM người bán và danh sách món trong một lần.
     * @EntityGraph(attributePaths = ...): yêu cầu JPA nạp sẵn các quan hệ LAZY được liệt kê.
     * Spring hiểu "findWithItemsById" như findById (phần "WithItems" chỉ là tên gợi nhớ).
     */
    @EntityGraph(attributePaths = {"seller", "items"})
    Optional<SalesOrder> findWithItemsById(Long id);

    /**
     * Doanh thu theo NGÀY, chỉ tính đơn đã hoàn thành (không tính đơn huỷ).
     *
     * nativeQuery = true: đây là SQL THUẦN của MySQL (dùng tên bảng/cột thật), vì cần hàm DATE().
     * Mỗi dòng kết quả là một mảng Object: [ngày, số đơn, tổng doanh thu].
     * Ví dụ: ["2026-11-17", 2, 1000000]
     *
     * @return danh sách sắp theo ngày; ngày không có đơn thì không có dòng
     */
    @Query(value = """
            SELECT DATE(order_date) AS day, COUNT(*) AS orders, SUM(total_amount) AS revenue
            FROM sales_order
            WHERE status = 'COMPLETED' AND order_date >= :from AND order_date < :to
            GROUP BY DATE(order_date)
            ORDER BY day
            """, nativeQuery = true)
    List<Object[]> revenueByDay(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
