package vn.edu.hust.qlbh.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hust.qlbh.catalog.CatalogDtos.ProductResponse;
import vn.edu.hust.qlbh.catalog.CatalogService;
import vn.edu.hust.qlbh.catalog.Product;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.common.Limits;
import vn.edu.hust.qlbh.common.Money;
import vn.edu.hust.qlbh.inventory.InventoryDtos.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * NGHIỆP VỤ KHO: nhập hàng, kiểm kê, hàng sắp hết, xem sổ kho (quyết định D17).
 *
 * Theo D13: dữ liệu sản phẩm / nhà phân phối thuộc module catalog -> đọc qua CatalogService,
 * không gọi thẳng ProductRepository / SupplierRepository.
 * Mọi thay đổi tồn đi qua StockLedger.
 */
@Service
@RequiredArgsConstructor
public class InventoryService {

    /** Định dạng ngày trong mã phiếu: 30/11/2026 -> "261130". */
    private static final DateTimeFormatter CODE_DATE = DateTimeFormatter.ofPattern("yyMMdd");

    private final CatalogService catalogService;
    private final StockReceiptRepository receiptRepository;
    private final StockMovementRepository movementRepository;
    private final StockLedger stockLedger;

    /**
     * NHẬP HÀNG: tạo phiếu nhập -> cộng tồn kho -> (tuỳ chọn) cập nhật giá nhập. Tất cả trong 1 transaction.
     *
     * Ví dụ: nhập 50 cây ống PPR giá 32.000đ từ NPP A
     *   -> phiếu PN261130-00003, tổng 1.600.000đ; tồn ống PPR +50; giá nhập ống PPR = 32.000đ;
     *      sổ kho thêm dòng "RECEIPT +50".
     *
     * @param req dữ liệu phiếu nhập
     * @return phiếu nhập vừa tạo (tóm tắt)
     * @throws ApiException NOT_FOUND (sản phẩm / nhà phân phối không tồn tại)
     */
    @Transactional
    public ReceiptResponse createReceipt(CreateReceiptRequest req) {
        // Bước 1: Khoá các sản phẩm sẽ được cộng tồn (tránh người khác bán / nhập cùng lúc làm sai số).
        // .map(CreateReceiptRequest.Item::productId): lấy ra productId của từng dòng.
        Map<Long, Product> products = catalogService.lockProductsForUpdate(
                req.items().stream().map(CreateReceiptRequest.Item::productId).toList());

        // Mặc định (null) là có cập nhật giá nhập.
        boolean updateCost = req.updateCostPrice() == null || req.updateCostPrice();

        // Bước 2: Tạo phần đầu phiếu.
        StockReceipt receipt = new StockReceipt();
        receipt.setReceiptDate(LocalDateTime.now());
        receipt.setNote(req.note());
        if (req.supplierId() != null) {
            // Chỉ nhận NPP đang hợp tác (NPP đã ẩn -> lỗi SUPPLIER_INACTIVE).
            receipt.setSupplier(catalogService.getActiveSupplier(req.supplierId()));
        }

        // Bước 3: Tạo từng dòng và cộng dồn tổng tiền.
        BigDecimal total = BigDecimal.ZERO;
        for (CreateReceiptRequest.Item i : req.items()) {
            Product p = products.get(i.productId());
            // Sản phẩm đã ngừng kinh doanh thì không nhập thêm (muốn nhập: "Kinh doanh lại" trước).
            if (!p.isActive()) {
                throw ApiException.badRequest("PRODUCT_INACTIVE",
                        "Sản phẩm \"" + p.getName() + "\" đã ngừng kinh doanh, không nhập hàng được. "
                                + "Kinh doanh lại sản phẩm trước nếu cần.");
            }
            StockReceiptItem item = new StockReceiptItem();
            item.setProduct(p);
            item.setQuantity(i.quantity());
            item.setCostPrice(Money.round(i.costPrice()));
            // multiply = nhân (BigDecimal không dùng dấu *)
            item.setLineTotal(Money.round(i.costPrice().multiply(i.quantity())));
            receipt.addItem(item);
            total = total.add(item.getLineTotal());
        }
        // Chặn phiếu quá lớn (gõ nhầm thêm vài số 0) – tránh tràn cột tiền trong CSDL.
        if (total.compareTo(Limits.MAX_DOCUMENT_TOTAL) > 0) {
            throw ApiException.badRequest("RECEIPT_TOO_LARGE",
                    "Tổng tiền phiếu nhập quá lớn (" + total.toPlainString() + " đ). Kiểm tra lại số lượng / giá nhập.");
        }
        receipt.setTotalAmount(total);

        // Bước 4: Lưu phiếu (cascade lưu luôn các dòng). Sau save, receipt đã có id do MySQL tự tăng.
        receiptRepository.save(receipt);
        // Sinh mã phiếu từ ngày + id, ví dụ "PN261130-00003". %05d = số nguyên, đủ 5 chữ số, thêm 0 phía trước.
        receipt.setCode(String.format("PN%s-%05d", receipt.getReceiptDate().format(CODE_DATE), receipt.getId()));

        // Bước 5: Cộng tồn kho (qua sổ kho) và cập nhật giá nhập.
        for (StockReceiptItem item : receipt.getItems()) {
            Product p = item.getProduct();
            stockLedger.record(p, MovementType.RECEIPT, item.getQuantity(), "STOCK_RECEIPT", receipt.getId(), null);
            if (updateCost) {
                p.setCostPrice(item.getCostPrice());
            }
        }
        return ReceiptResponse.from(receipt);
    }

    /** 50 phiếu nhập gần nhất. */
    @Transactional(readOnly = true)
    public List<ReceiptResponse> recentReceipts() {
        return receiptRepository.findTop50ByOrderByReceiptDateDesc().stream().map(ReceiptResponse::from).toList();
    }

    /**
     * KIỂM KÊ: đặt tồn = số đếm thực tế; chênh lệch được ghi vào sổ kho (ADJUSTMENT).
     *
     * Ví dụ: hệ thống 120, thực tế 118 -> chênh lệch -2 -> tồn thành 118.
     *
     * @throws ApiException NOT_FOUND; NO_CHANGE (thực tế bằng hệ thống, không cần điều chỉnh)
     */
    @Transactional
    public MovementResponse adjust(AdjustStockRequest req) {
        // Bước 1: Khoá sản phẩm. List.of(x): tạo nhanh danh sách một phần tử.
        Product p = catalogService.lockProductsForUpdate(List.of(req.productId())).get(req.productId());

        // Bước 2: Tính chênh lệch = thực tế - hệ thống. subtract = trừ.
        BigDecimal diff = req.actualQty().subtract(p.getStockQty());
        if (diff.signum() == 0) {
            throw ApiException.badRequest("NO_CHANGE", "Số lượng thực tế bằng tồn trên hệ thống, không cần điều chỉnh");
        }

        // Bước 3: Ghi sổ kho (StockLedger tự cộng chênh lệch vào tồn).
        String note = req.note() == null ? "Kiểm kê" : req.note();
        return MovementResponse.from(stockLedger.record(p, MovementType.ADJUSTMENT, diff, null, null, note));
    }

    /** Hàng sắp hết / hết hàng (dữ liệu lấy qua module catalog). */
    public List<ProductResponse> lowStock() {
        return catalogService.lowStockProducts();
    }

    /** Sổ kho của một sản phẩm (100 dòng gần nhất). */
    @Transactional(readOnly = true)
    public List<MovementResponse> movements(Long productId) {
        return movementRepository.findTop100ByProductIdOrderByIdDesc(productId).stream()
                .map(MovementResponse::from).toList();
    }
}
