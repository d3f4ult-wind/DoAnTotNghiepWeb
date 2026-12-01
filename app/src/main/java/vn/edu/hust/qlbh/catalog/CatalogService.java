package vn.edu.hust.qlbh.catalog;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import vn.edu.hust.qlbh.catalog.CatalogDtos.*;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.common.Money;
import vn.edu.hust.qlbh.inventory.MovementType;
import vn.edu.hust.qlbh.inventory.StockLedger;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * NGHIỆP VỤ DANH MỤC: nhóm hàng, nhà phân phối, sản phẩm.
 *
 * Service là gì? Lớp chứa LOGIC NGHIỆP VỤ. Controller gọi Service; Service gọi Repository để đọc / ghi CSDL.
 *
 * Class này gồm 2 phần:
 *   1. Hàm cho CatalogController (API /api/categories, /api/suppliers, /api/products).
 *   2. "API NỘI BỘ" cho module khác (bán hàng, kho) – theo D13, module khác KHÔNG được gọi thẳng
 *      ProductRepository / SupplierRepository mà phải đi qua các hàm public ở mục cuối file.
 */
@Service
@RequiredArgsConstructor
public class CatalogService {

    // Các đối tượng mà service này cần. "final" + @RequiredArgsConstructor -> Spring tự truyền vào.
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockLedger stockLedger;   // của module kho – dùng khi tạo sản phẩm có tồn đầu kỳ

    // =====================================================================
    // 1a. NHÓM HÀNG
    // =====================================================================

