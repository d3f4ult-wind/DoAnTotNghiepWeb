package vn.edu.hust.qlbh.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * CÁC DTO của module Báo cáo. Ví dụ JSON: docs/frontendInstruction.md mục 4.9.
 */
public final class ReportDtos {

    private ReportDtos() {
    }

    /** Gộp doanh thu theo: ngày / tuần (bắt đầu thứ Hai) / tháng. */
    public enum GroupBy { DAY, WEEK, MONTH }

    /**
     * Một dòng báo cáo doanh thu.
     * Ví dụ (gộp theo tuần): periodStart 2026-11-16, label "Tuần 16/11 – 22/11", 3 đơn, 1.500.000đ.
     *
     * @param periodStart ngày đầu kỳ (dùng để sắp xếp / vẽ biểu đồ)
     * @param label       nhãn tiếng Việt để hiển thị
     */
    public record RevenueRow(LocalDate periodStart, String label, long orderCount, BigDecimal revenue) {
    }

    /** Toàn bộ báo cáo doanh thu: các dòng + dòng tổng. */
    public record RevenueReport(LocalDate from, LocalDate to, GroupBy groupBy,
                                List<RevenueRow> rows, long totalOrders, BigDecimal totalRevenue) {
    }
}
