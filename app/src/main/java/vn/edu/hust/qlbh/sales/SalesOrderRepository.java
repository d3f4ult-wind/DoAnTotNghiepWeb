package vn.edu.hust.qlbh.sales;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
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
     * Tìm đơn trong khoảng thời gian, có thể lọc theo người bán / trạng thái thanh toán / chỉ đơn còn nợ
     * / đơn CÓ BÁN một sản phẩm (F18 – tra đơn theo sản phẩm).
     *
     * Ví dụ: search(1/11 0h, 30/11 0h, null, null, true, null) -> mọi đơn tháng 11 còn nợ (chưa trả đủ, chưa huỷ).
     *        search(1/11 0h, 1/12 0h, null, null, false, 4L) -> mọi đơn tháng 11 có bán sản phẩm id 4.
     *
     * Giải thích:
     *   - "join fetch o.seller": đọc luôn người bán trong cùng câu SQL.
     *   - "o.orderDate >= :from and o.orderDate < :to": dùng "< to" (không phải <=) với to = 0h ngày hôm sau
     *     để lấy trọn cả ngày cuối (kể cả 23:59:59).
     *   - Tham số null -> bỏ qua điều kiện đó.
     *   - Enum trong JPQL viết đủ tên package: vn.edu.hust.qlbh.sales.PaymentStatus.PAID.
     *   - "exists (select 1 from SalesOrderItem i where ...)": câu truy vấn con – đúng khi đơn o có ÍT NHẤT
     *     một dòng hàng là sản phẩm cần tìm. Dùng exists (không join) để một đơn có 2 dòng cùng sản phẩm
     *     vẫn chỉ hiện 1 lần.
     *
     * @param from          từ thời điểm (bao gồm)
     * @param to            đến thời điểm (không bao gồm)
     * @param sellerId      null = mọi người bán
     * @param paymentStatus null = mọi trạng thái
     * @param unpaidOnly    true = chỉ đơn còn nợ (PARTIAL hoặc UNPAID) và chưa huỷ
     * @param productId     null = mọi đơn; có giá trị = chỉ đơn có bán sản phẩm này (F18)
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
              and (:productId is null
                   or exists (select 1 from SalesOrderItem i
                              where i.order = o and i.product.id = :productId))
            order by o.orderDate desc
            """)
    List<SalesOrder> search(@Param("from") LocalDateTime from,
                            @Param("to") LocalDateTime to,
                            @Param("sellerId") Long sellerId,
                            @Param("paymentStatus") PaymentStatus paymentStatus,
                            @Param("unpaidOnly") boolean unpaidOnly,
                            @Param("productId") Long productId);

    /**
     * Đọc một đơn KÈM người bán và danh sách món trong một lần.
     * @EntityGraph(attributePaths = ...): yêu cầu JPA nạp sẵn các quan hệ LAZY được liệt kê.
     * Spring hiểu "findWithItemsById" như findById (phần "WithItems" chỉ là tên gợi nhớ).
     */
    @EntityGraph(attributePaths = {"seller", "items"})
    Optional<SalesOrder> findWithItemsById(Long id);

    /**
     * Đọc một đơn VÀ KHOÁ dòng đơn (SELECT ... FOR UPDATE) tới khi transaction kết thúc.
     * Dùng cho huỷ đơn / thu nợ: hai yêu cầu cùng lúc trên một đơn sẽ chạy LẦN LƯỢT, không chồng nhau.
     * Danh sách món (items) được nạp sau, khi truy cập, trong cùng transaction.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from SalesOrder o where o.id = :id")
    Optional<SalesOrder> findByIdForUpdate(@Param("id") Long id);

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

    // =====================================================================
    // THỐNG KÊ cho module báo cáo (giai đoạn 2 – F13, F14, F15). Đều là SQL thuần (nativeQuery)
    // và CHỈ tính đơn đã hoàn thành (status = 'COMPLETED'), không tính đơn đã huỷ.
    // Mỗi dòng kết quả là một mảng Object[]; OrderService đổi sang record cho dễ dùng.
    // =====================================================================

    /**
     * HÀNG BÁN CHẠY xếp theo SỐ LƯỢNG bán giảm dần.
     *
     * Mỗi dòng: [product_id, tên sản phẩm, đơn vị, tổng số lượng, tổng thành tiền, số đơn].
     * Ví dụ: [1, "Ống nhựa PPR D20 (4m)", "cây", 85.00, 3825000, 31]
     *
     * Ghi chú:
     *   - Tên / đơn vị lấy từ bản chụp trong dòng đơn (MAX(...) chỉ để thoả GROUP BY, mọi dòng giống nhau).
     *   - "Thành tiền" là tổng line_total, CHƯA trừ giảm giá trên tổng đơn (giảm giá không chia được cho từng món).
     *   - LIMIT :limit – lấy N dòng đầu.
     */
    @Query(value = """
            SELECT i.product_id, MAX(i.product_name), MAX(i.unit),
                   SUM(i.quantity), SUM(i.line_total), COUNT(DISTINCT o.id)
            FROM sales_order_item i
            JOIN sales_order o ON o.id = i.order_id
            WHERE o.status = 'COMPLETED' AND o.order_date >= :from AND o.order_date < :to
            GROUP BY i.product_id
            ORDER BY SUM(i.quantity) DESC, SUM(i.line_total) DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> bestSellersByQuantity(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
                                         @Param("limit") int limit);

    /**
     * HÀNG BÁN CHẠY xếp theo DOANH THU giảm dần. Cột kết quả giống bestSellersByQuantity.
     * Tại sao cần thêm cách xếp này? Đơn vị khác nhau (cái, thùng, m²) nên so số lượng không công bằng:
     * bán 100 cái co nối 3.000đ chưa chắc "chạy" hơn 2 bộ điều hoà 9 triệu.
     */
    @Query(value = """
            SELECT i.product_id, MAX(i.product_name), MAX(i.unit),
                   SUM(i.quantity), SUM(i.line_total), COUNT(DISTINCT o.id)
            FROM sales_order_item i
            JOIN sales_order o ON o.id = i.order_id
            WHERE o.status = 'COMPLETED' AND o.order_date >= :from AND o.order_date < :to
            GROUP BY i.product_id
            ORDER BY SUM(i.line_total) DESC, SUM(i.quantity) DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> bestSellersByRevenue(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to,
                                        @Param("limit") int limit);

    /**
     * Lần BÁN GẦN NHẤT của từng sản phẩm (dùng tìm hàng bán chậm).
     * Mỗi dòng: [product_id, thời điểm bán gần nhất]. Sản phẩm chưa bán lần nào thì không có dòng.
     */
    @Query(value = """
            SELECT i.product_id, MAX(o.order_date)
            FROM sales_order_item i
            JOIN sales_order o ON o.id = i.order_id
            WHERE o.status = 'COMPLETED'
            GROUP BY i.product_id
            """, nativeQuery = true)
    List<Object[]> lastSoldAtByProduct();

    /**
     * GIÁ VỐN theo ngày = Σ (giá nhập lúc bán × số lượng) của các món trong đơn hoàn thành.
     * Mỗi dòng: [ngày, giá vốn]. Dùng cùng revenueByDay để tính lợi nhuận gộp.
     */
    @Query(value = """
            SELECT DATE(o.order_date) AS day, SUM(i.cost_price * i.quantity) AS cost
            FROM sales_order_item i
            JOIN sales_order o ON o.id = i.order_id
            WHERE o.status = 'COMPLETED' AND o.order_date >= :from AND o.order_date < :to
            GROUP BY DATE(o.order_date)
            ORDER BY day
            """, nativeQuery = true)
    List<Object[]> costByDay(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
