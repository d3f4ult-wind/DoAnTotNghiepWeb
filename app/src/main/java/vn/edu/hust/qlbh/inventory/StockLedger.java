package vn.edu.hust.qlbh.inventory;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import vn.edu.hust.qlbh.catalog.Product;
import vn.edu.hust.qlbh.common.Limits;
import vn.edu.hust.qlbh.common.ApiException;

import java.math.BigDecimal;

/**
 * SỔ KHO – NƠI DUY NHẤT ĐƯỢC PHÉP THAY ĐỔI TỒN KHO.
 *
 * Mỗi lần gọi record(...) làm đúng 2 việc, luôn đi cùng nhau:
 *   1. Cộng / trừ product.stockQty.
 *   2. Ghi một dòng stock_movement (loại, số thay đổi, tồn sau, chứng từ gốc).
 *
 * Ai gọi: OrderService (bán, huỷ đơn), InventoryService (nhập hàng, kiểm kê),
 *         CatalogService (tồn đầu kỳ khi tạo sản phẩm).
 *
 * Điều kiện khi gọi:
 *   - Phải đang ở trong một transaction (của người gọi).
 *   - Sản phẩm phải ĐÃ ĐƯỢC KHOÁ bằng CatalogService.lockProductsForUpdate
 *     (trừ trường hợp sản phẩm vừa tạo trong cùng transaction – chưa ai khác thấy nó).
 */
@Component
@RequiredArgsConstructor
public class StockLedger {

    private final StockMovementRepository movementRepository;

    /**
     * Thay đổi tồn kho và ghi sổ.
     *
     * Ví dụ: bán 5 cây ống PPR trong đơn id 15:
     *   record(ongPPR, SALE, -5, "SALES_ORDER", 15L, "HD261129-00015")
     *   -> tồn 120 thành 115, sổ kho thêm dòng "SALE -5, tồn sau 115".
     *
     * @param product sản phẩm (đã khoá)
     * @param type    loại biến động
     * @param change  số thay đổi: dương = tăng, âm = giảm
     * @param refType loại chứng từ gốc, có thể null
     * @param refId   id chứng từ gốc, có thể null
     * @param note    ghi chú, có thể null
     * @return dòng sổ kho vừa ghi
     */
    public StockMovement record(Product product, MovementType type, BigDecimal change,
                                String refType, Long refId, String note) {
        // Bước 1: Cập nhật tồn. BigDecimal không dùng dấu +, phải gọi add(); số âm thì add() thành trừ.
        // Không cần save(product): sản phẩm đang được JPA theo dõi -> commit thì tự UPDATE.
        BigDecimal after = product.getStockQty().add(change);
        // Chặn tồn vượt giới hạn cột CSDL (DECIMAL(12,2)) – chỉ xảy ra khi nhập nhầm số cực lớn.
        // abs(): giá trị tuyệt đối (bỏ dấu âm) – tồn âm quá sâu cũng chặn.
        if (after.abs().compareTo(Limits.MAX_STOCK) > 0) {
            throw ApiException.badRequest("STOCK_OUT_OF_RANGE",
                    "Tồn kho của \"" + product.getName() + "\" sẽ vượt giới hạn cho phép. Kiểm tra lại số lượng.");
        }
        product.setStockQty(after);

        // Bước 2: Tạo dòng sổ kho.
        StockMovement m = new StockMovement();
        m.setProduct(product);
        m.setMovementType(type);
        m.setQuantityChange(change);
        m.setStockAfter(product.getStockQty());
        m.setRefType(refType);
        m.setRefId(refId);
        m.setNote(note);

        // Bước 3: Lưu dòng sổ kho (INSERT).
        return movementRepository.save(m);
    }
}
