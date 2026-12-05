package vn.edu.hust.qlbh.catalog;

import vn.edu.hust.qlbh.common.Limits;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * CÁC DTO của module Danh mục – "khuôn" dữ liệu gửi lên / trả về qua API.
 *
 * DTO (Data Transfer Object) là gì? Class chỉ chứa dữ liệu để trao đổi với frontend.
 * Tại sao không trả thẳng Entity?
 *   - Entity có quan hệ LAZY (category, supplier) -> đổi sang JSON dễ lỗi hoặc kéo theo cả CSDL.
 *   - Chọn được trường nào lộ ra ngoài.
 *   - Đổi cấu trúc bảng không làm vỡ API của frontend.
 *
 * Các annotation kiểm tra dữ liệu (chỉ có hiệu lực khi controller ghi @Valid):
 *   @NotBlank       chuỗi bắt buộc, không rỗng
 *   @NotNull        bắt buộc có giá trị
 *   @PositiveOrZero số >= 0
 *   @Size(max = n)  tối đa n ký tự
 * Vi phạm -> lỗi VALIDATION_ERROR (xem common/GlobalExceptionHandler).
 *
 * Gom nhiều record vào một file cho gọn; dùng ở nơi khác: CatalogDtos.ProductResponse, ...
 */
public final class CatalogDtos {

    /** Không cho tạo đối tượng – class này chỉ là "hộp" chứa các record. */
    private CatalogDtos() {
    }

    /** Thêm / sửa nhóm hàng. Ví dụ: {"name":"Sơn"} */
    public record CategoryRequest(@NotBlank @Size(max = 100) String name) {
    }

    /** Nhóm hàng trả về. Ví dụ: {"id":8,"name":"Sơn"} */
    public record CategoryResponse(Long id, String name, boolean active) {
        /** Đổi entity -> DTO. */
        public static CategoryResponse from(Category c) {
            return new CategoryResponse(c.getId(), c.getName(), c.isActive());
        }
    }

    /** Thêm / sửa nhà phân phối. Chỉ name bắt buộc. */
    public record SupplierRequest(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 20) @Pattern(regexp = Limits.PHONE_REGEX, message = Limits.PHONE_MESSAGE) String phone,
            @Size(max = 255) String address,
            @Size(max = 500) String note) {
    }

    /** Nhà phân phối trả về. */
    public record SupplierResponse(Long id, String name, String phone, String address, String note, boolean active) {
        public static SupplierResponse from(Supplier s) {
            return new SupplierResponse(s.getId(), s.getName(), s.getPhone(), s.getAddress(), s.getNote(),
                    s.isActive());
        }
    }

    /**
     * Thêm / sửa sản phẩm.
     *
     * Ví dụ: {"code":"SP100","name":"Vòi sen tắm","categoryId":6,"supplierId":2,"unit":"bộ",
     *         "salePrice":950000,"costPrice":700000,"lowStockThreshold":3,"initialStock":10}
     *
     * @param initialStock tồn đầu kỳ – CHỈ dùng khi thêm mới (ghi sổ kho loại OPENING);
     *                     khi sửa thì bỏ qua (muốn đổi tồn phải nhập hàng hoặc kiểm kê)
     */
    public record ProductRequest(
            @Size(max = 50) String code,
            @NotBlank @Size(max = 200) String name,
            @NotNull Long categoryId,
            Long supplierId,
            @NotBlank @Size(max = 20) String unit,
            @NotNull @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal salePrice,
            @NotNull @PositiveOrZero @Digits(integer = 11, fraction = 0) @DecimalMax(Limits.MAX_MONEY) BigDecimal costPrice,
            @PositiveOrZero @Digits(integer = 7, fraction = 2) @DecimalMax(Limits.MAX_QTY) BigDecimal lowStockThreshold,
            @PositiveOrZero @Digits(integer = 7, fraction = 2) @DecimalMax(Limits.MAX_QTY) BigDecimal initialStock) {
    }

    /**
     * Tình trạng tồn kho. "enum" = kiểu chỉ nhận một trong vài giá trị cố định.
     * IN_STOCK = còn hàng, LOW = sắp hết (tồn <= ngưỡng), OUT = hết hàng (tồn <= 0).
     */
    public enum StockStatus { IN_STOCK, LOW, OUT }

    /** Sản phẩm trả về (dùng chung cho mọi API trả sản phẩm). Ví dụ JSON: docs/frontendInstruction.md mục 4.5. */
    public record ProductResponse(
            Long id, String code, String name,
            Long categoryId, String categoryName,
            Long supplierId, String supplierName,
            String unit, BigDecimal salePrice, BigDecimal costPrice,
            BigDecimal stockQty, BigDecimal lowStockThreshold, StockStatus stockStatus,
            // active: sản phẩm còn kinh doanh; categoryActive / supplierActive: nhóm / NPP còn dùng
            // (supplierActive = null khi sản phẩm không gắn NPP). Giao diện dùng để hiện "(đã ẩn)".
            boolean active, boolean categoryActive, Boolean supplierActive) {

        /**
         * Đổi entity -> DTO.
         * PHẢI gọi bên trong transaction vì category / supplier là LAZY (xem Product).
         */
        public static ProductResponse from(Product p) {
            return new ProductResponse(
                    p.getId(), p.getCode(), p.getName(),
                    p.getCategory().getId(), p.getCategory().getName(),
                    // Nhà phân phối có thể null -> kiểm tra trước khi gọi getId() để tránh NullPointerException.
                    p.getSupplier() == null ? null : p.getSupplier().getId(),
                    p.getSupplier() == null ? null : p.getSupplier().getName(),
                    p.getUnit(), p.getSalePrice(), p.getCostPrice(),
                    p.getStockQty(), p.getLowStockThreshold(), p.stockStatus(),
                    p.isActive(), p.getCategory().isActive(),
                    p.getSupplier() == null ? null : p.getSupplier().isActive());
        }
    }
}
