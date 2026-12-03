package vn.edu.hust.qlbh.report;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import vn.edu.hust.qlbh.common.ApiException;
import vn.edu.hust.qlbh.config.AppProperties;
import vn.edu.hust.qlbh.report.ReportDtos.GroupBy;
import vn.edu.hust.qlbh.report.ReportDtos.RevenueReport;
import vn.edu.hust.qlbh.report.ReportDtos.RevenueRow;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;

/**
 * XUẤT SỔ DOANH THU RA EXCEL THEO MẪU S1a-HKD (F16) – "Sổ doanh thu bán hàng hóa, dịch vụ",
 * ban hành kèm Thông tư 152/2025/TT-BTC (áp dụng từ 01/01/2026, thay Thông tư 88/2021) – quyết định D05, D20.
 *
 * Tại sao mẫu này: khách xác nhận cần xuất Excel (phỏng vấn câu 23); hộ kinh doanh doanh thu dưới 1 tỷ/năm
 * (như cửa hàng – khoảng 70–80 triệu/tháng) dùng mẫu S1a-HKD để theo dõi, đối chiếu doanh thu với cơ quan thuế.
 *
 * Bố cục đã đối chiếu với mẫu chính thức (Công báo số 51, ngày 23/01/2026):
 *
 *   HỘ, CÁ NHÂN KINH DOANH: ...                          Mẫu số S1a-HKD
 *   Địa chỉ: ...                         (Kèm theo Thông tư số 152/2025/TT-BTC ngày 31 tháng 12 năm 2025
 *   Mã số thuế: ...                                          của Bộ trưởng Bộ Tài chính)
 *
 *                       SỔ DOANH THU BÁN HÀNG HÓA, DỊCH VỤ
 *                       Địa điểm kinh doanh: ...
 *                       Kỳ kê khai: ...
 *                                                                     Đơn vị tính: đồng
 *   | Ngày tháng |              Diễn giải                 |     Số tiền     |
 *   |     A      |                  B                     |        1        |
 *   | 17/11/2026 | Bán hàng hóa ngày 17/11/2026 (5 đơn)   |       3.250.000 |
 *   |            | Tổng cộng                              |      72.000.000 |
 *                                                      Ngày 03 tháng 12 năm 2026
 *                                            NGƯỜI ĐẠI DIỆN HỘ KINH DOANH/ CÁ NHÂN KINH DOANH
 *                                                 (Ký, ghi rõ họ tên, đóng dấu (nếu có))
 *
 * Cách ghi (theo hướng dẫn của mẫu: cột B ghi "theo từng nghiệp vụ hoặc theo định kỳ"):
 *   - MỖI NGÀY MỘT DÒNG: cộng doanh thu các đơn HOÀN THÀNH trong ngày (đơn huỷ không tính).
 *     Lấy số liệu từ ReportService.revenue(..., DAY) – cùng con số với báo cáo doanh thu trên màn hình.
 *   - Doanh thu ghi nhận lúc bán, kể cả đơn khách còn nợ (đúng nghĩa "doanh thu bán hàng").
 *   - Ngày không bán thì không có dòng.
 *   - Thông tin hộ kinh doanh lấy từ cấu hình app.shop.* (AppProperties.Shop); trống thì in dòng chấm để ghi tay.
 *
 * Thư viện: Apache POI (khai báo trong pom.xml, artifact poi-ooxml) – đọc/ghi file Excel bằng Java.
 *   Workbook = cả file Excel; Sheet = một trang tính; Row = một dòng; Cell = một ô; CellStyle = định dạng ô.
 *   XSSFWorkbook = loại file .xlsx (Excel 2007 trở lên).
 */
@Service
@RequiredArgsConstructor
public class ExcelExportService {

    /** Chuỗi chấm thay cho thông tin còn trống, để chủ cửa hàng ghi tay sau khi in. */
    static final String BLANK = "..................................................";

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Độ rộng 3 cột, tính bằng "số ký tự". POI đo theo 1/256 ký tự nên khi đặt sẽ nhân 256.
    private static final int WIDTH_A = 14;
    private static final int WIDTH_B = 58;
    private static final int WIDTH_C = 22;

    private final ReportService reportService;
    private final AppProperties props;

    /**
     * Tạo file Excel sổ doanh thu mẫu S1a-HKD cho kỳ [from, to] (bao gồm cả 2 đầu).
     *
     * Ví dụ: exportRevenueS1a(01/11/2026, 30/11/2026) -> file .xlsx "Kỳ kê khai: Tháng 11/2026",
     *        mỗi ngày có bán một dòng, dòng cuối "Tổng cộng" = tổng doanh thu tháng 11.
     *
     * @param from ngày bắt đầu kỳ
     * @param to   ngày kết thúc kỳ
     * @return nội dung file .xlsx (mảng byte) để controller gửi về trình duyệt
     * @throws ApiException INVALID_RANGE (400) – ngày kết thúc trước ngày bắt đầu (do ReportService kiểm tra)
     */
    public byte[] exportRevenueS1a(LocalDate from, LocalDate to) {
        // Ngày ký ở cuối sổ = hôm nay. Tách ra hàm có tham số "today" để unit test cố định được ngày.
        return exportRevenueS1a(from, to, LocalDate.now());
    }

