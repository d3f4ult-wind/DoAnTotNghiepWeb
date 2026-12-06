"""
Sinh report_latex/Chuong/Phu_luc_C.tex (Phụ lục C của báo cáo ĐATN) từ:
  - docs/review/kich-ban-xau.md  : bảng kịch bản kiểm thử bất thường (nhóm 1-5)
  - app/src/main/java/.../*Controller.java : danh sách API (đọc @RequestMapping, @GetMapping...)
Chạy từ thư mục gốc repo:  python scripts/gen_phu_luc_c.py
Quyền của từng API suy ra theo đúng thứ tự luật trong config/SecurityConfig.java – sửa SecurityConfig thì sửa hàm role() dưới đây.
"""
import re, glob, os

def tex(s):
    """Đổi một chuỗi Markdown đơn giản sang LaTeX an toàn."""
    s = s.replace('"…"', '`…\'')                      # trích dẫn lồng trong trích dẫn
    s = re.sub(r'\s*\(D\d\d\)', '', s)                 # bỏ mã quyết định nội bộ (D11...)
    s = re.sub(r'\(xem (\d\.\d+)\)', r'(xem kịch bản \1)', s)
    s = s.replace('\\', '\\textbackslash{}')
    for a, b in [('&', '\\&'), ('%', '\\%'), ('$', '\\$'), ('#', '\\#'), ('_', '\\_'),
                 ('{', '\\{'), ('}', '\\}'), ('~', '\\textasciitilde{}'), ('^', '\\textasciicircum{}')]:
        s = s.replace(a, b)
    s = s.replace('\\textbackslash\\{\\}', '\\textbackslash{}')
    s = re.sub(r'`([^`\']*)`', r'\\texttt{\1}', s)
    s = re.sub(r'\*\*([^*]*)\*\*', r'\\textbf{\1}', s)
    for a, b in [('→', '$\\rightarrow$'), ('≤', '$\\le$'), ('≥', '$\\ge$'), ('±', '$\\pm$'), ('×', '$\\times$'), ('–', '--')]:
        s = s.replace(a, b)
    s = re.sub(r'"([^"]*)"', r"``\1''", s)
    return s

def role(method, path):
    if path.startswith('/api/admin/'): return 'ADMIN'
    if path.startswith('/api/reports'): return 'CHỦ'
    if method == 'POST' and re.match(r'^/api/orders/[^/]+/cancel$', path): return 'CHỦ'
    if method == 'POST' and path == '/api/inventory/adjustments': return 'CHỦ'
    if path.startswith(('/api/me', '/api/session', '/api/csrf')): return 'Đã đăng nhập'
    if method in ('POST', 'PUT', 'DELETE') and re.match(r'^/api/(categories|suppliers|products|sellers)', path): return 'CHỦ'
    return 'CHỦ, NV'

# ---- Bước 1: đọc kịch bản ----
groups, cur = [], None
for l in open('docs/review/kich-ban-xau.md', encoding='utf-8').read().splitlines():
    m = re.match(r'^## ([1-5])\. (.*)', l)
    if m:
        cur = [m.group(2), []]; groups.append(cur); continue
    if l.startswith('## 6'):
        cur = None
    m = re.match(r'^\| ([1-5]\.\d+) \|(.*)\|\s*$', l)
    if m and cur:
        kb, _truoc, kq, muc = [c.strip() for c in m.group(2).split('|')][:4]
        muc = {'🔴': 'Cao', '🟠': 'TB', '🟡': 'Thấp'}.get(muc, '--')
        cur[1].append((m.group(1), kb, kq, muc))
total = sum(len(g[1]) for g in groups)

# ---- Bước 2: đọc API ----
apis = []
for f in sorted(glob.glob('app/src/main/java/vn/edu/hust/qlbh/**/*Controller.java', recursive=True)):
    src = open(f, encoding='utf-8').read()
    base = re.search(r'^@RequestMapping\("([^"]*)"\)', src, re.M)
    base = base.group(1) if base else ''
    for m in re.finditer(r'@(Get|Post|Put|Patch|Delete)Mapping(?:\("([^"]*)"\))?', src):
        meth = m.group(1).upper(); p = base + (m.group(2) or '')
        apis.append((os.path.basename(f)[:-5], meth, p, role(meth, p)))

