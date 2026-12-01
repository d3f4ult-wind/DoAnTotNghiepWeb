package vn.edu.hust.qlbh.seller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.edu.hust.qlbh.common.ApiException;

import java.util.List;

/**
 * CONTROLLER Người bán – /api/sellers.
 *
 * Module rất nhỏ nên controller gọi thẳng repository. Thêm/sửa chỉ CHỦ (SecurityConfig).
 * Lưu ý D15: người bán gắn với tài khoản do ADMIN tạo qua /api/admin/users (tự sinh người bán);
 * API này chỉ còn dùng để XEM danh sách (frontend cũ) – không nên tạo người bán lẻ ở đây.
 * Đây là ngoại lệ có chủ đích; các module khác luôn đi Controller -> Service -> Repository.
 *
 * API: GET /api/sellers, POST /api/sellers, PUT /api/sellers/{id}
 */
@RestController
@RequestMapping("/api/sellers")
@RequiredArgsConstructor
public class SellerController {

    private final SellerRepository sellerRepository;

    /**
     * Dữ liệu gửi lên khi thêm / sửa người bán. Ví dụ: {"name":"Con gái","active":true}
     *
     * @param name   tên, bắt buộc, tối đa 50 ký tự (@Size(max = 50))
     * @param active không bắt buộc; Boolean (chữ hoa) để có thể null = "không đổi"
     */
    public record SellerRequest(@NotBlank @Size(max = 50) String name, Boolean active) {
    }

    /**
     * Dữ liệu trả về. Ví dụ: {"id":3,"name":"Con gái","active":true}
     */
    public record SellerResponse(Long id, String name, boolean active) {
        /** Đổi entity Seller -> DTO trả về. "static" để gọi được SellerResponse.from(s). */
        static SellerResponse from(Seller s) {
            return new SellerResponse(s.getId(), s.getName(), s.isActive());
        }
    }

    /**
     * Danh sách người bán còn làm (để hiện ô chọn trên màn hình bán hàng).
     */
    @GetMapping
    public List<SellerResponse> list() {
        // .stream(): biến danh sách thành "dòng" phần tử để xử lý lần lượt.
        // .map(SellerResponse::from): đổi TỪNG Seller thành SellerResponse.
        // .toList(): gom kết quả lại thành danh sách.
        return sellerRepository.findByActiveTrueOrderByIdAsc().stream().map(SellerResponse::from).toList();
    }

    /**
     * Thêm người bán.
     */
    @PostMapping
    @Transactional
    public SellerResponse create(@Valid @RequestBody SellerRequest req) {
        Seller s = new Seller();
        s.setName(req.name().trim());   // trim(): bỏ khoảng trắng thừa ở đầu và cuối
        return SellerResponse.from(sellerRepository.save(s));
    }

    /**
     * Sửa tên / ngừng hoạt động người bán.
     *
     * @param id lấy từ đường dẫn, ví dụ PUT /api/sellers/3 -> id = 3 (@PathVariable)
     * @throws ApiException NOT_FOUND
     */
    @PutMapping("/{id}")
    @Transactional
    public SellerResponse update(@PathVariable Long id, @Valid @RequestBody SellerRequest req) {
        Seller s = sellerRepository.findById(id).orElseThrow(() -> ApiException.notFound("Người bán", id));
        s.setName(req.name().trim());
        if (req.active() != null) {
            s.setActive(req.active());
        }
        // Không cần save(): s được JPA "theo dõi" trong transaction, commit thì tự UPDATE (dirty checking).
        return SellerResponse.from(s);
    }
}
