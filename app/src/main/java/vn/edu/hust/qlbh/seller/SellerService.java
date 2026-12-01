package vn.edu.hust.qlbh.seller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.hust.qlbh.common.ApiException;

/**
 * "API NỘI BỘ" của module người bán (D13) – cho module tài khoản (auth/AdminUserService) gọi.
 *
 * Từ D15: mỗi tài khoản OWNER / STAFF gắn với đúng một "người bán" (bảng seller).
 * Khi ADMIN tạo / sửa / khoá tài khoản thì người bán tương ứng được tạo / đổi tên / ngừng theo,
 * để đơn hàng luôn ghi đúng tên người bán.
 */
@Service
@RequiredArgsConstructor
public class SellerService {

    private final SellerRepository sellerRepository;

    /**
     * Tạo người bán mới.
     *
     * Ví dụ: createSeller("Nhân viên B") -> id mới, ví dụ 5.
     *
     * @return id người bán vừa tạo
     * @throws ApiException SELLER_NAME_TAKEN (400) – đã có người bán trùng tên
     */
    @Transactional
    public Long createSeller(String name) {
        if (sellerRepository.existsByName(name)) {
            throw ApiException.badRequest("SELLER_NAME_TAKEN", "Đã có người bán tên \"" + name + "\"");
        }
        Seller s = new Seller();
        s.setName(name);
        return sellerRepository.save(s).getId();
    }

    /**
     * Đổi tên và / hoặc trạng thái hoạt động của người bán.
     *
     * @param name   tên mới; null = giữ nguyên
     * @param active trạng thái mới; null = giữ nguyên
     * @throws ApiException NOT_FOUND
     */
    @Transactional
    public void updateSeller(Long id, String name, Boolean active) {
        Seller s = sellerRepository.findById(id).orElseThrow(() -> ApiException.notFound("Người bán", id));
        if (name != null) {
            s.setName(name);
        }
        if (active != null) {
            s.setActive(active);
        }
        // Không cần save(): dirty checking (JPA tự UPDATE khi commit).
    }
}
