package vn.edu.hust.qlbh.sales;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.auth.AppUserPrincipal;
import vn.edu.hust.qlbh.auth.Role;
import vn.edu.hust.qlbh.sales.OrderDtos.*;

import java.time.LocalDate;
import java.util.List;

/**
 * CONTROLLER ĐƠN HÀNG – /api/orders. Chỉ nhận yêu cầu và gọi OrderService.
 * Mô tả API cho frontend: docs/frontendInstruction.md mục 4.7.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * POST /api/orders – XÁC NHẬN ĐƠN (lưu đơn + trừ kho). Trả 201.
     * Thiếu hàng -> 409 INSUFFICIENT_STOCK (frontend hỏi "vẫn bán?").
     *
     * Người bán = người đang đăng nhập (D15) – lấy từ phiên, không tin giá trị frontend gửi lên.
     *
     * @param me người đang đăng nhập (@AuthenticationPrincipal: Spring Security tự truyền vào)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest req,
                                @AuthenticationPrincipal AppUserPrincipal me) {
        return orderService.create(req, me.sellerId());
    }

    /**
     * GET /api/orders?from=2026-11-01&to=2026-11-30&sellerId=1&paymentStatus=PARTIAL&unpaidOnly=true&productId=4
     * – lịch sử đơn. Mọi tham số đều không bắt buộc; mặc định là các đơn hôm nay.
     *
     * @param from @DateTimeFormat(iso = DATE): đọc ngày dạng "YYYY-MM-DD" từ URL
     * @param unpaidOnly defaultValue = "false": không gửi thì = false
     * @param productId  chỉ lấy đơn có bán sản phẩm này (F18 – tra đơn theo sản phẩm)
     */
    @GetMapping
    public List<OrderSummary> search(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(defaultValue = "false") boolean unpaidOnly,
            @RequestParam(required = false) Long productId) {
        return orderService.search(from, to, sellerId, paymentStatus, unpaidOnly, productId);
    }

    /** GET /api/orders/{id} – chi tiết đơn. */
    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.get(id);
    }

    /**
     * PATCH /api/orders/{id}/payment – thu nợ. PATCH = sửa MỘT PHẦN (chỉ phần thanh toán).
     * Lưu ý: paidAmount là TỔNG đã trả. Chỉ CHỦ cửa hàng được GIẢM số đã trả (sửa khi ghi nhầm).
     */
    @PatchMapping("/{id}/payment")
    public OrderResponse updatePayment(@PathVariable Long id, @Valid @RequestBody UpdatePaymentRequest req,
                                       @AuthenticationPrincipal AppUserPrincipal me) {
        return orderService.updatePayment(id, req, me != null && me.role() == Role.OWNER);
    }

    /** POST /api/orders/{id}/cancel – huỷ đơn đã hoàn thành, hoàn kho. Chỉ CHỦ (SecurityConfig – D15). */
    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    // TODO (giai đoạn 2 – F18): tra đơn theo sản phẩm, ví dụ GET /api/orders?productId=...
}
