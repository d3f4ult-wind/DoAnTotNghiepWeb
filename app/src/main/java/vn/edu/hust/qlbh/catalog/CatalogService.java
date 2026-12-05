package vn.edu.hust.qlbh.catalog;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    // QUY TẮC "XOÁ" DANH MỤC (D23) – không xoá thật, chỉ ẨN (active = false), vì dữ liệu cũ còn tham chiếu:
    //   - Nhóm hàng : KHÔNG cho ẩn khi còn sản phẩm đang kinh doanh (phải chuyển nhóm / ngừng các SP đó trước).
    //   - Nhà phân phối: CHO ẩn ("ngừng hợp tác"); sản phẩm cũ VẪN GIỮ tên NPP (để biết trước đây lấy hàng ở đâu)
    //                  và vẫn bán bình thường; chỉ là không chọn được NPP đó cho sản phẩm mới / phiếu nhập mới.
    //   - Sản phẩm   : cho ngừng kinh doanh; đơn cũ, sổ kho cũ vẫn giữ nguyên; không bán / nhập được nữa.
    //   - Cả 3 đều KHÔI PHỤC được (POST .../{id}/restore) khi lỡ ẩn nhầm.
    // =====================================================================

    // =====================================================================
    // 1a. NHÓM HÀNG
    // =====================================================================

    /**
     * Danh sách nhóm hàng, sắp theo tên.
     *
     * @param includeInactive true = lấy cả nhóm đã ẩn (để hiện nút "Khôi phục"); false = chỉ nhóm đang dùng
     */
    // @Transactional(readOnly = true): giao dịch CHỈ ĐỌC – nhanh hơn, và JPA không theo dõi thay đổi.
    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories(boolean includeInactive) {
        List<Category> rows = includeInactive
                ? categoryRepository.findAllByOrderByActiveDescNameAsc()
                : categoryRepository.findByActiveTrueOrderByNameAsc();
        return rows.stream().map(CategoryResponse::from).toList();
    }

    /**
     * Thêm (id = null) hoặc sửa (id != null) nhóm hàng.
     *
     * Ví dụ: saveCategory(null, {"name":"Sơn"}) -> tạo nhóm mới "Sơn".
     *        saveCategory(null, {"name":"sơn "}) khi đã có "Sơn" -> lỗi CATEGORY_NAME_TAKEN
     *        (so sánh không phân biệt hoa thường – theo cách CSDL so sánh).
     *
     * @throws ApiException NOT_FOUND (sửa nhóm không tồn tại);
     *                      CATEGORY_NAME_TAKEN (409) – trùng tên một nhóm khác (kể cả nhóm đang ẩn)
     */
    @Transactional
    public CategoryResponse saveCategory(Long id, CategoryRequest req) {
        // Bước 1: Tạo mới hoặc lấy nhóm cũ.
        Category c = id == null ? new Category() : findCategory(id);
        String name = req.name().trim();
        // Bước 2: Kiểm tra trùng tên TRƯỚC khi lưu để báo lỗi dễ hiểu (CSDL cũng chặn nhưng báo khó đọc).
        // Optional.filter(...).ifPresent(...): nếu tìm thấy nhóm cùng tên mà KHÁC nhóm đang sửa -> báo lỗi.
        categoryRepository.findFirstByName(name)
                .filter(other -> !other.getId().equals(c.getId()))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_NAME_TAKEN",
                            "Đã có nhóm hàng tên \"" + other.getName() + "\""
                                    + (other.isActive() ? "" : " (đang bị ẩn – có thể khôi phục)"));
                });
        // Bước 3: Gán dữ liệu và lưu. save() với đối tượng mới -> INSERT; đối tượng cũ -> UPDATE.
        c.setName(name);
        return CategoryResponse.from(categoryRepository.save(c));
    }

    /**
     * "Xoá" nhóm hàng = ẩn đi (active = false). Không xoá thật vì sản phẩm cũ vẫn tham chiếu tới nhóm.
     *
     * Ví dụ: nhóm "Gạch" còn 6 sản phẩm đang kinh doanh -> lỗi CATEGORY_IN_USE, báo rõ số sản phẩm.
     * Lý do chặn: nếu cho ẩn, các sản phẩm đó nằm trong một nhóm "vô hình" – không lọc được, sửa sản phẩm
     * thì ô chọn nhóm bị trống.
     *
     * @throws ApiException NOT_FOUND; CATEGORY_IN_USE (409) – còn sản phẩm đang kinh doanh trong nhóm
     */
    @Transactional
    public void deactivateCategory(Long id) {
        Category c = findCategory(id);
        long inUse = productRepository.countByCategoryIdAndActiveTrue(id);
        if (inUse > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_IN_USE",
                    "Nhóm \"" + c.getName() + "\" còn " + inUse + " sản phẩm đang kinh doanh. "
                            + "Hãy chuyển các sản phẩm đó sang nhóm khác hoặc ngừng kinh doanh chúng trước.",
                    Map.of("productCount", inUse));
        }
        // Dirty checking: đổi trường trên entity đang được theo dõi -> commit thì JPA tự UPDATE, không cần save().
        c.setActive(false);
    }

    /** Khôi phục nhóm hàng đã ẩn. @throws ApiException NOT_FOUND */
    @Transactional
    public CategoryResponse restoreCategory(Long id) {
        Category c = findCategory(id);
        c.setActive(true);
        return CategoryResponse.from(c);
    }

    // =====================================================================
    // 1b. NHÀ PHÂN PHỐI
    // =====================================================================

    /**
     * Danh sách nhà phân phối.
     *
     * @param includeInactive true = lấy cả NPP đã ngừng hợp tác
     */
    @Transactional(readOnly = true)
    public List<SupplierResponse> listSuppliers(boolean includeInactive) {
        List<Supplier> rows = includeInactive
                ? supplierRepository.findAllByOrderByActiveDescNameAsc()
                : supplierRepository.findByActiveTrueOrderByNameAsc();
        return rows.stream().map(SupplierResponse::from).toList();
    }

    /**
     * Thêm (id = null) hoặc sửa nhà phân phối.
     *
     * @throws ApiException NOT_FOUND; SUPPLIER_NAME_TAKEN (409) – trùng tên một NPP đang hợp tác khác
     */
    @Transactional
    public SupplierResponse saveSupplier(Long id, SupplierRequest req) {
        Supplier s = id == null ? new Supplier() : getSupplier(id);
        String name = req.name().trim();
        // Tên NPP không bắt buộc duy nhất trong CSDL (có thể trùng tên NPP cũ đã ngừng),
        // nhưng hai NPP ĐANG hợp tác trùng tên sẽ gây chọn nhầm -> chặn.
        supplierRepository.findFirstByNameAndActiveTrue(name)
                .filter(other -> !other.getId().equals(s.getId()))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "SUPPLIER_NAME_TAKEN",
                            "Đã có nhà phân phối đang hợp tác tên \"" + other.getName() + "\"");
                });
        s.setName(name);
        s.setPhone(trimToNull(req.phone()));
        s.setAddress(trimToNull(req.address()));
        s.setNote(trimToNull(req.note()));
        return SupplierResponse.from(supplierRepository.save(s));
    }

    /**
     * Ngừng hợp tác = ẩn nhà phân phối (xem QUY TẮC ở đầu phần 1).
     * Sản phẩm đang gắn NPP này KHÔNG bị đổi gì; trả về số sản phẩm đó để giao diện báo cho người dùng.
     *
     * @return số sản phẩm đang kinh doanh vẫn ghi NPP này
     * @throws ApiException NOT_FOUND
     */
    @Transactional
    public long deactivateSupplier(Long id) {
        getSupplier(id).setActive(false);
        return productRepository.countBySupplierIdAndActiveTrue(id);
    }

    /** Hợp tác lại với NPP đã ngừng. @throws ApiException NOT_FOUND; SUPPLIER_NAME_TAKEN */
    @Transactional
    public SupplierResponse restoreSupplier(Long id) {
        Supplier s = getSupplier(id);
        supplierRepository.findFirstByNameAndActiveTrue(s.getName())
                .filter(other -> !other.getId().equals(s.getId()))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "SUPPLIER_NAME_TAKEN",
                            "Đang có nhà phân phối khác cùng tên \"" + s.getName() + "\"; đổi tên một trong hai trước");
                });
        s.setActive(true);
        return SupplierResponse.from(s);
    }

    // =====================================================================
    // 1c. SẢN PHẨM
    // =====================================================================

    /**
     * Tìm sản phẩm theo tên / mã và nhóm hàng (giải thích chi tiết: ProductRepository.search).
     *
     * @param q               từ khoá, có thể rỗng
     * @param categoryId      mã nhóm, có thể null
     * @param includeInactive true = lấy cả sản phẩm đã ngừng kinh doanh (để khôi phục)
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String q, Long categoryId, boolean includeInactive) {
        // Chuỗi rỗng / toàn khoảng trắng -> coi như không lọc (null).
        String keyword = StringUtils.hasText(q) ? q.trim() : null;
        return productRepository.search(keyword, categoryId, includeInactive).stream()
                .map(ProductResponse::from).toList();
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
     * @throws ApiException NOT_FOUND (nhóm / NPP không tồn tại); CATEGORY_INACTIVE / SUPPLIER_INACTIVE (400);
     *                      PRODUCT_CODE_TAKEN (409)
     */
    @Transactional
    public ProductResponse createProduct(ProductRequest req) {
        // Bước 1: Tạo đối tượng và chép dữ liệu từ request (có kiểm tra).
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
     * Giữ nguyên nhóm / NPP cũ dù chúng đã bị ẩn thì vẫn được (xem apply).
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
     * Kinh doanh lại sản phẩm đã ngừng.
     *
     * @throws ApiException NOT_FOUND; CATEGORY_INACTIVE (400) – nhóm của sản phẩm đang bị ẩn, khôi phục nhóm trước
     */
    @Transactional
    public ProductResponse restoreProduct(Long id) {
        Product p = findProduct(id);
        if (!p.getCategory().isActive()) {
            throw ApiException.badRequest("CATEGORY_INACTIVE",
                    "Nhóm \"" + p.getCategory().getName() + "\" của sản phẩm đang bị ẩn. Khôi phục nhóm hàng trước.");
        }
        p.setActive(true);
        return ProductResponse.from(p);
    }

    /**
     * Chép dữ liệu từ request vào entity (dùng chung cho thêm và sửa) – có kiểm tra nghiệp vụ:
     *   - Mã sản phẩm không trùng sản phẩm khác (kể cả sản phẩm đã ngừng kinh doanh).
     *   - Nhóm hàng / NPP đã ẩn: KHÔNG được chọn mới; nhưng nếu sản phẩm ĐANG gắn sẵn nhóm / NPP đó
     *     (sửa giá, giữ nguyên NPP cũ) thì vẫn cho lưu – để sửa sản phẩm không bị bắt đổi NPP.
     * "private": chỉ dùng trong class này.
     */
    private void apply(Product p, ProductRequest req) {
        // Bước 1: Mã sản phẩm – rỗng -> null (tránh trùng chuỗi ""), kiểm tra trùng.
        String code = StringUtils.hasText(req.code()) ? req.code().trim() : null;
        if (code != null) {
            productRepository.findFirstByCode(code)
                    .filter(other -> !other.getId().equals(p.getId()))
                    .ifPresent(other -> {
                        throw new ApiException(HttpStatus.CONFLICT, "PRODUCT_CODE_TAKEN",
                                "Mã \"" + code + "\" đã dùng cho sản phẩm \"" + other.getName() + "\""
                                        + (other.isActive() ? "" : " (đã ngừng kinh doanh)"));
                    });
        }
        // Bước 2: Nhóm hàng.
        Category category = findCategory(req.categoryId());
        boolean sameCategory = p.getCategory() != null && p.getCategory().getId().equals(category.getId());
        if (!category.isActive() && !sameCategory) {
            throw ApiException.badRequest("CATEGORY_INACTIVE",
                    "Nhóm hàng \"" + category.getName() + "\" đang bị ẩn, không chọn được");
        }
        // Bước 3: Nhà phân phối (không bắt buộc).
        Supplier supplier = req.supplierId() == null ? null : getSupplier(req.supplierId());
        boolean sameSupplier = supplier != null && p.getSupplier() != null
                && p.getSupplier().getId().equals(supplier.getId());
        if (supplier != null && !supplier.isActive() && !sameSupplier) {
            throw ApiException.badRequest("SUPPLIER_INACTIVE",
                    "Nhà phân phối \"" + supplier.getName() + "\" đã ngừng hợp tác, không chọn được");
        }
        // Bước 4: Gán dữ liệu.
        p.setCode(code);
        p.setName(req.name().trim());
        p.setCategory(category);
        p.setSupplier(supplier);
        p.setUnit(req.unit().trim());
        p.setSalePrice(Money.round(req.salePrice()));
        p.setCostPrice(Money.round(req.costPrice()));
        p.setLowStockThreshold(Money.nz(req.lowStockThreshold()));
    }

    /** "  abc " -> "abc"; "   " hoặc null -> null. */
    private static String trimToNull(String s) {
        return StringUtils.hasText(s) ? s.trim() : null;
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
    /**
     * Lấy nhà phân phối ĐANG HỢP TÁC – dùng khi tạo phiếu nhập mới (module kho).
     *
     * @throws ApiException NOT_FOUND; SUPPLIER_INACTIVE (400) – NPP đã ngừng hợp tác
     */
    @Transactional(readOnly = true)
    public Supplier getActiveSupplier(Long id) {
        Supplier s = getSupplier(id);
        if (!s.isActive()) {
            throw ApiException.badRequest("SUPPLIER_INACTIVE",
                    "Nhà phân phối \"" + s.getName() + "\" đã ngừng hợp tác. Khôi phục NPP hoặc chọn NPP khác.");
        }
        return s;
    }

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
