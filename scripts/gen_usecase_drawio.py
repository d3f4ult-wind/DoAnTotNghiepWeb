"""
SINH FILE docs/diagram/usecase.drawio – 6 trang biểu đồ Use Case (draw.io gốc).

Phong cách theo bản vẽ tay của SV (docs/design/usecase.drawio): tác nhân hình người que, use case hình elip,
khung hệ thống (swimlane), nhóm chức năng (package SysML); đã áp dụng toàn bộ docs/design/FixUseCase.md.

Cách dùng:  python scripts/gen_usecase_drawio.py docs/diagram/usecase.drawio
Muốn sửa biểu đồ: sửa phần "TRANG ..." bên dưới (tên use case, toạ độ, quan hệ) rồi chạy lại lệnh trên.
  - p.uc(khoá, nhãn, x, y[, rộng, cao])  : thêm use case (toạ độ tính trong khung hệ thống)
  - p.actor(khoá, nhãn, x, y)              : thêm tác nhân (toạ độ trên trang)
  - p.assoc(tác_nhân, uc1, uc2...)         : đường liền tác nhân – use case
  - p.inc(gốc, được_gọi)  /  p.ext(mở_rộng, gốc) : <<include>> / <<extend>>
  - p.gen(con, cha[, điểm_gấp])            : tổng quát hoá (tam giác rỗng chỉ vào "cha")
Có thể sửa trực tiếp trong draw.io thay vì chạy lại script – khi đó coi file .drawio là bản chính.
"""
import html, sys
from xml.sax.saxutils import quoteattr

W, H = 180, 56                  # kích thước elip use case mặc định
L, M, R = 30, 310, 590          # x của 3 cột use case (tính trong khung hệ thống)
BW = 800                        # chiều rộng khung hệ thống
BX, BY = 480, 80                # góc trái trên khung hệ thống trên trang
GAP = 330                       # khoảng cách tác nhân -> khung

ST_BOUND = "swimlane;whiteSpace=wrap;html=1;startSize=34;fontStyle=1;fontSize=16;"
ST_PKG = "shape=mxgraph.sysml.package;html=1;overflow=fill;whiteSpace=wrap;labelX={lx};"
ST_UC = "ellipse;whiteSpace=wrap;html=1;fontSize=12;fillColor=#ffffff;"
ST_ACT = "shape=umlActor;verticalLabelPosition=bottom;verticalAlign=top;html=1;outlineConnect=0;fontStyle=1;fontSize=13;"
ST_ASSOC = "endArrow=none;html=1;rounded=0;"
ST_DEP = ("html=1;verticalAlign=bottom;labelBackgroundColor=#ffffff;endArrow=open;endFill=0;endSize=10;dashed=1;"
          "rounded=0;fontSize=11;")
ST_GEN = "endArrow=block;endFill=0;endSize=16;html=1;rounded=0;"


