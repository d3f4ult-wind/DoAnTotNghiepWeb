package vn.edu.hust.qlbh.catalog;

import org.junit.jupiter.api.Test;
import vn.edu.hust.qlbh.catalog.CatalogDtos.ProductRequest;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.inventory.StockLedger;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST: quy tắc "xoá" danh mục và chọn nhóm / NPP đã ẩn (D23 – rà soát kịch bản xấu 05/12/2026).
 * Không cần CSDL: các repository là mock.
 */
class CatalogRulesTest {

    private final CategoryRepository categoryRepo = mock(CategoryRepository.class);
    private final SupplierRepository supplierRepo = mock(SupplierRepository.class);
    private final ProductRepository productRepo = mock(ProductRepository.class);
    private final CatalogService service =
            new CatalogService(categoryRepo, supplierRepo, productRepo, mock(StockLedger.class));

    private static Category category(long id, String name, boolean active) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setActive(active);
        return c;
    }

    private static Supplier supplier(long id, String name, boolean active) {
        Supplier s = new Supplier();
        s.setId(id);
        s.setName(name);
        s.setActive(active);
        return s;
    }

    private static ProductRequest request(String code, long categoryId, Long supplierId) {
        return new ProductRequest(code, "Vòi sen", categoryId, supplierId, "bộ",
                new BigDecimal("500000"), new BigDecimal("350000"), BigDecimal.ONE, null);
    }

    @Test
    void cannotHideCategoryThatStillHasProducts() {
        when(categoryRepo.findById(1L)).thenReturn(Optional.of(category(1, "Gạch", true)));
        when(productRepo.countByCategoryIdAndActiveTrue(1L)).thenReturn(6L);

        assertThatThrownBy(() -> service.deactivateCategory(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("còn 6 sản phẩm");
    }

    @Test
    void editingProductKeepsItsInactiveSupplier() {
        Category cat = category(1, "Thiết bị vệ sinh", true);
        Supplier oldSupplier = supplier(9, "NPP cũ", false);   // đã ngừng hợp tác
        Product p = new Product();
        p.setId(5L);
        p.setCategory(cat);
        p.setSupplier(oldSupplier);
        when(productRepo.findById(5L)).thenReturn(Optional.of(p));
        when(categoryRepo.findById(1L)).thenReturn(Optional.of(cat));
        when(supplierRepo.findById(9L)).thenReturn(Optional.of(oldSupplier));

        // Sửa giá nhưng giữ nguyên NPP cũ -> vẫn lưu được, NPP không bị mất.
        var res = service.updateProduct(5L, request(null, 1L, 9L));
        assertThat(res.supplierId()).isEqualTo(9L);
        assertThat(res.supplierActive()).isFalse();
    }

    @Test
    void cannotPickAnotherInactiveSupplier() {
        Category cat = category(1, "Thiết bị vệ sinh", true);
        Product p = new Product();
        p.setId(5L);
        p.setCategory(cat);
        when(productRepo.findById(5L)).thenReturn(Optional.of(p));
        when(categoryRepo.findById(1L)).thenReturn(Optional.of(cat));
        when(supplierRepo.findById(9L)).thenReturn(Optional.of(supplier(9, "NPP cũ", false)));

        assertThatThrownBy(() -> service.updateProduct(5L, request(null, 1L, 9L)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("ngừng hợp tác");
    }

    @Test
    void duplicateProductCodeIsRejectedWithClearMessage() {
        Product other = new Product();
        other.setId(2L);
        other.setName("Ống PPR D20");
        when(productRepo.findFirstByCode("SP001")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.createProduct(request("SP001", 1L, null)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Ống PPR D20");
    }

    @Test
    void restoringProductRequiresActiveCategory() {
        Product p = new Product();
        p.setId(5L);
        p.setActive(false);
        p.setCategory(category(1, "Gạch", false));
        when(productRepo.findById(5L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> service.restoreProduct(5L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Khôi phục nhóm hàng trước");
    }
}
