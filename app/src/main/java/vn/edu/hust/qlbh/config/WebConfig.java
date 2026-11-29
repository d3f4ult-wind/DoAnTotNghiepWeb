package vn.edu.hust.qlbh.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vn.edu.hust.qlbh.auth.OwnerPinInterceptor;

/**
 * CẤU HÌNH WEB: gắn các "interceptor" (bộ chặn chạy TRƯỚC controller) vào đường dẫn tương ứng.
 *
 * Hiện có 1 interceptor: OwnerPinInterceptor – chặn mọi API báo cáo (/api/reports/...) nếu
 * chủ cửa hàng chưa nhập PIN (cơ chế tạm D01; D15 sẽ thay bằng kiểm tra vai trò OWNER).
 */
@Configuration
// @RequiredArgsConstructor (Lombok): tự sinh constructor nhận mọi trường "final" bên dưới.
// Spring gọi constructor đó và tự truyền đối tượng OwnerPinInterceptor vào ("constructor injection").
@RequiredArgsConstructor
// implements WebMvcConfigurer: "cam kết" class này có các hàm cấu hình web mà Spring MVC sẽ gọi.
public class WebConfig implements WebMvcConfigurer {

    private final OwnerPinInterceptor ownerPinInterceptor;

    /**
     * Spring gọi hàm này lúc khởi động để biết interceptor nào áp dụng cho đường dẫn nào.
     *
     * @param registry nơi đăng ký interceptor
     */
    // @Override: báo trình biên dịch đây là hàm "ghi đè" hàm có sẵn của WebMvcConfigurer
    // (gõ sai tên hàm thì trình biên dịch báo lỗi ngay).
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // "/api/reports/**": ** nghĩa là mọi đường dẫn con, ví dụ /api/reports/revenue, /api/reports/revenue/export
        registry.addInterceptor(ownerPinInterceptor).addPathPatterns("/api/reports/**");
    }
}