class Page:
    def __init__(self, name, bh):
        self.name, self.bw, self.bh = name, BW, bh
        self.cells, self.ids, self.pos, self.n = [], {}, {}, 0
        self.bound = self._id()
        self._v(self.bound, name, ST_BOUND, "1", BX, BY, BW, bh)

    def _id(self):
        self.n += 1
        return f"c{self.n}"

    def _v(self, i, value, style, parent, x, y, w, h):
        self.cells.append(f'<mxCell id="{i}" value={quoteattr(value)} style="{style}" vertex="1" parent="{parent}">'
                          f'<mxGeometry x="{x}" y="{y}" width="{w}" height="{h}" as="geometry"/></mxCell>')

    def pkg(self, title, x, y, w, h):
        v = f'<p style="margin:0px;margin-top:4px;margin-left:10px;text-align:left;"><b>{html.escape(title)}</b></p>'
        lx = min(w - 20, int(len(title) * 7.6) + 40)
        self._v(self._id(), v, ST_PKG.format(lx=lx), self.bound, x, y, w, h)

    def uc(self, key, label, x, y, w=W, h=H):
        i = self._id(); self.ids[key] = i
        self._v(i, label, ST_UC, self.bound, x, y, w, h)

    def actor(self, key, label, x, y):
        """x, y: toạ độ trên trang (tuyệt đối)."""
        i = self._id(); self.ids[key] = i; self.pos[key] = (x, y)
        self._v(i, label, ST_ACT, "1", x, y, 34, 64)

    def left(self, dy=0):
        return BX - GAP + dy

    def right(self, dx=0):
        return BX + BW + GAP - 34 + dx

    def _e(self, s, t, style, value="", parent="1", points=None):
        pts = ""
        if points:
            pts = '<Array as="points">' + "".join(f'<mxPoint x="{a}" y="{b}"/>' for a, b in points) + '</Array>'
        self.cells.append(f'<mxCell id="{self._id()}" value={quoteattr(value)} style="{style}" edge="1" '
                          f'parent="{parent}" source="{self.ids[s]}" target="{self.ids[t]}">'
                          f'<mxGeometry relative="1" as="geometry">{pts}</mxGeometry></mxCell>')

    def assoc(self, actor, *ucs):
        for u in ucs:
            self._e(actor, u, ST_ASSOC)

    def inc(self, base, target):
        self._e(base, target, ST_DEP, "&lt;&lt;include&gt;&gt;", self.bound)

    def ext(self, extension, base):
        self._e(extension, base, ST_DEP, "&lt;&lt;extend&gt;&gt;", self.bound)

    def gen(self, child, parent, points=None):
        """Tổng quát hoá: child kế thừa parent (mũi tên tam giác rỗng chỉ vào parent)."""
        style = ST_GEN + ("edgeStyle=orthogonalEdgeStyle;" if points else "")
        self._e(child, parent, style, "", "1", points)

    def xml(self, pid):
        return (f'<diagram id="{pid}" name={quoteattr(self.name)}><mxGraphModel dx="1600" dy="1000" grid="1" '
                f'gridSize="10" guides="1" tooltips="1" connect="1" arrows="1" fold="1" page="1" pageScale="1" '
                f'pageWidth="{BX + BW + GAP + 120}" pageHeight="{BY + self.bh + 160}" math="0" shadow="0"><root>'
                f'<mxCell id="0"/><mxCell id="1" parent="0"/>{"".join(self.cells)}</root></mxGraphModel></diagram>')


def below(p):
    return BY + p.bh + 50


pages = []

# ============================================================ 0. TỔNG QUÁT
p = Page("Hệ thống quản lý bán hàng và tồn kho", 1065)
p.pkg("Tài khoản và đăng nhập", 15, 50, 770, 270)
p.uc("TK1", "Đăng nhập / Đăng xuất", L, 90)
p.uc("TK3", "Đổi mật khẩu / PIN của mình", L, 165)
p.uc("TK2", "Đổi người nhanh bằng PIN", L, 240)
p.uc("TK4", "Quản lý tài khoản", R, 90)
p.pkg("Sản phẩm và danh mục", 15, 335, 770, 115)
p.uc("SP1", "Xem, tìm kiếm sản phẩm", L, 375)
p.uc("SP2", "Quản lý sản phẩm, nhóm hàng, nhà phân phối", R - 90, 372, 200, 62)
p.pkg("Kho hàng", 15, 465, 770, 185)
p.uc("K1", "Tạo phiếu nhập", L, 505)
p.uc("K2", "Xem tồn kho, sổ kho, cảnh báo sắp hết", L, 580, 190, 60)
p.uc("K4", "Kiểm kê, điều chỉnh tồn", R, 540)
p.pkg("Bán hàng", 15, 665, 770, 185)
p.uc("B1", "Lập và xác nhận đơn (kèm thanh toán)", L, 705, 190, 60)
p.uc("B2", "Tra cứu đơn, thu nợ", L, 780)
p.uc("B4", "Huỷ đơn đã hoàn thành", R, 740)
p.pkg("Báo cáo", 15, 865, 770, 185)
p.uc("R1", "Xem doanh thu, lợi nhuận gộp", R, 905)
p.uc("R2", "Xem hàng bán chạy / bán chậm", R, 980)
p.uc("R3", "Xuất sổ doanh thu Excel (mẫu S1a-HKD)", M - 40, 902, 200, 60)
p.actor("ND", "Người dùng", p.left(), BY + 100)
p.actor("NV", "Nhân viên", p.left(), BY + 510)
p.actor("AD", "Quản trị viên", p.right(), BY + 85)
p.actor("CHU", "Chủ cửa hàng", p.right(), BY + 650)
p.assoc("ND", "TK1", "TK3")
p.assoc("NV", "TK2", "SP1", "K1", "K2", "B1", "B2")
p.assoc("AD", "TK4")
p.assoc("CHU", "SP2", "K4", "B4", "R1", "R2")
p.ext("R3", "R1")
p.gen("NV", "ND")
p.gen("AD", "ND", [(p.pos["AD"][0] + 17, BY - 40), (p.pos["ND"][0] + 17, BY - 40)])
p.gen("CHU", "NV", [(p.pos["CHU"][0] + 17, below(p)), (p.pos["NV"][0] + 17, below(p))])
pages.append(p)

