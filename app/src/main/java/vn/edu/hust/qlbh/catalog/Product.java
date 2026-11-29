package vn.edu.hust.qlbh.catalog;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ENTITY "Sản phẩm" – bảng product. Lưu thông tin hàng hoá + TỒN KHO HIỆN TẠI.
 *
 * Ví dụ một dòng: SP001 – "Ống nhựa PPR D20 (4m)" – nhóm Điện nước – đơn vị "cây"
 *   – giá bán 45.000đ – giá nhập 33.000đ – tồn 120 – ngưỡng sắp hết 20.
 *
 * QUY TẮC QUAN TRỌNG: trường stockQty CHỈ được thay đổi qua inventory.StockLedger,
 * để mọi lần tồn kho thay đổi đều có một dòng trong sổ kho (stock_movement) giải thích lý do.
 *
 * Biến thể (khác màu / kích thước) = một sản phẩm riêng (D16).
 */
@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã sản phẩm do quán tự đặt (không bắt buộc), nếu có thì không trùng. Ví dụ "SP001". */
    @Column(unique = true, length = 50)
    private String code;

    /** Tên sản phẩm, bắt buộc. */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * Nhóm hàng của sản phẩm (bắt buộc).
     *
     * @ManyToOne: quan hệ "nhiều sản phẩm – một nhóm hàng". Trong CSDL là cột khoá ngoại category_id.
     * fetch = LAZY: KHÔNG tự đọc nhóm hàng khi đọc sản phẩm, chỉ đọc khi code thật sự gọi
     *   product.getCategory().getName() -> đỡ tốn câu SQL. Lưu ý: phải gọi bên trong transaction,
     *   nếu không sẽ lỗi LazyInitializationException.
     * optional = false: bắt buộc phải có.
     * @JoinColumn(name = "category_id"): tên cột khoá ngoại.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    /** Nhà phân phối (không bắt buộc) – cột supplier_id. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /** Đơn vị tính cố định: cái, bộ, viên, thùng, m², mét, cuộn… (D07 – không quy đổi giữa các đơn vị). */
    @Column(nullable = false, length = 20)
    private String unit;

    /**
     * Giá bán niêm yết (VND).
     * precision = 15, scale = 0 tương ứng DECIMAL(15,0): tối đa 15 chữ số, không có phần lẻ.
     */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal salePrice = BigDecimal.ZERO;

    /** Giá nhập gần nhất (VND) – dùng tính lợi nhuận gộp. Thông tin nhạy cảm. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal costPrice = BigDecimal.ZERO;

    /** Tồn kho hiện tại. DECIMAL(12,2) vì có hàng bán lẻ được, ví dụ 45,5 m² gạch. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal stockQty = BigDecimal.ZERO;

    /** Ngưỡng "sắp hết" riêng từng sản phẩm. Tồn <= ngưỡng -> cảnh báo sắp hết. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lowStockThreshold = BigDecimal.ZERO;

    /** false = ngừng kinh doanh (ẩn). Không xoá thật vì sản phẩm có thể nằm trong đơn cũ. */
    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /** Trước khi INSERT: điền thời điểm tạo và sửa. */
    @PrePersist
    void prePersist() {
        // Gán liên tiếp: updatedAt = now, rồi createdAt = cùng giá trị đó.
        createdAt = updatedAt = LocalDateTime.now();
    }

    /** Trước khi UPDATE: cập nhật thời điểm sửa. (@PreUpdate: "trước khi cập nhật".) */
    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Tình trạng tồn kho để hiển thị (còn / sắp hết / hết).
     *
     * Ví dụ với ngưỡng 20: tồn 0 -> OUT ; tồn 15 -> LOW ; tồn 20 -> LOW ; tồn 21 -> IN_STOCK
     *
     * @return một trong IN_STOCK, LOW, OUT
     */
    public CatalogDtos.StockStatus stockStatus() {
        // signum(): dấu của số: -1 (âm), 0 (bằng 0), 1 (dương).
        // <= 0 bao gồm cả tồn âm (trường hợp đã "vẫn bán" khi sổ sách lệch).
        if (stockQty.signum() <= 0) {
            return CatalogDtos.StockStatus.OUT;
        }
        // compareTo: > 0 nếu lớn hơn, 0 nếu bằng, < 0 nếu nhỏ hơn (BigDecimal không dùng được dấu < >).
        if (stockQty.compareTo(lowStockThreshold) <= 0) {
            return CatalogDtos.StockStatus.LOW;
        }
        return CatalogDtos.StockStatus.IN_STOCK;
    }
}
