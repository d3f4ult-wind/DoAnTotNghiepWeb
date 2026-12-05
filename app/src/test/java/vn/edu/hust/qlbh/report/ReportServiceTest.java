package vn.edu.hust.qlbh.report;

import org.junit.jupiter.api.Test;
import vn.edu.hust.qlbh.catalog.CatalogDtos.ProductResponse;
import vn.edu.hust.qlbh.catalog.CatalogDtos.StockStatus;
import vn.edu.hust.qlbh.catalog.CatalogService;
import vn.edu.hust.qlbh.config.AppProperties;
import vn.edu.hust.qlbh.report.ReportDtos.*;
import vn.edu.hust.qlbh.sales.OrderDtos.DailyCost;
import vn.edu.hust.qlbh.sales.OrderDtos.DailyRevenue;
import vn.edu.hust.qlbh.sales.OrderDtos.ProductSales;
import vn.edu.hust.qlbh.sales.OrderDtos.SalesRankBy;
import vn.edu.hust.qlbh.sales.OrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST cho ReportService: doanh thu, hàng bán chạy, hàng bán chậm, lợi nhuận gộp.
 *
 * Unit test là gì? Đoạn code tự động kiểm tra một hàm cho ra đúng kết quả mong đợi.
 * Chạy: .\mvnw.cmd test   (không cần MySQL).
 *
 * Không cần CSDL vì dùng Mockito tạo OrderService / CatalogService "giả" (mock):
 * ta tự quy định chúng trả về dữ liệu gì.
 */
class ReportServiceTest {