# ============================================================ 1. TÀI KHOẢN
p = Page("Phân hệ Tài khoản và đăng nhập", 700)
p.pkg("Đăng nhập và phiên làm việc", 15, 50, 770, 320)
p.uc("DN", "Đăng nhập", L, 90)
p.uc("DX", "Đăng xuất", L, 160)
p.uc("DMK", "Đổi mật khẩu / PIN của mình", L, 230)
p.uc("DOI", "Đổi người nhanh bằng PIN", L, 300)
p.uc("XT", "Xác thực người dùng", R, 75)
p.uc("GN", "Ghi nhớ đăng nhập 30 ngày", M, 145)
p.uc("KTPIN", "Kiểm tra PIN", R, 300)
p.uc("KHOAPIN", "Khoá đổi người 5 phút khi sai PIN 5 lần", R, 195, 190, 62)
p.pkg("Quản lý tài khoản", 15, 385, 770, 300)
p.uc("QL", "Quản lý tài khoản (xem danh sách)", L, 505)
p.uc("TAO", "Tạo tài khoản, chọn vai trò", M, 420)
p.uc("SUA", "Sửa tên hiển thị / vai trò", M, 485)
p.uc("KHOA", "Khoá / mở khoá tài khoản", M, 550)
p.uc("RS", "Đặt lại mật khẩu / PIN", M, 615)
p.uc("TNB", "Tạo người bán cùng tên", R, 420)
p.actor("ND", "Người dùng", p.left(), BY + 130)
p.actor("NV", "Nhân viên", p.left(-110), BY + 300)
p.actor("AD", "Quản trị viên", p.left(90), BY + 470)
p.assoc("ND", "DN", "DX", "DMK")
p.assoc("NV", "DOI")
p.assoc("AD", "QL")
p.gen("NV", "ND")
p.gen("AD", "ND")
p.inc("DN", "XT")
p.ext("GN", "DN")
p.inc("DOI", "KTPIN")
p.ext("KHOAPIN", "KTPIN")
for k in ("TAO", "SUA", "KHOA", "RS"):
    p.ext(k, "QL")
p.inc("TAO", "TNB")
pages.append(p)

