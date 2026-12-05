package vn.edu.hust.qlbh.sales;

import vn.edu.hust.qlbh.common.Limits;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CÁC DTO của module Bán hàng (giải thích DTO: catalog/CatalogDtos).
 * Ví dụ JSON đầy đủ: docs/frontendInstruction.md mục 4.7.
 */
public final class OrderDtos {

    private OrderDtos() {
    }

    /**
     * XÁC NHẬN ĐƠN (D18): frontend gửi toàn bộ giỏ hàng + thông tin thanh toán trong một lần.
     *
     * Không có "sellerId": người bán = người đang đăng nhập (D15), controller tự lấy. Nếu client lỡ gửi
     * trường lạ, Spring Boot bỏ qua (mặc định không báo lỗi trường không khai báo).
     *
     * @param paymentMethod      CASH / TRANSFER, bắt buộc
     * @param discountAmount     giảm giá trên tổng đơn, null = 0
     * @param paidAmount         tiền khách đã trả. null = trả đủ; nhỏ hơn tổng = đặt cọc / nợ; 0 = nợ toàn bộ
     * @param allowNegativeStock true = người bán xác nhận "vẫn bán" dù hệ thống báo không đủ tồn
     *                           (sổ sách lệch so với thực tế); "boolean" thường nên không gửi thì = false
     * @param items              các món, ít nhất 1
     */
    public record CreateOrderRequest(
            @Size(max = 100) String customerName,
            @Size(max = 20) @Pattern(regexp = Limits.PHONE_REGEX, message = Limits.PHONE_MESSAGE) String customerPhone,
            @NotNull PaymentMethod paymentMethod,
            @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal discountAmount,
            @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal paidAmount,
            @Size(max = 500) String note,
            boolean allowNegativeStock,
            @NotEmpty @Size(max = 200) @Valid List<@NotNull Item> items) {

        /**
         * Một món trong giỏ.
         *
         * @param unitPrice giá bán thực tế; null = dùng giá niêm yết của sản phẩm
         */
        public record Item(
                @NotNull Long productId,
                @NotNull @Positive @Digits(integer = 7, fraction = 2) @DecimalMax(Limits.MAX_QTY) BigDecimal quantity,
                @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal unitPrice) {
        }
    }

    /**
     * THU NỢ / thu tiền còn lại.
     *
     * @param paidAmount TỔNG tiền khách đã trả từ đầu tới giờ (KHÔNG phải số trả thêm lần này).
     *                   Ví dụ: đã cọc 200.000, hôm nay trả thêm 300.000 -> gửi 500.000.
     *                   Tại sao gửi tổng? Mạng chập chờn khiến frontend gửi lặp 2 lần thì kết quả vẫn đúng;
     *                   còn gửi "cộng thêm" thì sẽ bị cộng 2 lần.
     */
    public record UpdatePaymentRequest(@NotNull @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal paidAmount,
                                       @Size(max = 500) String note) {
    }

    /**
     * Một sản phẩm bị thiếu hàng – nằm trong "details" của lỗi INSUFFICIENT_STOCK.
     * Ví dụ: {"productId":25,"productName":"Bình nóng lạnh 30L","requested":1,"available":0}
     */
    public record StockShortage(Long productId, String productName, BigDecimal requested, BigDecimal available) {
    }

    /** Một món trong đơn trả về. */
    public record OrderItemResponse(Long productId, String productName, String unit, BigDecimal quantity,
                                    BigDecimal listPrice, BigDecimal unitPrice, BigDecimal lineTotal) {
        static OrderItemResponse from(SalesOrderItem i) {
            return new OrderItemResponse(i.getProduct().getId(), i.getProductName(), i.getUnit(), i.getQuantity(),
                    i.getListPrice(), i.getUnitPrice(), i.getLineTotal());
        }
    }

    /** Đơn hàng đầy đủ (kèm món) – trả về khi xác nhận đơn, xem chi tiết, thu nợ, huỷ. */
    public record OrderResponse(Long id, String code, LocalDateTime orderDate, Long sellerId, String sellerName,
                                String customerName, String customerPhone,
                                BigDecimal subtotal, BigDecimal discountAmount, BigDecimal totalAmount,
                                PaymentMethod paymentMethod, PaymentStatus paymentStatus, BigDecimal paidAmount,
                                BigDecimal remainingAmount, String note, OrderStatus status,
                                List<OrderItemResponse> items) {
        /** Gọi trong transaction (seller, items là LAZY). */
        static OrderResponse from(SalesOrder o) {
            return new OrderResponse(o.getId(), o.getCode(), o.getOrderDate(),
                    o.getSeller().getId(), o.getSeller().getName(),
                    o.getCustomerName(), o.getCustomerPhone(),
                    o.getSubtotal(), o.getDiscountAmount(), o.getTotalAmount(),
                    o.getPaymentMethod(), o.getPaymentStatus(), o.getPaidAmount(),
                    // Còn nợ = tổng − đã trả; .max(ZERO) để không bao giờ âm.
                    o.getTotalAmount().subtract(o.getPaidAmount()).max(BigDecimal.ZERO),
                    o.getNote(), o.getStatus(),
                    o.getItems().stream().map(OrderItemResponse::from).toList());
        }
    }

    /** Một dòng trong danh sách lịch sử đơn (không kèm món, cho nhẹ). */
    public record OrderSummary(Long id, String code, LocalDateTime orderDate, String sellerName,
                               String customerName, BigDecimal totalAmount, BigDecimal paidAmount,
                               PaymentMethod paymentMethod, PaymentStatus paymentStatus, OrderStatus status) {
        static OrderSummary from(SalesOrder o) {
            return new OrderSummary(o.getId(), o.getCode(), o.getOrderDate(), o.getSeller().getName(),
                    o.getCustomerName(), o.getTotalAmount(), o.getPaidAmount(),
                    o.getPaymentMethod(), o.getPaymentStatus(), o.getStatus());
        }
    }

    /**
     * Doanh thu một ngày – "API nội bộ" cho module báo cáo (D13).
     *
     * @param day        ngày
     * @param orderCount số đơn hoàn thành
     * @param revenue    tổng doanh thu
     */
    public record DailyRevenue(LocalDate day, long orderCount, BigDecimal revenue) {
    }

    /**
     * Doanh số một sản phẩm trong kỳ – "API nội bộ" cho báo cáo hàng bán chạy (D13).
     *
     * @param quantitySold tổng số lượng bán
     * @param revenue      tổng thành tiền (chưa trừ giảm giá tổng đơn)
     * @param orderCount   số đơn có sản phẩm này
     */
    public record ProductSales(Long productId, String productName, String unit,
                               BigDecimal quantitySold, BigDecimal revenue, long orderCount) {
    }

    /**
     * Giá vốn một ngày – "API nội bộ" cho báo cáo lợi nhuận gộp (D13).
     *
     * @param cost Σ (giá nhập lúc bán × số lượng) của các món bán trong ngày
     */
    public record DailyCost(LocalDate day, BigDecimal cost) {
    }

    /** Cách xếp hạng hàng bán chạy: theo số lượng hoặc theo doanh thu. */
    public enum SalesRankBy { QUANTITY, REVENUE }
}
