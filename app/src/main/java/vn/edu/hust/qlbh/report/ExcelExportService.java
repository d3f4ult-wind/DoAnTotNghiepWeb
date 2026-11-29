package vn.edu.hust.qlbh.report;

import org.springframework.stereotype.Service;
import vn.edu.hust.qlbh.common.ApiException;

import java.time.LocalDate;

/**
 * XUẤT BẢNG DOANH THU THEO KỲ RA EXCEL (F16), dùng thư viện Apache POI (đã khai báo trong pom.xml).
 * Khách đã xác nhận cần Excel (phỏng vấn câu 23); chưa cần PDF.
 *
 * TODO (giai đoạn 2):
 *  - Tạm dựng theo "Sổ doanh thu bán hàng hoá, dịch vụ" – Mẫu S1a-HKD (Thông tư 152/2025/TT-BTC) (D05):
 *    phần đầu (tên hộ kinh doanh, địa chỉ, mã số thuế, kỳ), bảng doanh thu theo ngày, dòng tổng cộng.
 *    PHẢI đối chiếu cột với file mẫu chính thức trước khi làm, rồi chỉnh theo mẫu cửa hàng đưa.
 *  - Thông tin hộ kinh doanh (tên, địa chỉ, MST) lưu ở bảng app_setting.
 *  - Trả về byte[] của file .xlsx; ReportController đã đặt sẵn header để trình duyệt tải về.
 */
@Service
public class ExcelExportService {

    /**
     * @param from ngày bắt đầu kỳ
     * @param to   ngày kết thúc kỳ
     * @return nội dung file .xlsx
     * @throws ApiException NOT_IMPLEMENTED (501) – chưa làm
     */
    public byte[] exportRevenueS1a(LocalDate from, LocalDate to) {
        throw ApiException.notImplemented("Xuất Excel mẫu S1a-HKD");
    }
}
