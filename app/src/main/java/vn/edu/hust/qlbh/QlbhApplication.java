package vn.edu.hust.qlbh;

// "import" = khai báo dùng class ở package khác (giống "from x import y" trong Python).
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

import java.util.TimeZone;

/**
 * ĐIỂM KHỞI ĐỘNG của toàn bộ ứng dụng (chạy hàm main bên dưới là ứng dụng chạy).
 *
 * Ứng dụng là một "Modular Monolith" (xem docs/decisions.md – D13): một chương trình duy nhất,
 * bên trong chia module theo nghiệp vụ, mỗi module là một package con:
 *   - auth      : đăng nhập, tài khoản & vai trò (ADMIN / CHỦ / NHÂN VIÊN), đổi người bằng PIN (D15)
 *   - catalog   : nhóm hàng, nhà phân phối, sản phẩm
 *   - seller    : người bán (mỗi tài khoản chủ / nhân viên gắn với một người bán – D15)
 *   - sales     : bán hàng, đơn hàng, thanh toán
 *   - inventory : nhập hàng, kiểm kê, sổ kho
 *   - report    : báo cáo
 *   - common, config : phần dùng chung, cấu hình
 *
 * Annotation (chữ bắt đầu bằng @) là "nhãn" gắn lên class/hàm để Spring biết phải làm gì với nó.
 */
// @SpringBootApplication gộp 3 việc:
//   1. Đánh dấu đây là class cấu hình gốc.
//   2. Bật "auto-configuration": Spring tự cấu hình web server, kết nối MySQL, JPA, bảo mật…
//      dựa trên các thư viện khai báo trong pom.xml và cấu hình trong application.yml.
//   3. "Component scan": tự tìm mọi class có @Service, @RestController, @Component, @Repository…
//      trong package vn.edu.hust.qlbh (và các package con) để tạo đối tượng và nối chúng với nhau.
@SpringBootApplication
// @ConfigurationPropertiesScan: tự tìm các class @ConfigurationProperties (ở đây: config/AppProperties)
// để đọc khối "app:" trong application.yml.
@ConfigurationPropertiesScan
public class QlbhApplication {

    /**
     * Hàm main – Java luôn bắt đầu chạy chương trình từ đây.
     *
     * @param args tham số dòng lệnh (ví dụ --spring.profiles.active=demo), Spring tự đọc
     */
    public static void main(String[] args) {
        // Đặt múi giờ Việt Nam cho toàn ứng dụng TRƯỚC khi Spring chạy (D22).
        // Lý do: LocalDateTime.now() / LocalDate.now() dùng múi giờ của MÁY CHỦ. Máy chủ cloud thường để UTC
        // -> đơn bán lúc 6 giờ sáng sẽ bị ghi vào NGÀY HÔM TRƯỚC, báo cáo doanh thu theo ngày bị lệch.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        // Khởi động Spring: tạo mọi đối tượng, chạy Flyway tạo bảng, bật web server ở cổng 8080.
        SpringApplication.run(QlbhApplication.class, args);
    }
}