    /**
     * Danh sách nhóm hàng đang dùng, sắp theo tên.
     */
    // @Transactional(readOnly = true): giao dịch CHỈ ĐỌC – nhanh hơn, và JPA không theo dõi thay đổi.
    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream().map(CategoryResponse::from).toList();
    }

    /**
     * Thêm (id = null) hoặc sửa (id != null) nhóm hàng.
     *
     * Ví dụ: saveCategory(null, {"name":"Sơn"}) -> tạo nhóm mới "Sơn".
     *
     * @throws ApiException NOT_FOUND (sửa nhóm không tồn tại); DATA_CONFLICT (trùng tên – do CSDL báo)
     */
    @Transactional
    public CategoryResponse saveCategory(Long id, CategoryRequest req) {
        // Bước 1: Tạo mới hoặc lấy nhóm cũ.
        Category c = id == null ? new Category() : findCategory(id);
        // Bước 2: Gán dữ liệu.
        c.setName(req.name().trim());
        // Bước 3: Lưu. save() với đối tượng mới -> INSERT; đối tượng cũ -> UPDATE.
        return CategoryResponse.from(categoryRepository.save(c));
    }

    /**
     * "Xoá" nhóm hàng = ẩn đi (active = false). Không xoá thật vì sản phẩm cũ vẫn tham chiếu tới nhóm.
     */
    @Transactional
    public void deactivateCategory(Long id) {
        // Dirty checking: đổi trường trên entity đang được theo dõi -> commit thì JPA tự UPDATE, không cần save().
        findCategory(id).setActive(false);
    }

    // =====================================================================
    // 1b. NHÀ PHÂN PHỐI
    // =====================================================================

    /** Danh sách nhà phân phối đang hợp tác. */
    @Transactional(readOnly = true)
    public List<SupplierResponse> listSuppliers() {
        return supplierRepository.findByActiveTrueOrderByNameAsc().stream().map(SupplierResponse::from).toList();
    }

    /**
     * Thêm (id = null) hoặc sửa nhà phân phối.
     *
     * @throws ApiException NOT_FOUND
     */
    @Transactional
    public SupplierResponse saveSupplier(Long id, SupplierRequest req) {
        Supplier s = id == null ? new Supplier() : getSupplier(id);
        s.setName(req.name().trim());
        s.setPhone(req.phone());
        s.setAddress(req.address());
        s.setNote(req.note());
        return SupplierResponse.from(supplierRepository.save(s));
    }

    /** Ngừng hợp tác = ẩn nhà phân phối. */
    @Transactional
    public void deactivateSupplier(Long id) {
        getSupplier(id).setActive(false);
    }

    // =====================================================================
    // 1c. SẢN PHẨM
    // =====================================================================

    /**
     * Tìm sản phẩm theo tên / mã và nhóm hàng (giải thích chi tiết: ProductRepository.search).
     *
     * @param q          từ khoá, có thể rỗng
     * @param categoryId mã nhóm, có thể null
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String q, Long categoryId) {
        // Chuỗi rỗng / toàn khoảng trắng -> coi như không lọc (null).
        String keyword = StringUtils.hasText(q) ? q.trim() : null;
        return productRepository.search(keyword, categoryId).stream().map(ProductResponse::from).toList();
    }

    /** Chi tiết một sản phẩm. @throws ApiException NOT_FOUND */
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    /**
     * Thêm sản phẩm mới. Nếu có tồn đầu kỳ (initialStock > 0) thì ghi luôn một dòng sổ kho OPENING.
     *
     * Ví dụ: thêm "Vòi sen tắm", initialStock = 10 -> sản phẩm mới có tồn 10,
     *        sổ kho có dòng "OPENING +10, tồn sau 10".
     *
     * Tại sao không gán thẳng stockQty = 10? Vì mọi thay đổi tồn phải có dòng sổ kho (StockLedger).
     *
     * @throws ApiException NOT_FOUND (nhóm / nhà phân phối không tồn tại); DATA_CONFLICT (trùng mã)
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest req) {
        // Bước 1: Tạo đối tượng và chép dữ liệu từ request.
        Product p = new Product();
        apply(p, req);
        // Bước 2: Lưu để có id (cần id trước khi ghi sổ kho).
        productRepository.save(p);
        // Bước 3: Ghi tồn đầu kỳ nếu có.
        BigDecimal opening = Money.nz(req.initialStock());
        if (opening.signum() > 0) {
            stockLedger.record(p, MovementType.OPENING, opening, null, null, "Tồn đầu kỳ khi tạo sản phẩm");
        }
        return ProductResponse.from(p);
    }

    /**
     * Sửa thông tin sản phẩm (tên, giá, nhóm, ngưỡng…).
     * KHÔNG sửa tồn kho ở đây – muốn đổi tồn phải nhập hàng hoặc kiểm kê (để có sổ kho).
     */
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest req) {
        Product p = findProduct(id);
        apply(p, req);
        return ProductResponse.from(p);   // dirty checking tự UPDATE khi commit
    }

    /** Ngừng kinh doanh = ẩn (không xoá vì có thể nằm trong đơn cũ). */
    @Transactional
    public void deactivateProduct(Long id) {
        findProduct(id).setActive(false);
    }

    /**
     * Chép dữ liệu từ request vào entity (dùng chung cho thêm và sửa).
     * "private": chỉ dùng trong class này.
     */
    private void apply(Product p, ProductRequest req) {
        p.setCode(StringUtils.hasText(req.code()) ? req.code().trim() : null);   // mã rỗng -> null (tránh trùng "")
        p.setName(req.name().trim());
        p.setCategory(findCategory(req.categoryId()));
        p.setSupplier(req.supplierId() == null ? null : getSupplier(req.supplierId()));
        p.setUnit(req.unit().trim());
        p.setSalePrice(Money.round(req.salePrice()));
        p.setCostPrice(Money.round(req.costPrice()));
        p.setLowStockThreshold(Money.nz(req.lowStockThreshold()));
    }

    // =====================================================================
    // 2. API NỘI BỘ CHO MODULE KHÁC (D13) – bán hàng, kho gọi các hàm này
    // =====================================================================

    /**
     * Đọc và KHOÁ các sản phẩm (SELECT ... FOR UPDATE) để thay đổi tồn kho an toàn.
     * PHẢI gọi bên trong một transaction đang mở (của người gọi) – khoá giữ tới khi transaction đó kết thúc.
     *
     * Ví dụ: OrderService khi xác nhận đơn gọi lockProductsForUpdate([1, 41]) -> Map {1 -> Ống PPR, 41 -> Gạch 60x60}.
     * Tại sao cần khoá: xem ProductRepository.findAllByIdForUpdate.
     *
     * @param ids mã các sản phẩm (có thể trùng nhau, hàm tự lọc trùng)
     * @return Map "id -> sản phẩm" để tra nhanh theo id
     * @throws ApiException NOT_FOUND nếu có id không tồn tại
     */
    // Propagation mặc định REQUIRED: nếu người gọi đã có transaction thì dùng chung transaction đó.
    @Transactional
    public Map<Long, Product> lockProductsForUpdate(Collection<Long> ids) {
        // Bước 1: Bỏ id trùng. distinct(): lọc phần tử trùng trong stream.
        List<Long> distinct = ids.stream().distinct().toList();

        // Bước 2: Khoá và đọc, rồi đổi danh sách thành Map id -> sản phẩm.
        // Collectors.toMap(Product::getId, Function.identity()): khoá = getId(), giá trị = chính sản phẩm.
        Map<Long, Product> found = productRepository.findAllByIdForUpdate(distinct).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // Bước 3: Có id nào không tìm thấy -> báo lỗi.
        for (Long id : distinct) {          // vòng lặp "for-each": lần lượt từng id trong danh sách
            if (!found.containsKey(id)) {
                throw ApiException.notFound("Sản phẩm", id);
            }
        }
        return found;
    }

    /**
     * Danh sách sản phẩm sắp hết / hết hàng (cho module kho hiển thị cảnh báo).
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> lowStockProducts() {
        return productRepository.findLowStock().stream().map(ProductResponse::from).toList();
    }

    /**
     * Sản phẩm đang kinh doanh và còn tồn (cho module báo cáo tìm hàng bán chậm – F14).
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> activeProductsInStock() {
        return productRepository.findActiveInStock().stream().map(ProductResponse::from).toList();
    }

    /**
     * Lấy entity nhà phân phối theo id (cho module kho khi lập phiếu nhập).
     *
     * @throws ApiException NOT_FOUND
     */
    @Transactional(readOnly = true)
    public Supplier getSupplier(Long id) {
        return supplierRepository.findById(id).orElseThrow(() -> ApiException.notFound("Nhà phân phối", id));
    }

    // ----- Hàm tìm dùng riêng trong class -----

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> ApiException.notFound("Nhóm hàng", id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> ApiException.notFound("Sản phẩm", id));
    }
}
