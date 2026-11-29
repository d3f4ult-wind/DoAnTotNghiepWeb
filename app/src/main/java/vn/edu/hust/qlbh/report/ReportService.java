package vn.edu.hust.qlbh.report;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.report.ReportDtos.*;
import vn.edu.hust.qlbh.sales.OrderDtos.DailyRevenue;
import vn.edu.hust.qlbh.sales.OrderService;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * NGHIỆP VỤ BÁO CÁO. Mọi API /api/reports/** đều cần PIN chủ (auth/OwnerPinInterceptor; sau D15: vai trò CHỦ).
 *
 * Theo D13: module báo cáo KHÔNG đọc thẳng bảng đơn hàng mà lấy số liệu qua OrderService.dailyRevenue.
 *
 * Trạng thái: doanh thu ngày / tuần / tháng ✅ ; bán chạy, bán chậm, lợi nhuận gộp, Excel: giai đoạn 2.
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    // Định dạng ngày cho nhãn hiển thị.
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter WEEK = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MM/yyyy");

    private final OrderService orderService;

    /**
     * DOANH THU theo ngày / tuần / tháng trong khoảng [from, to] (bao gồm cả 2 đầu), chỉ tính đơn hoàn thành.
     *
     * Ví dụ: from 1/11, to 31/12, gộp theo THÁNG, có đơn ngày 17/11 (1.000.000), 23/11 (2.000.000), 1/12 (300.000)
     *   -> 2 dòng: "Tháng 11/2026" 3.000.000đ ; "Tháng 12/2026" 300.000đ ; tổng 3.300.000đ.
     *
     * Cách làm: lấy doanh thu TỪNG NGÀY, rồi gộp trong Java theo "ngày đầu kỳ":
     *   DAY = chính ngày đó ; WEEK = thứ Hai của tuần đó ; MONTH = mùng 1 của tháng đó.
     * Tại sao gộp trong Java mà không dùng SQL? Dễ đọc, dễ viết unit test (ReportServiceTest), không phụ thuộc hàm riêng của MySQL.
     *
     * @throws ApiException INVALID_RANGE (400) – ngày kết thúc trước ngày bắt đầu
     */
    public RevenueReport revenue(LocalDate from, LocalDate to, GroupBy groupBy) {
        // Bước 1: Kiểm tra khoảng ngày. isBefore: "trước".
        if (to.isBefore(from)) {
            throw ApiException.badRequest("INVALID_RANGE", "Ngày kết thúc phải sau ngày bắt đầu");
        }

        // Bước 2: Chuẩn bị 2 map "ngày đầu kỳ -> số đơn" và "ngày đầu kỳ -> doanh thu".
        // TreeMap = Map TỰ SẮP XẾP theo khoá (ở đây theo ngày tăng dần).
        Map<LocalDate, Long> counts = new TreeMap<>();
        Map<LocalDate, BigDecimal> sums = new TreeMap<>();

        // Bước 3: Gộp từng ngày vào kỳ của nó.
        for (DailyRevenue d : orderService.dailyRevenue(from, to)) {
            // "switch" dạng biểu thức (Java 14+): trả về giá trị theo từng trường hợp.
            LocalDate key = switch (groupBy) {
                case DAY -> d.day();
                case WEEK -> d.day().with(DayOfWeek.MONDAY);   // lùi về thứ Hai cùng tuần
                case MONTH -> d.day().withDayOfMonth(1);        // về mùng 1 cùng tháng
            };
            // merge: chưa có khoá thì đặt giá trị, có rồi thì cộng dồn (Long::sum / BigDecimal::add).
            counts.merge(key, d.orderCount(), Long::sum);
            sums.merge(key, d.revenue(), BigDecimal::add);
        }

        // Bước 4: Tạo các dòng báo cáo + dòng tổng.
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

    // TODO (giai đoạn 2 – F13): HÀNG BÁN CHẠY – tổng số lượng & doanh thu theo sản phẩm trong kỳ
    //   (sales_order_item join sales_order, status COMPLETED), sắp số lượng giảm dần, lấy N dòng đầu.
    //   Thêm hàm "API nội bộ" tương ứng ở OrderService (D13).
    public Object bestSellers(LocalDate from, LocalDate to, int limit) {
        throw ApiException.notImplemented("Hàng bán chạy");
    }

    // TODO (giai đoạn 2 – F14): HÀNG BÁN CHẬM – sản phẩm đang kinh doanh, còn tồn,
    //   không bán được trong N ngày gần nhất (app.report.slow-moving-days, mặc định 30).
    public Object slowMoving() {
        throw ApiException.notImplemented("Hàng bán chậm");
    }

    // TODO (giai đoạn 2 – F15): LỢI NHUẬN GỘP = Σ thành tiền − Σ (giá nhập lúc bán × số lượng) − giảm giá đơn.
    public Object grossProfit(LocalDate from, LocalDate to) {
        throw ApiException.notImplemented("Lợi nhuận gộp");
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
