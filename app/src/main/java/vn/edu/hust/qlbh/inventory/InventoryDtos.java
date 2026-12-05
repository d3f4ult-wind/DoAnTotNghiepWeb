package vn.edu.hust.qlbh.inventory;

import vn.edu.hust.qlbh.common.Limits;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CÁC DTO của module Kho (giải thích DTO: catalog/CatalogDtos).
 * Ví dụ JSON đầy đủ: docs/frontendInstruction.md mục 4.8.
 */
public final class InventoryDtos {

    private InventoryDtos() {
    }

    /**
     * Tạo phiếu nhập hàng.
     *
     * Ví dụ: {"supplierId":1,"note":"Nhập đầu tháng","updateCostPrice":true,
     *         "items":[{"productId":1,"quantity":50,"costPrice":32000}]}
     *
     * @param supplierId      nhà phân phối, không bắt buộc
     * @param updateCostPrice null hoặc true = giá nhập của sản phẩm đổi theo giá nhập lần này
     * @param items           ít nhất 1 dòng (@NotEmpty); @Valid = kiểm tra cả từng dòng bên trong
     */
    public record CreateReceiptRequest(
            Long supplierId,
            @Size(max = 500) String note,
            Boolean updateCostPrice,
            @NotEmpty @Size(max = 200) @Valid List<@NotNull Item> items) {

        /**
         * Một dòng của phiếu nhập.
         *
         * @param quantity  @Positive: phải > 0
         * @param costPrice giá nhập, >= 0
         */
        public record Item(
                @NotNull Long productId,
                @NotNull @Positive @Digits(integer = 7, fraction = 2) @DecimalMax(Limits.MAX_QTY) BigDecimal quantity,
                @NotNull @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal costPrice) {
        }
    }

    /** Phiếu nhập trả về (tóm tắt, không kèm từng dòng). */
    public record ReceiptResponse(Long id, String code, LocalDateTime receiptDate,
                                  String supplierName, BigDecimal totalAmount, int itemCount) {
        /** Đổi entity -> DTO. Gọi trong transaction (supplier, items là LAZY). */
        static ReceiptResponse from(StockReceipt r) {
            return new ReceiptResponse(r.getId(), r.getCode(), r.getReceiptDate(),
                    r.getSupplier() == null ? null : r.getSupplier().getName(),
                    r.getTotalAmount(), r.getItems().size());
        }
    }

    /**
     * Kiểm kê: nhập SỐ ĐẾM THỰC TẾ, hệ thống tự tính chênh lệch so với tồn trên máy.
     *
     * Ví dụ: hệ thống ghi 120, đếm thực tế được 118 -> {"productId":1,"actualQty":118,"note":"Hỏng 2 cây"}
     *        -> sổ kho ghi ADJUSTMENT -2.
     */
    public record AdjustStockRequest(
            @NotNull Long productId,
            @NotNull @PositiveOrZero @Digits(integer = 7, fraction = 2) @DecimalMax(Limits.MAX_QTY) BigDecimal actualQty,
            @Size(max = 255) String note) {
    }

    /** Một dòng sổ kho trả về. */
    public record MovementResponse(Long id, MovementType type, BigDecimal quantityChange,
                                   BigDecimal stockAfter, String refType, Long refId,
                                   String note, LocalDateTime createdAt) {
        static MovementResponse from(StockMovement m) {
            return new MovementResponse(m.getId(), m.getMovementType(), m.getQuantityChange(),
                    m.getStockAfter(), m.getRefType(), m.getRefId(), m.getNote(), m.getCreatedAt());
        }
    }
}
