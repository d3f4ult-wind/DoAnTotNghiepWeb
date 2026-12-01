package vn.edu.hust.qlbh.sales;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.edu.hust.qlbh.seller.Seller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ENTITY "Đơn bán hàng" (phần đầu đơn) – bảng sales_order. Các món nằm ở SalesOrderItem.
 *
 * Ví dụ: HD261129-00015 – Mẹ bán – khách Anh Tuấn – tiền hàng 825.000đ – giảm 20.000đ – tổng 805.000đ
 *        – tiền mặt – đã cọc 200.000đ (PARTIAL).
 *
 * Công thức: subtotal = Σ thành tiền các món ; totalAmount = subtotal − discountAmount.
 * (Giải thích annotation JPA: auth/AppUser; quan hệ @OneToMany: inventory/StockReceipt.)
 */
@Entity
@Table(name = "sales_order")
@Getter
@Setter
@NoArgsConstructor
public class SalesOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã đơn dạng HDyyMMdd-xxxxx, sinh sau khi có id. */
    @Column(unique = true, length = 30)
    private String code;

    /** Thời điểm bán (lúc bấm xác nhận). */
    @Column(nullable = false)
    private LocalDateTime orderDate;

    /** Người bán = người bán gắn với tài khoản đang đăng nhập lúc xác nhận đơn (D15). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id")
    private Seller seller;

    /** Tên khách (không bắt buộc) – hữu ích để tra đơn còn nợ. */
    @Column(length = 100)
    private String customerName;

    /** SĐT khách (không bắt buộc). */
    @Column(length = 20)
    private String customerPhone;

    /** Tổng tiền hàng trước giảm giá. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal subtotal = BigDecimal.ZERO;

    /** Giảm giá trên tổng đơn (VND). */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /** Tổng phải trả = subtotal − discountAmount. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** Tiền mặt / chuyển khoản. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    /** Trả đủ / trả một phần / chưa trả – tự tính trong applyPayment. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus paymentStatus;

    /** TỔNG tiền khách đã trả tới hiện tại. */
    @Column(nullable = false, precision = 15, scale = 0)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    /** Ghi chú, ví dụ "Giao chiều mai", "Hẹn cuối tháng trả nốt". */
    @Column(length = 500)
    private String note;

    /** Hoàn thành / đã huỷ. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.COMPLETED;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    /** Thời điểm huỷ (null nếu chưa huỷ). */
    private LocalDateTime cancelledAt;

    /** Các món trong đơn (cascade: lưu đơn là lưu luôn các món). */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<SalesOrderItem> items = new ArrayList<>();

    /** Thêm một món vào đơn, gán hai chiều (món biết thuộc đơn nào). */
    public void addItem(SalesOrderItem item) {
        item.setOrder(this);
        items.add(item);
    }

    /**
     * Ghi số tiền khách ĐÃ TRẢ (tổng cộng) và tự xác định trạng thái thanh toán.
     *
     * Ví dụ với totalAmount = 805.000:
     *   applyPayment(805.000) -> PAID ; applyPayment(200.000) -> PARTIAL ; applyPayment(0) -> UNPAID
     *
     * Đặt logic này trong entity (không phải service) vì nó chỉ dựa trên dữ liệu của chính đơn,
     * và được dùng ở 2 nơi: tạo đơn và thu nợ -> viết một lần, không lệch nhau.
     * Có unit test: test/.../sales/SalesOrderPaymentTest.
     *
     * @param paid tổng tiền đã trả (người gọi đảm bảo 0 <= paid <= totalAmount)
     */
    public void applyPayment(BigDecimal paid) {
        this.paidAmount = paid;
        if (paid.compareTo(totalAmount) >= 0) {        // trả >= tổng
            this.paymentStatus = PaymentStatus.PAID;
        } else if (paid.signum() == 0) {               // trả = 0
            this.paymentStatus = PaymentStatus.UNPAID;
        } else {                                       // 0 < trả < tổng
            this.paymentStatus = PaymentStatus.PARTIAL;
        }
    }

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
