package vn.edu.hust.qlbh.sales;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.hust.qlbh.catalog.Product;

import java.math.BigDecimal;

/**
 * ENTITY "Món trong đơn" – bảng sales_order_item.
 *
 * Lưu BẢN CHỤP tên, đơn vị, giá niêm yết, giá bán thực tế, giá nhập TẠI THỜI ĐIỂM BÁN (quyết định D11).
 * Ví dụ: hôm nay bán gạch 60x60 giá 320.000đ; tháng sau quán tăng giá lên 350.000đ.
 *   Nếu chỉ lưu product_id rồi lấy giá hiện tại -> báo cáo doanh thu tháng này bị tính sai thành 350.000đ.
 *   Lưu bản chụp -> đơn cũ luôn đúng 320.000đ.
 */
@Entity
@Table(name = "sales_order_item")
@Getter
@Setter
@NoArgsConstructor
public class SalesOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Đơn chứa món này – cột order_id. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id")
    private SalesOrder order;

    /** Sản phẩm (để tra cứu, trừ / hoàn kho). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    /** Tên sản phẩm lúc bán (bản chụp). */
    @Column(nullable = false, length = 200)
    private String productName;

    /** Đơn vị lúc bán (bản chụp). */
    @Column(nullable = false, length = 20)
    private String unit;

    /** Số lượng bán (> 0, có thể lẻ). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    /** Giá niêm yết lúc bán. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal listPrice;

    /** Giá bán thực tế – có thể thấp hơn niêm yết (giảm giá khách quen, phỏng vấn câu 9). */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal unitPrice;

    /** Giá nhập lúc bán – để tính lợi nhuận gộp. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal costPrice;

    /** Thành tiền = giá bán thực tế × số lượng (làm tròn đồng). */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal lineTotal;
}
