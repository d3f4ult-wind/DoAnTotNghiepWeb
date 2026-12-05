package vn.edu.hust.qlbh.sales;

import org.junit.jupiter.api.Test;
import vn.edu.hust.qlbh.catalog.CatalogService;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.inventory.StockLedger;
import vn.edu.hust.qlbh.sales.OrderDtos.UpdatePaymentRequest;
import vn.edu.hust.qlbh.seller.Seller;
import vn.edu.hust.qlbh.seller.SellerRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST: quy tắc thu nợ & tra đơn sau rà soát kịch bản xấu (D22, 05/12/2026).
 */
class PaymentRulesTest {

    private final SalesOrderRepository orderRepo = mock(SalesOrderRepository.class);
    private final OrderService service = new OrderService(orderRepo, mock(CatalogService.class),
            mock(SellerRepository.class), mock(StockLedger.class));

    /** Đơn 1.000.000 đ, khách đã trả 600.000 đ. */
    private SalesOrder order() {
        Seller seller = new Seller();
        seller.setId(1L);
        seller.setName("Mẹ");
        SalesOrder o = new SalesOrder();
        o.setId(7L);
        o.setCode("HD261205-00007");
        o.setSeller(seller);
        o.setTotalAmount(new BigDecimal("1000000"));
        o.applyPayment(new BigDecimal("600000"));
        return o;
    }

    @Test
    void staffCannotDecreasePaidAmount() {
        when(orderRepo.findByIdForUpdate(7L)).thenReturn(Optional.of(order()));
        assertThatThrownBy(() -> service.updatePayment(7L,
                new UpdatePaymentRequest(new BigDecimal("100000"), null), false))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Không được giảm");
    }

    @Test
    void ownerCanCorrectPaidAmountDownward() {
        when(orderRepo.findByIdForUpdate(7L)).thenReturn(Optional.of(order()));
        var res = service.updatePayment(7L, new UpdatePaymentRequest(new BigDecimal("100000"), null), true);
        assertThat(res.paidAmount()).isEqualByComparingTo("100000");
        assertThat(res.paymentStatus()).isEqualTo(PaymentStatus.PARTIAL);
    }

    @Test
    void staffCanCollectMore() {
        when(orderRepo.findByIdForUpdate(7L)).thenReturn(Optional.of(order()));
        var res = service.updatePayment(7L, new UpdatePaymentRequest(new BigDecimal("1000000"), null), false);
        assertThat(res.paymentStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @Test
    void searchRejectsReversedOrHugeRange() {
        assertThatThrownBy(() -> service.search(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 1),
                null, null, false, null)).hasMessageContaining("không được trước");
        assertThatThrownBy(() -> service.search(LocalDate.of(2020, 1, 1), LocalDate.of(2026, 12, 1),
                null, null, false, null)).hasMessageContaining("tối đa");
    }
}
