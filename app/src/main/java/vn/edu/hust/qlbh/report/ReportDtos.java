package vn.edu.hust.qlbh.report;

import vn.edu.hust.qlbh.sales.OrderDtos.SalesRankBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * CÁC DTO của module Báo cáo. Ví dụ JSON: docs/frontendInstruction.md mục 4.9.
 */
public final class ReportDtos {

    private ReportDtos() {
    }

    /** Gộp số liệu theo: ngày / tuần (bắt đầu thứ Hai) / tháng. */
    public enum GroupBy { DAY, WEEK, MONTH }

    // ===================== DOANH THU (F11) =====================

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

    // ===================== HÀNG BÁN CHẠY (F13) =====================

    /**
     * Một sản phẩm trong bảng xếp hạng bán chạy.
     * Ví dụ: hạng 1 – Ống PPR D20 – "cây" – bán 85 – 3.825.000đ – có mặt trong 31 đơn.
     *
     * @param revenue tổng thành tiền các dòng đơn (chưa trừ giảm giá trên tổng đơn)
     */
    public record BestSellerRow(int rank, Long productId, String productName, String unit,
                                BigDecimal quantitySold, BigDecimal revenue, long orderCount) {
    }

    /** Báo cáo hàng bán chạy trong kỳ. */
    public record BestSellersReport(LocalDate from, LocalDate to, SalesRankBy rankBy, List<BestSellerRow> rows) {
    }

    // ===================== HÀNG BÁN CHẬM (F14) =====================

    /**
     * Một sản phẩm bán chậm: còn tồn nhưng không bán được trong N ngày gần nhất (hoặc chưa bán lần nào).
     *
     * @param stockValue        tiền vốn đang "nằm" trong kho = tồn × giá nhập
     * @param lastSoldAt        lần bán gần nhất; null = chưa bán lần nào
     * @param daysSinceLastSale số ngày từ lần bán gần nhất; null = chưa bán lần nào
     */
    public record SlowMovingRow(Long productId, String code, String name, String categoryName, String unit,
                                BigDecimal stockQty, BigDecimal costPrice, BigDecimal stockValue,
                                LocalDateTime lastSoldAt, Long daysSinceLastSale) {
    }

    /**
     * Báo cáo hàng bán chậm.
     *
     * @param days            ngưỡng số ngày không bán (mặc định 30 – app.report.slow-moving-days)
     * @param totalStockValue tổng vốn đọng trong các sản phẩm bán chậm
     */
    public record SlowMovingReport(int days, LocalDate asOf, List<SlowMovingRow> rows, BigDecimal totalStockValue) {
    }

    // ===================== LỢI NHUẬN GỘP (F15) =====================

    /**
     * Một dòng lợi nhuận gộp theo kỳ.
     *
     * @param revenue       doanh thu (đã trừ giảm giá) của các đơn hoàn thành
     * @param cost          giá vốn = Σ (giá nhập lúc bán × số lượng)
     * @param grossProfit   lợi nhuận gộp = doanh thu − giá vốn
     * @param marginPercent tỷ suất lợi nhuận gộp (%) = lợi nhuận / doanh thu × 100, làm tròn 1 chữ số; 0 nếu doanh thu = 0
     */
    public record ProfitRow(LocalDate periodStart, String label, BigDecimal revenue, BigDecimal cost,
                            BigDecimal grossProfit, BigDecimal marginPercent) {
    }

    /** Báo cáo lợi nhuận gộp: các dòng + dòng tổng. */
    public record ProfitReport(LocalDate from, LocalDate to, GroupBy groupBy, List<ProfitRow> rows,
                               BigDecimal totalRevenue, BigDecimal totalCost, BigDecimal totalGrossProfit,
                               BigDecimal marginPercent) {
    }
}
