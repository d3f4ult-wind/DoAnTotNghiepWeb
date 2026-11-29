package vn.edu.hust.qlbh.report;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.report.ReportDtos.*;

import java.time.LocalDate;

/**
 * CONTROLLER BÁO CÁO – /api/reports/... Được OwnerPinInterceptor bảo vệ bằng PIN chủ
 * (gọi khi chưa nhập PIN -> 403 PIN_REQUIRED). Mô tả cho frontend: docs/frontendInstruction.md mục 4.9.
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ExcelExportService excelExportService;

    /**
     * GET /api/reports/revenue?from=2026-11-01&to=2026-11-30&groupBy=WEEK – doanh thu theo kỳ.
     *
     * @param groupBy defaultValue = "DAY": không gửi thì gộp theo ngày. Spring tự đổi chữ "WEEK" thành enum.
     */
    @GetMapping("/revenue")
    public RevenueReport revenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "DAY") GroupBy groupBy) {
        return reportService.revenue(from, to, groupBy);
    }

    /** GET /api/reports/best-sellers – giai đoạn 2 (hiện trả 501). */
    @GetMapping("/best-sellers")
    public Object bestSellers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit) {
        return reportService.bestSellers(from, to, limit);
    }

    /** GET /api/reports/slow-moving – giai đoạn 2. */
    @GetMapping("/slow-moving")
    public Object slowMoving() {
        return reportService.slowMoving();
    }

    /** GET /api/reports/gross-profit – giai đoạn 2. */
    @GetMapping("/gross-profit")
    public Object grossProfit(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.grossProfit(from, to);
    }

    /**
     * GET /api/reports/revenue/export?from=&to= – tải file Excel (giai đoạn 2).
     *
     * Trả về ResponseEntity<byte[]> = nội dung file nhị phân, kèm 2 header:
     *   Content-Disposition: attachment; filename="..."  -> trình duyệt TẢI VỀ thay vì mở
     *   Content-Type: kiểu file Excel .xlsx
     */
    @GetMapping("/revenue/export")
    public ResponseEntity<byte[]> exportRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        byte[] file = excelExportService.exportRevenueS1a(from, to);
        String name = "so-doanh-thu_" + from + "_" + to + ".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }
}