HEAD = r"""\documentclass[../DoAn.tex]{subfiles}
\begin{document}
% =====================================================================
% PHỤ LỤC C – CHI TIẾT KIỂM THỬ VÀ DANH SÁCH API
% FILE NÀY ĐƯỢC SINH TỰ ĐỘNG bởi scripts/gen_phu_luc_c.py từ docs/review/kich-ban-xau.md
% và các *Controller.java. Sửa nguồn rồi chạy lại script, đừng sửa tay.
% =====================================================================

\section{Danh sách kịch bản kiểm thử các trường hợp bất thường}
Bảng \ref{table:kich_ban_xau} liệt kê __TOTAL__ kịch bản kiểm thử hệ thống do sinh viên và người kiểm thử xây dựng trong đợt rà soát các trường hợp bất thường, chia thành năm nhóm. Cột kết quả mong đợi là hành vi của hệ thống sau khi đã sửa lỗi; cột mức cho biết mức độ nghiêm trọng nếu hệ thống xử lý sai: Cao là sai dữ liệu tiền hoặc kho, TB là người dùng bị kẹt hoặc nhận thông báo khó hiểu, Thấp là ảnh hưởng trải nghiệm.

\begin{longtable}{|p{0.9cm}|p{5.4cm}|p{7.1cm}|p{0.9cm}|}
\caption{Kịch bản kiểm thử các trường hợp bất thường}\label{table:kich_ban_xau}\\ \hline
\textbf{Mã} & \textbf{Kịch bản} & \textbf{Kết quả mong đợi} & \textbf{Mức} \\ \hline
\endfirsthead
\hline \textbf{Mã} & \textbf{Kịch bản} & \textbf{Kết quả mong đợi} & \textbf{Mức} \\ \hline
\endhead
"""
MID = r"""\end{longtable}

\section{Kết quả kiểm thử đơn vị}
Bảng \ref{table:unit_test} tổng hợp kết quả chạy bộ kiểm thử đơn vị bằng lệnh \texttt{mvnw test} ngày 05/12/2026.
% TODO(SV): nếu thêm test mới, cập nhật bảng này theo kết quả mvnw test.

\begin{table}[H]
\centering
\small
\begin{tabular}{|p{5.2cm}|p{6.6cm}|p{1.2cm}|p{1.2cm}|}
\hline
\textbf{Lớp kiểm thử} & \textbf{Nội dung} & \textbf{Số ca} & \textbf{Đạt} \\ \hline
AccountServiceTest & Quy tắc tạo, sửa, khóa tài khoản & 5 & 5 \\ \hline
UserSwitchServiceTest & Đổi người bằng PIN, khóa sau 5 lần sai & 4 & 4 \\ \hline
CatalogRulesTest & Ẩn nhóm hàng, nhà phân phối, trùng mã, khôi phục & 5 & 5 \\ \hline
FieldLabelsTest & Đổi tên trường sang tiếng Việt & 1 & 1 \\ \hline
ExcelExportServiceTest & Sổ doanh thu mẫu S1a-HKD & 3 & 3 \\ \hline
ReportServiceTest & Doanh thu, bán chạy, bán chậm, lợi nhuận gộp & 10 & 10 \\ \hline
PaymentRulesTest & Thu nợ, quyền giảm số đã trả, khoảng ngày tra cứu & 4 & 4 \\ \hline
SalesOrderPaymentTest & Suy ra trạng thái thanh toán & 3 & 3 \\ \hline
\textbf{Tổng} & & \textbf{35} & \textbf{35} \\ \hline
\end{tabular}
\caption{Kết quả kiểm thử đơn vị}
\label{table:unit_test}
\end{table}

\section{Danh sách API}
Bảng \ref{table:api} liệt kê __NAPI__ điểm truy cập API của hệ thống cùng vai trò được phép gọi. Đặc tả dữ liệu vào ra chi tiết của từng API được trình bày trong tài liệu hướng dẫn giao diện của dự án. Ngoài ra, Spring Security cung cấp hai địa chỉ \texttt{POST /login} và \texttt{POST /logout} cho đăng nhập và đăng xuất.

\begin{longtable}{|p{3.6cm}|p{1.5cm}|p{6.6cm}|p{2.2cm}|}
\caption{Danh sách API}\label{table:api}\\ \hline
\textbf{Controller} & \textbf{Phương thức} & \textbf{Đường dẫn} & \textbf{Quyền} \\ \hline
\endfirsthead
\hline \textbf{Controller} & \textbf{Phương thức} & \textbf{Đường dẫn} & \textbf{Quyền} \\ \hline
\endhead
"""
out = [HEAD.replace('__TOTAL__', str(total))]
for name, rows in groups:
    out.append(r"\multicolumn{4}{|l|}{\textbf{" + tex(name) + r"}} \\ \hline" + "\n")
    for code, kb, kq, muc in rows:
        out.append(f"{code} & {tex(kb)} & {tex(kq)} & {muc} \\\\ \\hline\n")
out.append(MID.replace('__NAPI__', str(len(apis))))
for c, m, p, r in apis:
    out.append(f"{c} & {m} & \\texttt{{{tex(p)}}} & {r} \\\\ \\hline\n")
out.append("\\end{longtable}\n\n\\end{document}\n")
open('report_latex/Chuong/Phu_luc_C.tex', 'w', encoding='utf-8').write(''.join(out))
print('kịch bản:', total, '– API:', len(apis))
