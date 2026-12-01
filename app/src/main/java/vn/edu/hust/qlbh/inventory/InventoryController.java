package vn.edu.hust.qlbh.inventory;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.catalog.CatalogDtos.ProductResponse;
import vn.edu.hust.qlbh.inventory.InventoryDtos.*;

import java.util.List;

/**
 * CONTROLLER KHO – /api/inventory/...
 * Mô tả API cho frontend: docs/frontendInstruction.md mục 4.8.
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    /** POST /api/inventory/receipts – nhập hàng (tạo phiếu nhập). Trả 201. */
    @PostMapping("/receipts")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceiptResponse createReceipt(@Valid @RequestBody CreateReceiptRequest req) {
        return inventoryService.createReceipt(req);
    }

    /** GET /api/inventory/receipts – 50 phiếu nhập gần nhất. */
    @GetMapping("/receipts")
    public List<ReceiptResponse> receipts() {
        return inventoryService.recentReceipts();
    }

    /** POST /api/inventory/adjustments – kiểm kê. Chỉ CHỦ (SecurityConfig – D15). */
    @PostMapping("/adjustments")
    public MovementResponse adjust(@Valid @RequestBody AdjustStockRequest req) {
        return inventoryService.adjust(req);
    }

    /** GET /api/inventory/low-stock – hàng sắp hết / hết. Chủ và nhân viên đều xem được. */
    @GetMapping("/low-stock")
    public List<ProductResponse> lowStock() {
        return inventoryService.lowStock();
    }

    /** GET /api/inventory/movements?productId=1 – sổ kho của một sản phẩm. productId bắt buộc. */
    @GetMapping("/movements")
    public List<MovementResponse> movements(@RequestParam Long productId) {
        return inventoryService.movements(productId);
    }
}