    /**
     * Giống hàm trên nhưng truyền vào "hôm nay" (dùng trong unit test).
     * Không ghi "public" -> chỉ class cùng package (kể cả test cùng package) gọi được.
     */
    byte[] exportRevenueS1a(LocalDate from, LocalDate to, LocalDate today) {
        // Bước 1: Lấy doanh thu TỪNG NGÀY của kỳ (đã kiểm tra from <= to bên trong).
        RevenueReport report = reportService.revenue(from, to, GroupBy.DAY);

        // Bước 2: Tạo file Excel trong bộ nhớ.
        // "try (...) { }" = try-with-resources: tự đóng workbook khi xong (kể cả khi có lỗi) để giải phóng bộ nhớ.
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Styles st = new Styles(wb);
            Sheet sheet = wb.createSheet("S1a-HKD");
            sheet.setColumnWidth(0, WIDTH_A * 256);
            sheet.setColumnWidth(1, WIDTH_B * 256);
            sheet.setColumnWidth(2, WIDTH_C * 256);

            // Bước 3: Phần đầu sổ (thông tin hộ kinh doanh + số hiệu mẫu).
            AppProperties.Shop shop = props.shop();
            int r = 0;   // chỉ số dòng đang ghi, bắt đầu từ 0 (= dòng 1 trong Excel)
            text(sheet, r, 0, "HỘ, CÁ NHÂN KINH DOANH: " + orBlank(shop == null ? null : shop.name()), st.bold);
            text(sheet, r, 2, "Mẫu số S1a-HKD", st.boldCenter);
            r++;
            text(sheet, r, 0, "Địa chỉ: " + orBlank(shop == null ? null : shop.address()), st.normal);
            // Dòng chú thích mẫu dài -> gộp 2 dòng ở cột C và cho xuống dòng (wrap).
            text(sheet, r, 2, "(Kèm theo Thông tư số 152/2025/TT-BTC ngày 31 tháng 12 năm 2025 "
                    + "của Bộ trưởng Bộ Tài chính)", st.italicCenterWrap);
            sheet.addMergedRegion(new CellRangeAddress(r, r + 1, 2, 2));
            r++;
            text(sheet, r, 0, "Mã số thuế: " + orBlank(shop == null ? null : shop.taxCode()), st.normal);
            r += 2;   // chừa 1 dòng trống

            // Bước 4: Tên sổ + địa điểm + kỳ kê khai, căn giữa trên cả 3 cột (gộp ô A:C).
            mergedText(sheet, r++, "SỔ DOANH THU BÁN HÀNG HÓA, DỊCH VỤ", st.title);
            mergedText(sheet, r++, "Địa điểm kinh doanh: " + orBlank(shop == null ? null : shop.location()), st.center);
            mergedText(sheet, r++, "Kỳ kê khai: " + periodLabel(from, to), st.center);
            r++;
            text(sheet, r++, 2, "Đơn vị tính: đồng", st.italicRight);

            // Bước 5: Tiêu đề bảng (2 dòng: tên cột + ký hiệu cột A, B, 1 như mẫu).
            int headerRow = r;
            text(sheet, r, 0, "Ngày tháng", st.header);
            text(sheet, r, 1, "Diễn giải", st.header);
            text(sheet, r, 2, "Số tiền", st.header);
            r++;
            text(sheet, r, 0, "A", st.headerCode);
            text(sheet, r, 1, "B", st.headerCode);
            text(sheet, r, 2, "1", st.headerCode);
            r++;

            // Bước 6: Mỗi ngày có bán -> một dòng.
            for (RevenueRow row : report.rows()) {
                Row x = sheet.createRow(r++);
                // Ô ngày ghi kiểu NGÀY thật (không phải chữ) để Excel sắp xếp / lọc được; hiển thị dd/mm/yyyy.
                Cell date = x.createCell(0);
                date.setCellValue(row.periodStart());
                date.setCellStyle(st.date);
                cell(x, 1, "Bán hàng hóa ngày " + row.periodStart().format(DMY)
                        + " (" + row.orderCount() + " đơn)", st.body);
                Cell money = x.createCell(2);
                // setCellValue(double): ô Excel chỉ lưu số dạng double. Tiền VND là số nguyên < 10^15 nên đổi
                // sang double không mất chính xác.
                money.setCellValue(row.revenue().doubleValue());
                money.setCellStyle(st.money);
            }
            // Kỳ không bán gì: vẫn có 1 dòng ghi rõ để sổ không bị trống trơn.
            if (report.rows().isEmpty()) {
                Row x = sheet.createRow(r++);
                cell(x, 0, "", st.body);
                cell(x, 1, "Không phát sinh doanh thu trong kỳ", st.body);
                cell(x, 2, "", st.body);
            }

            // Bước 7: Dòng "Tổng cộng" (ghi số đã tính sẵn – khớp báo cáo trên màn hình).
            Row total = sheet.createRow(r++);
            cell(total, 0, "", st.totalLabel);
            cell(total, 1, "Tổng cộng", st.totalLabel);
            Cell sum = total.createCell(2);
            sum.setCellValue(report.totalRevenue().doubleValue());
            sum.setCellStyle(st.totalMoney);
            r++;

            // Bước 8: Ngày lập sổ + chữ ký người đại diện (gộp ô B:C, căn giữa).
            // String.format("%02d", 3) -> "03": luôn đủ 2 chữ số.
            signature(sheet, r++, "Ngày " + String.format("%02d", today.getDayOfMonth())
                    + " tháng " + String.format("%02d", today.getMonthValue())
                    + " năm " + today.getYear(), st.italicCenter);
            signature(sheet, r++, "NGƯỜI ĐẠI DIỆN HỘ KINH DOANH/ CÁ NHÂN KINH DOANH", st.boldCenter);
            signature(sheet, r, "(Ký, ghi rõ họ tên, đóng dấu (nếu có))", st.italicCenter);

            // Bước 9: Thiết lập in: khổ A4 dọc, co vừa 1 trang ngang; lặp lại dòng tiêu đề bảng ở mỗi trang.
            sheet.getPrintSetup().setPaperSize(PrintSetup.A4_PAPERSIZE);
            sheet.setFitToPage(true);
            sheet.getPrintSetup().setFitWidth((short) 1);
            sheet.getPrintSetup().setFitHeight((short) 0);   // 0 = không giới hạn số trang theo chiều dọc
            sheet.setRepeatingRows(new CellRangeAddress(headerRow, headerRow + 1, -1, -1));

            // Bước 10: Ghi workbook ra mảng byte.
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            // Ghi vào bộ nhớ gần như không bao giờ lỗi; nếu có thì đổi thành lỗi không cần khai báo (unchecked).
            throw new UncheckedIOException("Không tạo được file Excel", e);
        }
    }

    /**
     * Chữ "Kỳ kê khai" dễ đọc.
     * Ví dụ: 01/11–30/11/2026 -> "Tháng 11/2026" ; 01/10–31/12/2026 -> "Quý 4/2026" ;
     *        01/01–31/12/2026 -> "Năm 2026" ; còn lại -> "Từ ngày 05/11/2026 đến ngày 20/11/2026".
     * Không ghi "private" để unit test cùng package gọi được.
     */
    static String periodLabel(LocalDate from, LocalDate to) {
        // TemporalAdjusters.lastDayOfMonth(): ngày cuối cùng của tháng (28/29/30/31 tuỳ tháng).
        LocalDate endOfMonth = from.with(TemporalAdjusters.lastDayOfMonth());
        if (from.getDayOfMonth() == 1 && to.equals(endOfMonth)) {
            return "Tháng " + String.format("%02d", from.getMonthValue()) + "/" + from.getYear();
        }
        if (from.getDayOfYear() == 1 && to.equals(from.with(TemporalAdjusters.lastDayOfYear()))) {
            return "Năm " + from.getYear();
        }
        // Quý: bắt đầu ngày 1 của tháng 1/4/7/10, kết thúc đúng ngày cuối của tháng thứ 3 trong quý.
        // IsoFields.QUARTER_OF_YEAR: số quý (1–4) của một ngày.
        boolean quarterStart = from.getDayOfMonth() == 1 && (from.getMonthValue() - 1) % 3 == 0;
        LocalDate quarterEnd = from.plusMonths(2).with(TemporalAdjusters.lastDayOfMonth());
        if (quarterStart && to.equals(quarterEnd)) {
            return "Quý " + from.get(IsoFields.QUARTER_OF_YEAR) + "/" + from.getYear();
        }
        return "Từ ngày " + from.format(DMY) + " đến ngày " + to.format(DMY);
    }

    // ------------------------------------------------------------------ tiện ích ghi ô

    /** Trống / null -> dòng chấm để ghi tay. */
    private static String orBlank(String s) {
        return s == null || s.isBlank() ? BLANK : s.trim();
    }

    /** Ghi chữ vào ô (dòng r, cột c); tạo dòng nếu chưa có. */
    private static void text(Sheet sheet, int r, int c, String value, CellStyle style) {
        Row row = sheet.getRow(r);
        if (row == null) {
            row = sheet.createRow(r);
        }
        cell(row, c, value, style);
    }

    /** Tạo ô chữ trong một dòng đã có. */
    private static void cell(Row row, int c, String value, CellStyle style) {
        Cell cell = row.createCell(c);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    /** Ghi chữ ở cột A rồi gộp A:C (dùng cho tên sổ, kỳ kê khai). */
    private static void mergedText(Sheet sheet, int r, String value, CellStyle style) {
        text(sheet, r, 0, value, style);
        // CellRangeAddress(dòng đầu, dòng cuối, cột đầu, cột cuối) – chỉ số đều bắt đầu từ 0.
        sheet.addMergedRegion(new CellRangeAddress(r, r, 0, 2));
    }

    /** Ghi chữ ở cột B rồi gộp B:C (khối chữ ký nằm bên phải như mẫu). */
    private static void signature(Sheet sheet, int r, String value, CellStyle style) {
        text(sheet, r, 1, value, style);
        sheet.addMergedRegion(new CellRangeAddress(r, r, 1, 2));
    }

    /**
     * Tập các định dạng ô dùng trong sổ. Tạo MỘT lần cho mỗi file rồi dùng lại
     * (Excel giới hạn số kiểu định dạng trong một file, tạo mới cho từng ô sẽ bị lỗi khi sổ dài).
     *
     * "static final class" bên trong class: class phụ, chỉ dùng nội bộ ở đây.
     */
    private static final class Styles {
        final CellStyle normal, bold, boldCenter, center, italicCenter, italicCenterWrap, italicRight, title;
        final CellStyle header, headerCode, body, date, money, totalLabel, totalMoney;

        Styles(Workbook wb) {
            // Font: kiểu chữ. Times New Roman cỡ 12 giống văn bản hành chính.
            Font base = font(wb, false, false, 12);
            Font boldFont = font(wb, true, false, 12);
            Font italicFont = font(wb, false, true, 12);
            Font titleFont = font(wb, true, false, 14);

            normal = style(wb, base, HorizontalAlignment.LEFT, false);
            bold = style(wb, boldFont, HorizontalAlignment.LEFT, false);
            boldCenter = style(wb, boldFont, HorizontalAlignment.CENTER, false);
            center = style(wb, base, HorizontalAlignment.CENTER, false);
            italicCenter = style(wb, italicFont, HorizontalAlignment.CENTER, false);
            italicCenterWrap = style(wb, italicFont, HorizontalAlignment.CENTER, false);
            italicCenterWrap.setWrapText(true);
            italicCenterWrap.setVerticalAlignment(VerticalAlignment.TOP);
            italicRight = style(wb, italicFont, HorizontalAlignment.RIGHT, false);
            title = style(wb, titleFont, HorizontalAlignment.CENTER, false);

            // Các ô trong bảng có viền mảnh 4 phía.
            header = style(wb, boldFont, HorizontalAlignment.CENTER, true);
            headerCode = style(wb, italicFont, HorizontalAlignment.CENTER, true);
            body = style(wb, base, HorizontalAlignment.LEFT, true);
            date = style(wb, base, HorizontalAlignment.CENTER, true);
            // DataFormat: cách hiển thị giá trị. "dd/mm/yyyy" cho ngày; "#,##0" cho tiền (có dấu phân cách
            // hàng nghìn – Excel tự hiện dấu chấm hay phẩy theo cài đặt vùng của máy).
            DataFormat fmt = wb.createDataFormat();
            date.setDataFormat(fmt.getFormat("dd/mm/yyyy"));
            money = style(wb, base, HorizontalAlignment.RIGHT, true);
            money.setDataFormat(fmt.getFormat("#,##0"));
            totalLabel = style(wb, boldFont, HorizontalAlignment.CENTER, true);
            totalMoney = style(wb, boldFont, HorizontalAlignment.RIGHT, true);
            totalMoney.setDataFormat(fmt.getFormat("#,##0"));
        }

        private static Font font(Workbook wb, boolean bold, boolean italic, int size) {
            Font f = wb.createFont();
            f.setFontName("Times New Roman");
            f.setBold(bold);
            f.setItalic(italic);
            f.setFontHeightInPoints((short) size);   // (short): ép kiểu sang số nguyên nhỏ mà POI yêu cầu
            return f;
        }

        private static CellStyle style(Workbook wb, Font f, HorizontalAlignment align, boolean border) {
            CellStyle s = wb.createCellStyle();
            s.setFont(f);
            s.setAlignment(align);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            if (border) {
                s.setBorderTop(BorderStyle.THIN);
                s.setBorderBottom(BorderStyle.THIN);
                s.setBorderLeft(BorderStyle.THIN);
                s.setBorderRight(BorderStyle.THIN);
            }
            return s;
        }
    }
}