# ============================================================ 2. SẢN PHẨM
p = Page("Phân hệ Sản phẩm và danh mục", 710)
p.pkg("Tra cứu sản phẩm", 15, 50, 535, 210)
p.uc("XDS", "Xem danh sách sản phẩm (kèm tồn kho, còn / sắp hết / hết)", L, 85, 200, 66)
p.uc("CT", "Xem chi tiết sản phẩm", L, 180)
p.uc("TK", "Tìm kiếm theo tên, mã", M, 75)
p.uc("LOC", "Lọc theo nhóm hàng", M, 160)
p.pkg("Quản lý danh mục (chỉ Chủ cửa hàng)", 220, 275, 565, 420)
p.uc("THEM", "Thêm sản phẩm", R, 320)
p.uc("CN", "Cập nhật sản phẩm", R, 410)
p.uc("NGUNG", "Ngừng kinh doanh sản phẩm", R, 485)
p.uc("NH", "Quản lý nhóm hàng (thêm, sửa, ngừng dùng)", R - 10, 555, 190, 56)
p.uc("NPP", "Quản lý nhà phân phối (thêm, sửa, ngừng hợp tác)", R - 10, 625, 190, 56)
p.uc("EXCEL", "Nhập sản phẩm từ Excel (giai đoạn 2 – tạm hoãn)", M - 60, 305, 200, 66)
p.uc("KTTT", "Kiểm tra thông tin sản phẩm", M - 50, 420)
p.actor("NV", "Nhân viên", p.left(), BY + 110)
p.actor("CHU", "Chủ cửa hàng", p.right(), BY + 470)
p.assoc("NV", "XDS", "CT")
p.assoc("CHU", "THEM", "CN", "NGUNG", "NH", "NPP")
p.ext("TK", "XDS")
p.ext("LOC", "XDS")
p.inc("THEM", "KTTT")
p.inc("CN", "KTTT")
p.ext("EXCEL", "THEM")
p.gen("CHU", "NV", [(p.pos["CHU"][0] + 17, below(p)), (p.pos["NV"][0] + 17, below(p))])
pages.append(p)

# ============================================================ 3. KHO
p = Page("Phân hệ Kho hàng", 660)
p.pkg("Nhập hàng", 15, 50, 535, 190)
p.uc("PN", "Tạo phiếu nhập", L, 90)
p.uc("LSPN", "Xem lịch sử nhập hàng", L, 165)
p.uc("GIA", "Cập nhật giá nhập", M, 90)
p.pkg("Theo dõi tồn kho", 15, 255, 535, 190)
p.uc("XTON", "Xem tồn kho", L, 295)
p.uc("SK", "Xem lịch sử biến động kho (sổ kho)", L, 370)
p.uc("CB", "Cảnh báo sắp hết / hết hàng", M, 295)
p.uc("TON", "Cập nhật tồn kho và ghi sổ kho", R, 380, 190, 60)
p.pkg("Kiểm kê (chỉ Chủ cửa hàng)", 250, 460, 535, 185)
p.uc("DC", "Điều chỉnh tồn theo số đếm thực tế", M, 495, 190, 60)
p.uc("KK", "Kiểm kê", R, 495)
p.uc("NGUONG", "Đặt ngưỡng sắp hết", R, 570)
p.actor("NV", "Nhân viên", p.left(), BY + 200)
p.actor("CHU", "Chủ cửa hàng", p.right(), BY + 500)
p.assoc("NV", "PN", "LSPN", "XTON", "SK")
p.assoc("CHU", "KK", "NGUONG")
p.inc("PN", "GIA")
p.inc("PN", "TON")
p.inc("KK", "DC")
p.inc("DC", "TON")
p.ext("CB", "XTON")
p.gen("CHU", "NV", [(p.pos["CHU"][0] + 17, below(p)), (p.pos["NV"][0] + 17, below(p))])
pages.append(p)