    // mock(...): tạo đối tượng giả; mặc định mọi hàm của nó trả về rỗng / null.
    private final OrderService orderService = mock(OrderService.class);
    private final CatalogService catalogService = mock(CatalogService.class);
    // Cấu hình giả: chỉ cần app.report.slow-moving-days = 30.
    private final AppProperties props = new AppProperties(null, null, new AppProperties.Report(30), null, null);
    private final ReportService service = new ReportService(orderService, catalogService, props);

    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);
    private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);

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

    // ===================== Doanh thu =====================

    // @Test: đánh dấu hàm kiểm thử – JUnit tự tìm và chạy.
    @Test
    void revenueGroupByDay() {
        givenDailyRevenue();
        RevenueReport r = service.revenue(NOV_1, DEC_31, GroupBy.DAY);
        // assertThat(x).isEqualTo(y): kiểm tra x == y, sai thì test báo FAILED.
        assertThat(r.rows()).hasSize(4);
        assertThat(r.totalOrders()).isEqualTo(7);
        // isEqualByComparingTo: so sánh BigDecimal theo GIÁ TRỊ (3800000 = 3800000.00).
        assertThat(r.totalRevenue()).isEqualByComparingTo("3800000");
    }

    @Test
    void revenueGroupByWeekStartsOnMonday() {
        givenDailyRevenue();
        RevenueReport r = service.revenue(NOV_1, DEC_31, GroupBy.WEEK);
        // 17/11 và 18/11 chung tuần 16/11 -> 3 tuần: 16/11, 23/11, 30/11
        assertThat(r.rows()).hasSize(3);
        assertThat(r.rows().get(0).periodStart()).isEqualTo(LocalDate.of(2026, 11, 16));
        assertThat(r.rows().get(0).revenue()).isEqualByComparingTo("1500000");
    }

    @Test
    void revenueGroupByMonth() {
        givenDailyRevenue();
        RevenueReport r = service.revenue(NOV_1, DEC_31, GroupBy.MONTH);
        assertThat(r.rows()).hasSize(2);
        assertThat(r.rows().get(0).revenue()).isEqualByComparingTo("3500000");
        assertThat(r.rows().get(1).revenue()).isEqualByComparingTo("300000");
    }

    @Test
    void rejectsReversedRange() {
        // assertThatThrownBy: kiểm tra đoạn code (lambda) PHẢI ném lỗi.
        assertThatThrownBy(() -> service.revenue(LocalDate.of(2026, 12, 1), NOV_1, GroupBy.DAY))
                .hasMessageContaining("Ngày kết thúc");
    }

    // ===================== Hàng bán chạy =====================

    @Test
    void bestSellersAreNumberedFromOne() {
        when(orderService.bestSellers(any(), any(), anyInt(), any())).thenReturn(List.of(
                new ProductSales(1L, "Ống PPR D20", "cây", BigDecimal.valueOf(85), BigDecimal.valueOf(3_825_000), 31),
                new ProductSales(4L, "Co PPR D20", "cái", BigDecimal.valueOf(60), BigDecimal.valueOf(180_000), 12)));
        BestSellersReport r = service.bestSellers(NOV_1, DEC_31, 10, SalesRankBy.QUANTITY);
        assertThat(r.rows()).hasSize(2);
        assertThat(r.rows().get(0).rank()).isEqualTo(1);
        assertThat(r.rows().get(1).rank()).isEqualTo(2);
        assertThat(r.rows().get(0).productName()).isEqualTo("Ống PPR D20");
    }

    @Test
    void bestSellersRejectsBadLimit() {
        assertThatThrownBy(() -> service.bestSellers(NOV_1, DEC_31, 0, SalesRankBy.QUANTITY))
                .hasMessageContaining("Số dòng");
    }

    // ===================== Hàng bán chậm =====================

    /** Tạo nhanh một sản phẩm còn tồn. */
    private static ProductResponse product(long id, String name, long stock, long cost) {
        return new ProductResponse(id, "SP" + id, name, 1L, "Nhóm", null, null, "cái",
                BigDecimal.valueOf(cost * 2), BigDecimal.valueOf(cost),
                BigDecimal.valueOf(stock), BigDecimal.ONE, StockStatus.IN_STOCK, true, true, null);
    }

    @Test
    void slowMovingFindsUnsoldAndOldSales() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 12, 0);
        when(catalogService.activeProductsInStock()).thenReturn(List.of(
                product(1, "Bán hôm qua", 10, 1_000),     // bán gần đây -> KHÔNG chậm
                product(2, "Bán 45 ngày trước", 5, 2_000), // -> chậm, 45 ngày
                product(3, "Chưa bán lần nào", 2, 9_000)));// -> chậm, lên đầu danh sách
        when(orderService.lastSoldAtByProduct()).thenReturn(Map.of(
                1L, now.minusDays(1),
                2L, now.minusDays(45)));

        SlowMovingReport r = service.slowMoving(30, now);

        assertThat(r.days()).isEqualTo(30);
        assertThat(r.rows()).hasSize(2);
        assertThat(r.rows().get(0).name()).isEqualTo("Chưa bán lần nào");   // chưa bán -> đầu tiên
        assertThat(r.rows().get(0).daysSinceLastSale()).isNull();
        assertThat(r.rows().get(1).daysSinceLastSale()).isEqualTo(45L);
        // Vốn đọng = 2 × 9.000 + 5 × 2.000 = 28.000
        assertThat(r.totalStockValue()).isEqualByComparingTo("28000");
    }

    @Test
    void slowMovingUsesConfiguredDaysWhenMissing() {
        when(catalogService.activeProductsInStock()).thenReturn(List.of());
        when(orderService.lastSoldAtByProduct()).thenReturn(Map.of());
        assertThat(service.slowMoving(null, LocalDateTime.now()).days()).isEqualTo(30);
    }

    // ===================== Lợi nhuận gộp =====================

    @Test
    void grossProfitByMonth() {
        givenDailyRevenue();   // tháng 11: 3.500.000 ; tháng 12: 300.000
        when(orderService.dailyCost(any(), any())).thenReturn(List.of(
                new DailyCost(LocalDate.parse("2026-11-17"), BigDecimal.valueOf(2_000_000)),
                new DailyCost(LocalDate.parse("2026-11-23"), BigDecimal.valueOf(800_000)),
                new DailyCost(LocalDate.parse("2026-12-01"), BigDecimal.valueOf(240_000))));

        ProfitReport r = service.grossProfit(NOV_1, DEC_31, GroupBy.MONTH);

        assertThat(r.rows()).hasSize(2);
        // Tháng 11: 3.500.000 − 2.800.000 = 700.000 ; tỷ suất 20.0%
        assertThat(r.rows().get(0).grossProfit()).isEqualByComparingTo("700000");
        assertThat(r.rows().get(0).marginPercent()).isEqualByComparingTo("20.0");
        // Tổng: 3.800.000 − 3.040.000 = 760.000 ; 20.0%
        assertThat(r.totalGrossProfit()).isEqualByComparingTo("760000");
        assertThat(r.marginPercent()).isEqualByComparingTo("20.0");
    }

    @Test
    void grossProfitMarginIsZeroWhenNoRevenue() {
        when(orderService.dailyRevenue(any(), any())).thenReturn(List.of());
        when(orderService.dailyCost(any(), any())).thenReturn(List.of());
        ProfitReport r = service.grossProfit(NOV_1, DEC_31, GroupBy.DAY);
        assertThat(r.rows()).isEmpty();
        assertThat(r.marginPercent()).isEqualByComparingTo("0");
    }
}
