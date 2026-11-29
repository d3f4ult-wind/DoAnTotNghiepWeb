package vn.edu.hust.qlbh.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.hust.qlbh.catalog.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ENTITY "Dòng sổ kho" – bảng stock_movement. Mỗi lần tồn kho thay đổi ghi đúng MỘT dòng.
 *
 * Ví dụ sổ kho của "Ống PPR D20":
 *   OPENING  +120  tồn sau 120   (tồn đầu kỳ)
 *   SALE       -5  tồn sau 115   (đơn HD261129-00015)
 *   RECEIPT   +50  tồn sau 165   (phiếu nhập PN261130-00003)
 *   ADJUSTMENT -2  tồn sau 163   (kiểm kê: hỏng 2 cây)
 *
 * Tại sao cần sổ kho? Khi tồn trên hệ thống lệch với thực tế, chủ quán xem sổ để biết lệch từ lúc nào,
 * do giao dịch nào. Chỉ lưu "tồn hiện tại" thì không truy vết được.
 */
@Entity
@Table(name = "stock_movement")
@Getter
@Setter
@NoArgsConstructor
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Sản phẩm bị thay đổi tồn. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    /**
     * Loại biến động.
     * @Enumerated(EnumType.STRING): lưu TÊN enum ("SALE") thay vì số thứ tự (0, 1, 2…).
     * Lưu tên thì thêm / đổi thứ tự enum sau này không làm sai dữ liệu cũ.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MovementType movementType;

    /** Số lượng thay đổi: dương = tăng, âm = giảm. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantityChange;

    /** Tồn kho NGAY SAU lần thay đổi này. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal stockAfter;

    /** Loại chứng từ gốc: "SALES_ORDER" (đơn bán), "STOCK_RECEIPT" (phiếu nhập) hoặc null. */
    @Column(length = 30)
    private String refType;

    /** Id của chứng từ gốc (id đơn bán / phiếu nhập). */
    private Long refId;

    /** Ghi chú, ví dụ mã đơn hoặc lý do kiểm kê. */
    private String note;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