# ============================================================ 4. BÁN HÀNG
p = Page("Phân hệ Bán hàng", 960)
p.pkg("Lập đơn (đơn nháp – chỉ nằm trên màn hình)", 15, 50, 770, 330)
p.uc("LAP", "Lập đơn nháp", L, 185)
p.uc("THEM", "Thêm sản phẩm vào đơn", M, 85)
p.uc("SUA", "Sửa số lượng / xoá sản phẩm", M, 160)
p.uc("TTK", "Nhập thông tin khách, ghi chú", M, 235)
p.uc("HUYNHAP", "Huỷ đơn nháp", M, 305)
p.uc("XTON", "Xem tồn kho khi thêm", R, 85)
p.uc("TINH", "Tính tổng tiền", R, 160)
p.uc("GIAM", "Giảm giá / sửa giá bán", R, 235)
p.pkg("Xác nhận đơn (một giao dịch CSDL)", 15, 395, 770, 290)
p.uc("XN", "Xác nhận đơn (người bán = người đang dùng)", L, 470, 200, 66)
p.uc("THIEU", "Cảnh báo không đủ hàng: sửa đơn hoặc vẫn bán", L, 590, 200, 66)
p.uc("KT", "Kiểm tra tồn kho", R, 430)
p.uc("TT", "Thanh toán: tiền mặt / chuyển khoản, trả đủ / đặt cọc / nợ", R - 20, 510, 210, 70)
p.uc("TRU", "Trừ tồn kho", R, 605)
p.pkg("Tra cứu đơn và thu nợ", 15, 700, 770, 245)
p.uc("DS", "Xem lịch sử đơn", L, 740)
p.uc("CT", "Xem chi tiết đơn", L, 820)
p.uc("LOC", "Lọc theo ngày, người bán, đơn còn nợ, sản phẩm", M, 730, 200, 66)
p.uc("THUNO", "Thu nợ / thu tiền còn lại", M, 820)
p.uc("HUY", "Huỷ đơn đã hoàn thành", R, 870)
p.uc("HOAN", "Hoàn tồn kho", M, 885)
p.actor("NV", "Nhân viên", p.left(), BY + 450)
p.actor("CHU", "Chủ cửa hàng", p.right(), BY + 840)
p.assoc("NV", "LAP", "XN", "DS", "CT")
p.assoc("CHU", "HUY")
p.inc("LAP", "THEM")
for k in ("SUA", "TTK", "HUYNHAP"):
    p.ext(k, "LAP")
p.inc("THEM", "XTON")
p.inc("THEM", "TINH")
p.inc("SUA", "TINH")
p.ext("GIAM", "SUA")
p.inc("XN", "KT")
p.inc("XN", "TT")
p.inc("XN", "TRU")
p.ext("THIEU", "XN")
p.ext("LOC", "DS")
p.ext("THUNO", "CT")
p.inc("HUY", "HOAN")
p.gen("CHU", "NV", [(p.pos["CHU"][0] + 17, below(p)), (p.pos["NV"][0] + 17, below(p))])
pages.append(p)

# ============================================================ 5. BÁO CÁO
p = Page("Phân hệ Báo cáo", 440)
p.pkg("Báo cáo kinh doanh (chỉ Chủ cửa hàng)", 15, 50, 770, 375)
p.uc("DT", "Xem doanh thu theo ngày / tuần / tháng", L, 90, 200, 60)
p.uc("BCH", "Xem hàng bán chạy (theo số lượng / doanh thu)", L, 170, 200, 66)
p.uc("BCM", "Xem hàng bán chậm (mặc định 30 ngày)", L, 255, 200, 60)
p.uc("LN", "Xem lợi nhuận gộp (mở rộng – SV đề xuất)", L, 340, 200, 60)
p.uc("KY", "Chọn kỳ báo cáo", M + 20, 215)
p.uc("XL", "Xuất sổ doanh thu Excel (mẫu S1a-HKD)", R - 10, 90, 200, 60)
p.actor("CHU", "Chủ cửa hàng", p.left(), BY + 210)
p.assoc("CHU", "DT", "BCH", "BCM", "LN")
p.inc("DT", "KY")
p.inc("BCH", "KY")
p.inc("LN", "KY")
p.ext("XL", "DT")
pages.append(p)

if __name__ == "__main__":
    out = ('<mxfile host="app.diagrams.net" pages="6">'
           + "".join(pg.xml(f"uc{i}") for i, pg in enumerate(pages)) + "</mxfile>")
    open(sys.argv[1], "w", encoding="utf-8").write(out)
    print("ok", len(out))
