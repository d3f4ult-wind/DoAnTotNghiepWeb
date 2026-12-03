# Yêu cầu hệ thống

Nguồn: bản tổng hợp phỏng vấn khách hàng + phiếu giao nhiệm vụ ĐATN + trao đổi với SV.
Ký hiệu nguồn: **KH** = khách hàng xác nhận · **PGNV** = đã cam kết trong phiếu giao nhiệm vụ · **SV** = sinh viên đề xuất (chưa được KH xác nhận) · **?** = chưa rõ, cần hỏi lại.

## 1. Hiện trạng (as-is)
- 3 người bán (bố, mẹ, con gái), dùng chung 1 PC tại quán; ai cũng đi giao hàng.
- Ghi sổ tay, mỗi nhóm hàng một quyển (tên, loại, giá bán); tra cứu chậm, dễ nhầm.
- Không theo dõi tồn kho → khách chờ rồi mới biết hết hàng (tình huống thực tế KH cung cấp).
- Tính tiền và nhớ giá thủ công, bất tiện.
- Không tổng hợp doanh thu/chi phí/lợi nhuận định kỳ.
- Từng dùng Sapo, bỏ vì phức tạp, chỉ 1/3 người dùng được.
- Thanh toán: tiền mặt, chuyển khoản. Có đặt cọc và nợ.

## 2. Yêu cầu chức năng

| ID | Yêu cầu | Nguồn | Giai đoạn |
|---|---|---|---|
| F01 | Đăng nhập, giữ phiên trên máy bán hàng; mỗi người 1 tài khoản; vai trò ADMIN / CHỦ / NHÂN VIÊN (D15) | PGNV + SV | 1 ✅ backend 01/12 |
| F02 | Đổi người bán nhanh trên máy chung bằng PIN 4 số; chỉ vai trò CHỦ xem doanh thu/lợi nhuận (D15) | SV (giải quyết yêu cầu bảo mật của KH + ràng buộc 1 PC chung) | 1 ✅ backend 01/12 |
| F02b | ADMIN tạo / khoá tài khoản, đặt lại mật khẩu, PIN; không truy cập nghiệp vụ | SV (gợi ý đồng nghiệp) | 1 ✅ backend 01/12 |
| F03 | Quản lý nhóm hàng | KH | 1 |
| F04 | Quản lý sản phẩm: tên, nhóm, đơn vị tính, giá bán, giá nhập, nhà phân phối, tồn, ngưỡng sắp hết | KH (giá nhập, NPP, tồn) + SV (đơn vị, ngưỡng) | 1 |
| F05 | Quản lý nhà phân phối | KH | 1 |
| F06 | Tìm nhanh sản phẩm, hiển thị còn/hết hàng | KH (tình huống hết hàng) | 1 |
| F07 | Lập đơn (nháp): nhiều món, thấy tồn khi thêm món, tự tính tổng, giảm giá/sửa giá, ghi chú; **xác nhận đơn** kèm thanh toán (tiền mặt/CK, số tiền trả → trả đủ / đặt cọc / nợ); **huỷ đơn nháp**; người bán tự ghi theo người đăng nhập (D18) | PGNV + KH (giảm giá khách quen, nợ/cọc) + SV (luồng nháp/xác nhận) | 1 |
| F08 | Lưu đơn → trừ kho trong 1 transaction; cảnh báo vượt tồn | PGNV | 1 |
| F09 | Nhập hàng: cộng tồn, cập nhật giá nhập | PGNV | 1 |
| F10 | Lịch sử đơn: lọc theo ngày, người bán, đơn còn nợ; **thu nợ / thu tiền còn lại**; CHỦ huỷ đơn đã hoàn thành (hoàn kho) | PGNV + KH (nợ/cọc) | 1 |
| F11 | Doanh thu theo ngày/tuần/tháng | KH | 1 |
| F12 | Cảnh báo hàng sắp hết / hết hàng (không có cảnh báo “hàng đầy” – D17) | KH | 1 |
| F13 | Hàng bán chạy (theo số lượng hoặc doanh thu) | KH | 2 ✅ backend 01/12 |
| F14 | Hàng bán chậm (mặc định: không bán trong 30 ngày) | KH (tiêu chí 30 ngày: SV đề xuất, SV đã đồng ý) | 2 ✅ backend 01/12 |
| F15 | Lợi nhuận gộp | PGNV / SV — giới thiệu với KH, bỏ nếu KH không cần | 2 ✅ backend 01/12 |
| F16 | Xuất bảng doanh thu theo kỳ ra Excel (tạm theo mẫu S1a-HKD, TT 152/2025) | KH (Excel) + SV (chọn mẫu S1a-HKD, ghi theo ngày – D20) | 2 ✅ 03/12 |
| F17 | Kiểm kê, điều chỉnh tồn | PGNV | 2 ✅ |
| F18 | Tra đơn theo sản phẩm (lọc lịch sử đơn theo sản phẩm – D21) | PGNV | 2 ✅ 03/12 |
| F19 | Nhập danh sách sản phẩm từ file Excel (nhập liệu ban đầu) | SV (ý từ Use Case tham khảo) | 2 ⏸ tạm hoãn (03/12) |

## 3. Yêu cầu phi chức năng
| ID | Yêu cầu | Nguồn |
|---|---|---|
| N01 | Đơn giản, dễ dùng cho người lớn tuổi; chữ to, ít bước | KH |
| N02 | Bảo mật doanh thu và dữ liệu kinh doanh | KH |
| N03 | Dùng được trên điện thoại (cả 3 người đi giao hàng) | KH + GVHD |
| N04 | Chạy trên cloud, HTTPS | SV (cần thuyết phục KH) |
| N05 | Backup tự động hằng đêm, có bản sao trên PC quán, khôi phục được | SV |
| N06 | Dữ liệu demo tách riêng, xoá được khi triển khai | SV |

## 4. Quyết định mặc định (SV chọn, ghi rõ trong báo cáo)
- Mỗi sản phẩm 1 đơn vị tính cố định, không quy đổi (**?** cần hỏi quán cách bán gạch).
- Biến thể (khác màu / kích thước / công suất) = sản phẩm riêng, không làm bảng biến thể (D16).
- Vai trò CHỦ = bố, mẹ, chị con gái; NHÂN VIÊN = người ngoài nếu thuê sau này (D15, **?** xác nhận với quán khi demo).
- Nợ/cọc: ghi chú + trạng thái + số tiền đã trả; không làm sổ công nợ đầy đủ.
- Ngưỡng sắp hết đặt riêng từng sản phẩm.

## 5. Chưa xác nhận / không làm (trừ khi KH yêu cầu)
- Số sê-ri, bảo hành · Xuất PDF · Doanh thu theo người bán / nhóm hàng · Đồng bộ offline 2 chiều.
- Biến thể sản phẩm (D16) · Cảnh báo hàng đầy (D17 – bỏ hẳn) · Đăng ký tài khoản / OTP SMS (D15 – ADMIN tạo tài khoản) · Lưu đơn nháp vào CSDL (D18 – nháp chỉ trên màn hình).
- Test case ngoài tình huống hết hàng: SV đề xuất, kiểm chứng khi dùng thử tại quán.
