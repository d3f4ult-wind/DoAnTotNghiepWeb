package vn.edu.hust.qlbh.catalog;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.catalog.CatalogDtos.*;

import java.util.List;

/**
 * CONTROLLER DANH MỤC – nhóm hàng, nhà phân phối, sản phẩm.
 * Chỉ nhận yêu cầu và gọi CatalogService; không chứa nghiệp vụ.
 * Mô tả API cho frontend: docs/frontendInstruction.md mục 4.3 – 4.5.
 *
 * Quy ước REST dùng trong dự án:
 *   GET    = đọc            POST   = thêm mới (trả 201 Created)
 *   PUT    = sửa toàn bộ    DELETE = "xoá" (ở đây là ẩn, trả 204 No Content)
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    // ===== /api/categories – nhóm hàng =====

    /** GET /api/categories – danh sách nhóm hàng. */
    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return catalogService.listCategories();
    }

    /** POST /api/categories – thêm nhóm hàng. */
    @PostMapping("/categories")
    // @ResponseStatus(CREATED): trả mã 201 thay vì 200 mặc định (chuẩn REST cho "đã tạo mới").
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest req) {
        return catalogService.saveCategory(null, req);
    }

    /** PUT /api/categories/{id} – sửa tên nhóm hàng. */
    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest req) {
        return catalogService.saveCategory(id, req);
    }

    /** DELETE /api/categories/{id} – ẩn nhóm hàng. */
    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)   // 204: thành công, không có nội dung trả về
    public void deleteCategory(@PathVariable Long id) {
        catalogService.deactivateCategory(id);
    }

    // ===== /api/suppliers – nhà phân phối =====

    @GetMapping("/suppliers")
    public List<SupplierResponse> suppliers() {
        return catalogService.listSuppliers();
    }

    @PostMapping("/suppliers")
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse createSupplier(@Valid @RequestBody SupplierRequest req) {
        return catalogService.saveSupplier(null, req);
    }

    @PutMapping("/suppliers/{id}")
    public SupplierResponse updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierRequest req) {
        return catalogService.saveSupplier(id, req);
    }

    @DeleteMapping("/suppliers/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSupplier(@PathVariable Long id) {
        catalogService.deactivateSupplier(id);
    }

    // ===== /api/products – sản phẩm =====

    /**
     * GET /api/products?q=ống&categoryId=1 – tìm sản phẩm.
     *
     * @param q          @RequestParam(required = false): tham số trên URL, không bắt buộc
     * @param categoryId lọc theo nhóm, không bắt buộc
     */
    @GetMapping("/products")
    public List<ProductResponse> products(@RequestParam(required = false) String q,
                                          @RequestParam(required = false) Long categoryId) {
        return catalogService.searchProducts(q, categoryId);
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Long id) {
        return catalogService.getProduct(id);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest req) {
        return catalogService.createProduct(req);
    }

    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        return catalogService.updateProduct(id, req);
    }

    /** DELETE /api/products/{id} – ngừng kinh doanh (ẩn). */
    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        catalogService.deactivateProduct(id);
    }
}
