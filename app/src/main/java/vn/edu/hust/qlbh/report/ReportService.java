package vn.edu.hust.qlbh.report;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.edu.hust.qlbh.catalog.CatalogDtos.ProductResponse;
import vn.edu.hust.qlbh.catalog.CatalogService;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.common.Money;
import vn.edu.hust.qlbh.config.AppProperties;
import vn.edu.hust.qlbh.report.ReportDtos.*;
import vn.edu.hust.qlbh.sales.OrderDtos.DailyCost;
import vn.edu.hust.qlbh.sales.OrderDtos.DailyRevenue;
import vn.edu.hust.qlbh.sales.OrderDtos.ProductSales;
import vn.edu.hust.qlbh.sales.OrderDtos.SalesRankBy;
import vn.edu.hust.qlbh.sales.OrderService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * NGHIỆP VỤ BÁO CÁO. Mọi API /api/reports/** chỉ dành cho vai trò CHỦ (config/SecurityConfig – D15).
 *
 * Theo D13: module báo cáo KHÔNG đọc thẳng bảng của module khác, mà lấy số liệu qua
 * OrderService (đơn hàng) và CatalogService (sản phẩm), rồi tổng hợp tại đây.
 *
 * Gồm 4 báo cáo:
 *   - revenue      doanh thu ngày / tuần / tháng (F11)
 *   - bestSellers  hàng bán chạy (F13)
 *   - slowMoving   hàng bán chậm (F14)
 *   - grossProfit  lợi nhuận gộp (F15 – SV đề xuất, D06)
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    // Định dạng ngày cho nhãn hiển thị.
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter WEEK = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/yyyy");

    /** Giới hạn số dòng hàng bán chạy (tránh trả về quá nhiều). */
    private static final int MAX_LIMIT = 100;

    private final OrderService orderService;
    private final CatalogService catalogService;
    private final AppProperties props;

    // =====================================================================
    // DOANH THU (F11)
    // =====================================================================

    /**
     * DOANH THU theo ngày / tuần / tháng trong khoảng [from, to] (bao gồm cả 2 đầu), chỉ tính đơn hoàn thành.
     *
     * Ví dụ: from 1/11, to 31/12, gộp theo THÁNG, có đơn ngày 17/11 (1.000.000), 23/11 (2.000.000), 1/12 (300.000)
     *   -> 2 dòng: "Tháng 11/2026" 3.000.000đ ; "Tháng 12/2026" 300.000đ ; tổng 3.300.000đ.
     *
     * Cách làm: lấy doanh thu TỪNG NGÀY rồi gộp trong Java theo "ngày đầu kỳ" (hàm periodKey).
     * Tại sao gộp trong Java mà không dùng SQL? Dễ đọc, dễ viết unit test, không phụ thuộc hàm riêng của MySQL.
     *
     * @throws ApiException INVALID_RANGE (400) – ngày kết thúc trước ngày bắt đầu
     */
    public RevenueReport revenue(LocalDate from, LocalDate to, GroupBy groupBy) {
        // Bước 1: Kiểm tra khoảng ngày.
        checkRange(from, to);

        // Bước 2: Gộp số đơn và doanh thu từng ngày vào kỳ của nó.
        // TreeMap = Map TỰ SẮP XẾP theo khoá (ở đây theo ngày tăng dần).
        Map<LocalDate, Long> counts = new TreeMap<>();
        Map<LocalDate, BigDecimal> sums = new TreeMap<>();
        for (DailyRevenue d : orderService.dailyRevenue(from, to)) {
            LocalDate key = periodKey(d.day(), groupBy);
            // merge: chưa có khoá thì đặt giá trị, có rồi thì cộng dồn (Long::sum / BigDecimal::add).
            counts.merge(key, d.orderCount(), Long::sum);
            sums.merge(key, d.revenue(), BigDecimal::add);
        }

        // Bước 3: Tạo các dòng báo cáo + dòng tổng.
        List<RevenueRow> rows = new ArrayList<>();
        long totalOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        for (LocalDate key : counts.keySet()) {          // TreeMap nên duyệt theo ngày tăng dần
            long n = counts.get(key);
            BigDecimal revenue = sums.get(key);
            rows.add(new RevenueRow(key, label(key, groupBy), n, revenue));
            totalOrders += n;
            totalRevenue = totalRevenue.add(revenue);
        }
        return new RevenueReport(from, to, groupBy, rows, totalOrders, totalRevenue);
    }

    // =====================================================================
    // HÀNG BÁN CHẠY (F13) – khách đã xác nhận (phỏng vấn câu 17)
    // =====================================================================

    /**
     * HÀNG BÁN CHẠY trong kỳ, xếp hạng theo số lượng hoặc doanh thu.
     *
     * Ví dụ: bestSellers(1/11, 30/11, 10, QUANTITY) -> top 10 tháng 11 theo số lượng bán, hạng 1 ở đầu.
     *
     * @param limit  số sản phẩm muốn xem (1–100)
     * @param rankBy QUANTITY (mặc định) hoặc REVENUE – xem lý do ở SalesOrderRepository.bestSellersByRevenue
     * @throws ApiException INVALID_RANGE (400); INVALID_LIMIT (400) – limit ngoài 1–100
     */
    public BestSellersReport bestSellers(LocalDate from, LocalDate to, int limit, SalesRankBy rankBy) {
        // Bước 1: Kiểm tra tham số.
        checkRange(from, to);
        if (limit < 1 || limit > MAX_LIMIT) {
            throw ApiException.badRequest("INVALID_LIMIT", "Số dòng phải từ 1 đến " + MAX_LIMIT);
        }

        // Bước 2: Lấy doanh số đã xếp hạng sẵn từ module bán hàng, đánh số hạng 1, 2, 3...
        List<ProductSales> sales = orderService.bestSellers(from, to, limit, rankBy);
        List<BestSellerRow> rows = new ArrayList<>();
        for (int i = 0; i < sales.size(); i++) {     // vòng for có chỉ số i để biết hạng (i + 1)
            ProductSales s = sales.get(i);
            rows.add(new BestSellerRow(i + 1, s.productId(), s.productName(), s.unit(),
                    s.quantitySold(), s.revenue(), s.orderCount()));
        }
        return new BestSellersReport(from, to, rankBy, rows);
    }

    // =====================================================================
    // HÀNG BÁN CHẬM (F14) – khách đã xác nhận (phỏng vấn câu 18)
    // =====================================================================

    /**
     * HÀNG BÁN CHẬM: sản phẩm đang kinh doanh, CÒN TỒN, nhưng không bán được trong `days` ngày gần nhất
     * (kể cả sản phẩm chưa bán lần nào).
     *
     * Ví dụ: days = 30, hôm nay 1/12 -> "Máy lọc RO 10 lõi" còn 3 bộ, bán lần cuối 10/10 (52 ngày) -> bán chậm.
     *
     * Sắp xếp: chưa bán lần nào lên đầu, rồi lâu chưa bán nhất, rồi vốn đọng nhiều nhất
     *   -> chủ quán thấy ngay mặt hàng nào cần xả / ngừng nhập.
     *
     * @param days số ngày không bán; null = lấy cấu hình app.report.slow-moving-days (30)
     * @throws ApiException INVALID_DAYS (400) – days < 1
     */
    public SlowMovingReport slowMoving(Integer days) {
        return slowMoving(days, LocalDateTime.now());
    }

    /**
     * Bản có tham số "thời điểm hiện tại" – để unit test truyền ngày cố định (không phụ thuộc đồng hồ máy).
     * Không ghi "public": chỉ class cùng package (và test cùng package) gọi được.
     */
    SlowMovingReport slowMoving(Integer days, LocalDateTime now) {
        // Bước 1: Ngưỡng số ngày.
        int threshold = days != null ? days : props.report().slowMovingDays();
        if (threshold < 1) {
            throw ApiException.badRequest("INVALID_DAYS", "Số ngày phải lớn hơn 0");
        }
        LocalDateTime cutoff = now.minusDays(threshold);   // bán trước mốc này = bán chậm

        // Bước 2: Lấy sản phẩm còn tồn (module catalog) và lần bán gần nhất (module bán hàng).
        Map<Long, LocalDateTime> lastSold = orderService.lastSoldAtByProduct();
        List<SlowMovingRow> rows = new ArrayList<>();
        BigDecimal totalValue = BigDecimal.ZERO;

        // Bước 3: Lọc sản phẩm bán chậm.
        for (ProductResponse p : catalogService.activeProductsInStock()) {
            LocalDateTime last = lastSold.get(p.id());        // null = chưa bán lần nào
            if (last != null && last.isAfter(cutoff)) {
                continue;                                     // vẫn bán đều -> bỏ qua ("continue" = sang sản phẩm tiếp)
            }
            // ChronoUnit.DAYS.between(a, b): số ngày giữa 2 thời điểm.
            Long daysSince = last == null ? null : ChronoUnit.DAYS.between(last, now);
            BigDecimal value = Money.round(p.stockQty().multiply(p.costPrice()));
            rows.add(new SlowMovingRow(p.id(), p.code(), p.name(), p.categoryName(), p.unit(),
                    p.stockQty(), p.costPrice(), value, last, daysSince));
            totalValue = totalValue.add(value);
        }

        // Bước 4: Sắp xếp. Comparator = "luật so sánh" để sort:
        //   - nullsFirst + reverseOrder: chưa bán (null) lên đầu, sau đó số ngày lớn trước;
        //   - thenComparing: nếu bằng nhau thì so tiếp vốn đọng, lớn trước.
        //   (<SlowMovingRow, Long>, <Long>, <BigDecimal>: ghi rõ kiểu dữ liệu để trình biên dịch khỏi phải đoán.)
        rows.sort(Comparator
                .<SlowMovingRow, Long>comparing(SlowMovingRow::daysSinceLastSale,
                        Comparator.nullsFirst(Comparator.<Long>reverseOrder()))
                .thenComparing(SlowMovingRow::stockValue, Comparator.<BigDecimal>reverseOrder()));
        return new SlowMovingReport(threshold, now.toLocalDate(), rows, totalValue);
    }

    // =====================================================================
    // LỢI NHUẬN GỘP (F15) – SV đề xuất (D06), giới thiệu với khách, bỏ nếu khách không cần
    // =====================================================================

    /**
     * LỢI NHUẬN GỘP theo ngày / tuần / tháng: doanh thu − giá vốn.
     *
     * Ví dụ tháng 11: doanh thu 72.000.000đ, giá vốn 57.600.000đ -> lợi nhuận gộp 14.400.000đ, tỷ suất 20,0%.
     *
     * Lưu ý giải thích khi bảo vệ:
     *   - "Giá vốn" dùng GIÁ NHẬP LÚC BÁN đã chụp vào từng dòng đơn (D11) -> đổi giá nhập sau này không làm sai số cũ.
     *   - Đây là lợi nhuận GỘP: chưa trừ chi phí khác (tiền điện, thuê mặt bằng, vận chuyển...).
     *
     * @throws ApiException INVALID_RANGE (400)
     */
    public ProfitReport grossProfit(LocalDate from, LocalDate to, GroupBy groupBy) {
        // Bước 1: Kiểm tra khoảng ngày.
        checkRange(from, to);

        // Bước 2: Gộp doanh thu và giá vốn từng ngày vào kỳ.
        Map<LocalDate, BigDecimal> revenue = new TreeMap<>();
        Map<LocalDate, BigDecimal> cost = new TreeMap<>();
        for (DailyRevenue d : orderService.dailyRevenue(from, to)) {
            revenue.merge(periodKey(d.day(), groupBy), d.revenue(), BigDecimal::add);
        }
        for (DailyCost c : orderService.dailyCost(from, to)) {
            cost.merge(periodKey(c.day(), groupBy), c.cost(), BigDecimal::add);
        }

        // Bước 3: Hợp các kỳ của 2 map (TreeSet tự sắp xếp và bỏ trùng), tính lợi nhuận từng kỳ.
        Set<LocalDate> keys = new TreeSet<>(revenue.keySet());
        keys.addAll(cost.keySet());
        List<ProfitRow> rows = new ArrayList<>();
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        for (LocalDate key : keys) {
            // getOrDefault: không có khoá thì lấy giá trị mặc định (0).
            BigDecimal r = revenue.getOrDefault(key, BigDecimal.ZERO);
            BigDecimal c = cost.getOrDefault(key, BigDecimal.ZERO);
            rows.add(new ProfitRow(key, label(key, groupBy), r, c, r.subtract(c), margin(r, c)));
            totalRevenue = totalRevenue.add(r);
            totalCost = totalCost.add(c);
        }
        return new ProfitReport(from, to, groupBy, rows, totalRevenue, totalCost,
                totalRevenue.subtract(totalCost), margin(totalRevenue, totalCost));
    }

    // =====================================================================
    // Hàm phụ
    // =====================================================================

    /** Ngày kết thúc không được trước ngày bắt đầu. */
    private static void checkRange(LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw ApiException.badRequest("INVALID_RANGE", "Ngày kết thúc phải sau ngày bắt đầu");
        }
    }

    /**
     * "Ngày đầu kỳ" của một ngày: DAY = chính nó ; WEEK = thứ Hai cùng tuần ; MONTH = mùng 1 cùng tháng.
     * Ví dụ: 18/11/2026 (thứ Tư) -> WEEK: 16/11/2026 ; MONTH: 01/11/2026.
     */
    private static LocalDate periodKey(LocalDate day, GroupBy groupBy) {
        // "switch" dạng biểu thức (Java 14+): trả về giá trị theo từng trường hợp.
        return switch (groupBy) {
            case DAY -> day;
            case WEEK -> day.with(DayOfWeek.MONDAY);
            case MONTH -> day.withDayOfMonth(1);
        };
    }

    /**
     * Tỷ suất lợi nhuận gộp (%) = (doanh thu − giá vốn) / doanh thu × 100, làm tròn 1 chữ số thập phân.
     * Ví dụ: doanh thu 1.000.000, giá vốn 800.000 -> 20.0. Doanh thu 0 -> 0 (tránh chia cho 0).
     */
    private static BigDecimal margin(BigDecimal revenue, BigDecimal cost) {
        if (revenue.signum() == 0) {
            return BigDecimal.ZERO;
        }
        // divide(số chia, 4, HALF_UP): chia lấy 4 chữ số thập phân, rồi nhân 100 và làm tròn còn 1 chữ số.
        return revenue.subtract(cost).divide(revenue, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100)).setScale(1, RoundingMode.HALF_UP);
    }

    /**
     * Nhãn hiển thị của một kỳ.
     * Ví dụ: DAY 17/11/2026 -> "17/11/2026" ; WEEK 16/11 -> "Tuần 16/11 – 22/11" ; MONTH -> "Tháng 11/2026"
     */
    private static String label(LocalDate key, GroupBy groupBy) {
        return switch (groupBy) {
            case DAY -> key.format(DAY);
            case WEEK -> "Tuần " + key.format(WEEK) + " – " + key.plusDays(6).format(WEEK);
            case MONTH -> "Tháng " + key.format(MONTH);
        };
    }
}
