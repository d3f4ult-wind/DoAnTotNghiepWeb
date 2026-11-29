package vn.edu.hust.qlbh.sales;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UNIT TEST: trạng thái thanh toán tự xác định từ số tiền khách trả (SalesOrder.applyPayment).
 * Ứng với tình huống của quán: trả đủ / đặt cọc / mua chịu (phỏng vấn câu 11).
 * Không cần CSDL. Chạy: .\mvnw.cmd test
 */
class SalesOrderPaymentTest {

    /** Tạo đơn giả có tổng tiền cho trước. */
    private SalesOrder orderWithTotal(long total) {
        SalesOrder o = new SalesOrder();
        o.setTotalAmount(BigDecimal.valueOf(total));
        return o;
    }

    @Test
    void paidInFull() {
        SalesOrder o = orderWithTotal(500_000);
        o.applyPayment(BigDecimal.valueOf(500_000));
        assertThat(o.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @Test
    void depositIsPartial() {
        SalesOrder o = orderWithTotal(500_000);
        o.applyPayment(BigDecimal.valueOf(200_000));   // cọc 200.000
        assertThat(o.getPaymentStatus()).isEqualTo(PaymentStatus.PARTIAL);
    }

    @Test
    void nothingPaidIsUnpaid() {
        SalesOrder o = orderWithTotal(500_000);
        o.applyPayment(BigDecimal.ZERO);               // mua chịu
        assertThat(o.getPaymentStatus()).isEqualTo(PaymentStatus.UNPAID);
    }
}
