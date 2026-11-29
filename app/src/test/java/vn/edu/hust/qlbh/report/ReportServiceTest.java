package vn.edu.hust.qlbh.report;

import org.junit.jupiter.api.Test;
import vn.edu.hust.qlbh.report.ReportDtos.GroupBy;
import vn.edu.hust.qlbh.report.ReportDtos.RevenueReport;
import vn.edu.hust.qlbh.sales.OrderDtos.DailyRevenue;
import vn.edu.hust.qlbh.sales.OrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST: gộp doanh thu theo ngày / tuần / tháng (ReportService.revenue).
 *
 * Unit test là gì? Đoạn code tự động kiểm tra một hàm cho ra đúng kết quả mong đợi.
 * Chạy: .\mvnw.cmd test   (không cần MySQL).
 *
 * Không cần CSDL vì dùng Mockito tạo "OrderService giả" (mock): ta tự quy định nó trả về dữ liệu gì.
 */
class ReportServiceTest {

    // mock(...): tạo đối tượng giả; mặc định mọi hàm của nó trả về rỗng / null.
    private final OrderService orderService = mock(OrderService.class);
    private final ReportService service = new ReportService(orderService);

    /** Tạo nhanh một dòng doanh thu ngày. */
    private static DailyRevenue day(String date, long orders, long revenue) {
        return new DailyRevenue(LocalDate.parse(date), orders, BigDecimal.valueOf(revenue));
    }

    /**
     * Dữ liệu giả dùng chung: 4 ngày có bán.
     * 17/11/2026 là thứ Ba, 18/11 thứ Tư (cùng tuần bắt đầu thứ Hai 16/11),
     * 23/11 là thứ Hai tuần sau, 01/12 sang tháng mới.
     */
    private void givenDailyRevenue() {
        // when(...).thenReturn(...): "khi gọi dailyRevenue với BẤT KỲ tham số nào (any()) thì trả về danh sách này".
        when(orderService.dailyRevenue(any(), any())).thenReturn(List.of(
                day("2026-11-17", 2, 1_000_000),     // 1_000_000: dấu _ chỉ để dễ đọc, = 1000000
                day("2026-11-18", 1, 500_000),
                day("2026-11-23", 3, 2_000_000),
                day("2026-12-01", 1, 300_000)));
    }

    // @Test: đánh dấu hàm kiểm thử – JUnit tự tìm và chạy.
    @Test
    void groupByDay() {
        givenDailyRevenue();
        RevenueReport r = service.revenue(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31), GroupBy.DAY);
        // assertThat(x).isEqualTo(y): kiểm tra x == y, sai thì test báo FAILED.
        assertThat(r.rows()).hasSize(4);
        assertThat(r.totalOrders()).isEqualTo(7);
        // isEqualByComparingTo: so sánh BigDecimal theo GIÁ TRỊ (3800000 = 3800000.00).
        assertThat(r.totalRevenue()).isEqualByComparingTo("3800000");
    }

    @Test
    void groupByWeekStartsOnMonday() {
        givenDailyRevenue();
        RevenueReport r = service.revenue(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31), GroupBy.WEEK);
        // 17/11 và 18/11 chung tuần 16/11 -> 3 tuần: 16/11, 23/11, 30/11
        assertThat(r.rows()).hasSize(3);
        assertThat(r.rows().get(0).periodStart()).isEqualTo(LocalDate.of(2026, 11, 16));
        assertThat(r.rows().get(0).revenue()).isEqualByComparingTo("1500000");
    }

    @Test
    void groupByMonth() {
        givenDailyRevenue();
        RevenueReport r = service.revenue(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31), GroupBy.MONTH);
        assertThat(r.rows()).hasSize(2);
        assertThat(r.rows().get(0).revenue()).isEqualByComparingTo("3500000");
        assertThat(r.rows().get(1).revenue()).isEqualByComparingTo("300000");
    }

    @Test
    void rejectsReversedRange() {
        // assertThatThrownBy: kiểm tra đoạn code (lambda) PHẢI ném lỗi.
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                        service.revenue(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1), GroupBy.DAY))
                .hasMessageContaining("Ngày kết thúc");
    }
}
