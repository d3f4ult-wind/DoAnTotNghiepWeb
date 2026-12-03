package vn.edu.hust.qlbh.report;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import vn.edu.hust.qlbh.config.AppProperties;
import vn.edu.hust.qlbh.report.ReportDtos.GroupBy;
import vn.edu.hust.qlbh.report.ReportDtos.RevenueReport;
import vn.edu.hust.qlbh.report.ReportDtos.RevenueRow;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * UNIT TEST: xuất sổ doanh thu mẫu S1a-HKD (F16) – ExcelExportService.
 * Không cần CSDL: ReportService là mock (giả lập số liệu doanh thu từng ngày).
 * Cách kiểm tra: tạo file Excel thành mảng byte, rồi MỞ LẠI bằng Apache POI và đọc từng ô.
 */
class ExcelExportServiceTest {

    private static final LocalDate FROM = LocalDate.of(2026, 11, 1);
    private static final LocalDate TO = LocalDate.of(2026, 11, 30);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

    private final ReportService reportService = mock(ReportService.class);

    /** Tạo service với thông tin hộ kinh doanh cho trước (null = chưa cấu hình). */
    private ExcelExportService service(AppProperties.Shop shop) {
        return new ExcelExportService(reportService, new AppProperties(null, null, null, null, shop));
    }

    /** Đọc toàn bộ chữ / số trong sheet thành danh sách dòng để dễ kiểm tra. */
    private static List<String> readAll(byte[] file) throws Exception {
        List<String> lines = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            Sheet sheet = wb.getSheetAt(0);
            for (Row row : sheet) {
                StringBuilder sb = new StringBuilder();
                for (Cell c : row) {
                    // Ô số: in dạng số nguyên (tiền); ô chữ: in chữ.
                    String v = c.getCellType() == CellType.NUMERIC
                            ? String.valueOf((long) c.getNumericCellValue())
                            : c.getStringCellValue();
                    sb.append(v).append(" | ");
                }
                lines.add(sb.toString());
            }
        }
        return lines;
    }

    @Test
    void oneRowPerDayWithTotalAndHeader() throws Exception {
        // 2 ngày có bán: 17/11 (3 đơn, 1.500.000) và 18/11 (1 đơn, 250.000)
        when(reportService.revenue(FROM, TO, GroupBy.DAY)).thenReturn(new RevenueReport(FROM, TO, GroupBy.DAY,
                List.of(new RevenueRow(LocalDate.of(2026, 11, 17), "17/11/2026", 3, new BigDecimal("1500000")),
                        new RevenueRow(LocalDate.of(2026, 11, 18), "18/11/2026", 1, new BigDecimal("250000"))),
                4, new BigDecimal("1750000")));

        byte[] file = service(new AppProperties.Shop("Cửa hàng ABC", "Số 1 phố X", "0101234567", "Số 1 phố X"))
                .exportRevenueS1a(FROM, TO, TODAY);
        String all = String.join("\n", readAll(file));

        // Phần đầu đúng mẫu
        assertThat(all).contains("HỘ, CÁ NHÂN KINH DOANH: Cửa hàng ABC", "Mẫu số S1a-HKD",
                "Mã số thuế: 0101234567", "SỔ DOANH THU BÁN HÀNG HÓA, DỊCH VỤ", "Kỳ kê khai: Tháng 11/2026");
        // Tiêu đề bảng + ký hiệu cột
        assertThat(all).contains("Ngày tháng | Diễn giải | Số tiền", "A | B | 1");
        // Mỗi ngày một dòng, số tiền là SỐ (không phải chữ)
        assertThat(all).contains("Bán hàng hóa ngày 17/11/2026 (3 đơn) | 1500000",
                "Bán hàng hóa ngày 18/11/2026 (1 đơn) | 250000");
        // Dòng tổng + chữ ký
        assertThat(all).contains("Tổng cộng | 1750000", "Ngày 03 tháng 12 năm 2026",
                "NGƯỜI ĐẠI DIỆN HỘ KINH DOANH/ CÁ NHÂN KINH DOANH");
    }

    @Test
    void emptyPeriodAndMissingShopInfoUseBlankLines() throws Exception {
        when(reportService.revenue(FROM, TO, GroupBy.DAY))
                .thenReturn(new RevenueReport(FROM, TO, GroupBy.DAY, List.of(), 0, BigDecimal.ZERO));

        String all = String.join("\n", readAll(service(null).exportRevenueS1a(FROM, TO, TODAY)));

        // Chưa cấu hình thông tin hộ kinh doanh -> dòng chấm để ghi tay
        assertThat(all).contains("Mã số thuế: " + ExcelExportService.BLANK);
        // Không bán gì vẫn có dòng ghi rõ + tổng 0
        assertThat(all).contains("Không phát sinh doanh thu trong kỳ", "Tổng cộng | 0");
    }

    @Test
    void periodLabels() {
        assertThat(ExcelExportService.periodLabel(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)))
                .isEqualTo("Tháng 02/2026");
        assertThat(ExcelExportService.periodLabel(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 31)))
                .isEqualTo("Quý 4/2026");
        assertThat(ExcelExportService.periodLabel(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .isEqualTo("Năm 2026");
        assertThat(ExcelExportService.periodLabel(LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 20)))
                .isEqualTo("Từ ngày 05/11/2026 đến ngày 20/11/2026");
    }
}
