package vn.edu.hust.qlbh.catalog;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY bảng product.
 *
 * Theo D13 (modular monolith), CHỈ module catalog được gọi repository này.
 * Module khác (bán hàng, kho) phải gọi qua CatalogService (ví dụ lockProductsForUpdate).
 *
 * Các câu @Query viết bằng JPQL: giống SQL nhưng dùng TÊN CLASS / TÊN TRƯỜNG Java
 * (Product, p.category) thay vì tên bảng / tên cột (product, category_id).
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Tìm nhanh sản phẩm đang kinh doanh theo tên HOẶC mã, có thể lọc theo nhóm hàng.
     *
     * Ví dụ: search("ppr", null) -> mọi sản phẩm có "ppr" trong tên/mã (không phân biệt hoa thường).
     *        search(null, 7)     -> mọi sản phẩm nhóm id 7 (Gạch ốp lát).
     *
     * Giải thích câu truy vấn:
     *   - "join fetch p.category": đọc luôn nhóm hàng trong CÙNG một câu SQL (tránh đọc lẻ từng dòng).
     *   - "left join fetch p.supplier": như trên, "left" vì nhà phân phối có thể không có.
     *   - ":q is null or ...": nếu không truyền từ khoá thì bỏ qua điều kiện này.
     *   - lower(...) like lower('%từ khoá%'): tìm chứa chuỗi, không phân biệt hoa thường.
     *
     * @param q          từ khoá, null = không lọc
     * @param categoryId mã nhóm hàng, null = mọi nhóm
     * @param includeInactive true = lấy cả sản phẩm đã ngừng kinh doanh (xếp sau sản phẩm đang bán)
     * @return danh sách sắp theo tên
     */
    // @Query: tự viết câu truy vấn thay vì để Spring đoán từ tên hàm.
    // Dấu """ ... """ (text block, Java 15+): chuỗi nhiều dòng.
    @Query("""
            select p from Product p
              join fetch p.category
              left join fetch p.supplier
            where (:includeInactive = true or p.active = true)
              and (:q is null or lower(p.name) like lower(concat('%', :q, '%'))
                              or lower(p.code) like lower(concat('%', :q, '%')))
              and (:categoryId is null or p.category.id = :categoryId)
            order by p.active desc, p.name
            """)
    // @Param("q"): gắn tham số Java vào chỗ :q trong câu truy vấn.
    List<Product> search(@Param("q") String q, @Param("categoryId") Long categoryId,
                         @Param("includeInactive") boolean includeInactive);

    /**
     * Số sản phẩm ĐANG KINH DOANH thuộc một nhóm. Spring Data tự hiểu "CategoryId" = category.id.
     * Ví dụ: countByCategoryIdAndActiveTrue(7) -> SELECT COUNT(*) FROM product WHERE category_id = 7 AND active = true
     */
    long countByCategoryIdAndActiveTrue(Long categoryId);

    /** Số sản phẩm đang kinh doanh gắn một nhà phân phối. */
    long countBySupplierIdAndActiveTrue(Long supplierId);

    /** Sản phẩm có mã này (kể cả đã ngừng kinh doanh) – để chặn trùng mã. */
    Optional<Product> findFirstByCode(String code);

    /**
     * Đọc và KHOÁ các dòng sản phẩm (SQL: SELECT ... FOR UPDATE) – dùng khi bán / nhập / kiểm kê / huỷ đơn.
     *
     * Tại sao phải khoá? Ví dụ còn đúng 1 bình nóng lạnh: Mẹ bán trên máy ở quán, cùng lúc chị con gái
     * bán trên điện thoại. Không khoá thì cả hai cùng thấy "còn 1" và cùng bán -> tồn thành -1.
     * Có khoá: người thứ hai phải ĐỢI người thứ nhất xong (commit) rồi mới đọc -> thấy "còn 0" -> báo thiếu hàng.
     * Khoá tự mở khi transaction kết thúc.
     *
     * "order by p.id": luôn khoá theo cùng thứ tự id để tránh DEADLOCK (hai giao dịch khoá chéo
     * nhau rồi cùng chờ nhau mãi).
     *
     * @param ids danh sách mã sản phẩm cần khoá
     * @return các sản phẩm tìm thấy (có thể thiếu nếu id không tồn tại – người gọi tự kiểm tra)
     */
    // @Lock(PESSIMISTIC_WRITE): "khoá bi quan để ghi" – Hibernate thêm "FOR UPDATE" vào câu SQL.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);

    /**
     * Sản phẩm SẮP HẾT hoặc HẾT HÀNG (tồn <= ngưỡng), hàng ít nhất lên đầu.
     *
     * @return danh sách để hiện cảnh báo
     */
    @Query("""
            select p from Product p join fetch p.category
            where p.active = true and p.stockQty <= p.lowStockThreshold
            order by p.stockQty, p.name
            """)
    List<Product> findLowStock();

    /**
     * Sản phẩm đang kinh doanh và CÒN TỒN (> 0) – dùng cho báo cáo hàng bán chậm
     * (hàng hết rồi thì không còn "đọng vốn" nên không cần cảnh báo bán chậm).
     */
    @Query("""
            select p from Product p join fetch p.category
            where p.active = true and p.stockQty > 0
            order by p.name
            """)
    List<Product> findActiveInStock();
}
