package vn.edu.hust.qlbh.inventory;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.hust.qlbh.catalog.Supplier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ENTITY "Phiếu nhập hàng" (phần đầu phiếu) – bảng stock_receipt.
 * Các dòng hàng của phiếu nằm ở StockReceiptItem (bảng stock_receipt_item).
 *
 * Ví dụ: phiếu PN261130-00003, nhà phân phối "NPP Điện nước A", 2 dòng hàng, tổng 3.200.000đ.
 */
@Entity
@Table(name = "stock_receipt")
@Getter
@Setter
@NoArgsConstructor
public class StockReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã phiếu dạng PNyyMMdd-xxxxx, sinh sau khi có id (xem InventoryService.createReceipt). */
    @Column(unique = true, length = 30)
    private String code;

    /** Ngày giờ nhập. */
    @Column(nullable = false)
    private LocalDateTime receiptDate;

    /** Nhà phân phối (không bắt buộc). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(length = 500)
    private String note;

    /** Tổng tiền nhập = tổng các dòng. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * Các dòng hàng của phiếu.
     *
     * @OneToMany(mappedBy = "receipt"): quan hệ "một phiếu – nhiều dòng"; khoá ngoại nằm ở phía
     *   StockReceiptItem (trường "receipt"), bảng này không có cột nào thêm.
     * cascade = ALL: lưu / xoá phiếu thì tự lưu / xoá các dòng -> chỉ cần save(phiếu).
     * orphanRemoval = true: bỏ một dòng khỏi danh sách thì dòng đó bị xoá trong CSDL.
     * @OrderBy("id"): đọc ra theo thứ tự id.
     */
    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<StockReceiptItem> items = new ArrayList<>();

    /**
     * Thêm một dòng vào phiếu. Luôn dùng hàm này (không items.add trực tiếp) để gán hai chiều:
     * dòng biết nó thuộc phiếu nào (item.receipt), và phiếu có dòng trong danh sách.
     */
    public void addItem(StockReceiptItem item) {
        item.setReceipt(this);   // "this" = chính đối tượng phiếu hiện tại
        items.add(item);
    }

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
