"""
SINH DỮ LIỆU ĐƠN BÁN MẪU cho chế độ demo -> app/src/main/resources/db/demo/V901__demo_orders.sql

Mục đích: khi demo cho GVHD / khách, màn hình báo cáo doanh thu, lịch sử đơn, đơn còn nợ,
sổ kho... có sẵn số liệu của khoảng 60 ngày gần nhất.

Cách chạy (cần Python 3, chạy từ thư mục gốc dự án):
    python scripts/gen_demo_orders.py > app/src/main/resources/db/demo/V901__demo_orders.sql

Nguyên tắc:
  - Đọc danh sách sản phẩm (mã, giá bán, giá nhập, tồn đầu) từ file V900__demo_data.sql
    -> không phải khai báo lại.
  - Ngày đơn tính TƯƠNG ĐỐI theo ngày chạy (CURDATE() - INTERVAL n DAY)
    -> lúc nào demo cũng là "60 ngày gần nhất".
  - Tồn kho được trừ đúng như khi bán thật: mỗi món đều có dòng sổ kho SALE, không bao giờ âm.
  - Một số sản phẩm KHÔNG bán lần nào -> demo được "hàng bán chậm" (giai đoạn 2).
  - Có đơn đặt cọc / nợ / chuyển khoản / có giảm giá / 2 đơn đã huỷ (hoàn kho).
  - random.seed cố định -> chạy lại luôn ra cùng một file.

LƯU Ý FLYWAY: file V901 đã chạy vào CSDL demo rồi thì KHÔNG sửa nữa (Flyway kiểm tra checksum và báo lỗi).
Muốn sinh lại: xoá CSDL qlbh_demo (DROP DATABASE qlbh_demo;) rồi chạy lại ứng dụng.
"""
import random
import re
import sys
from pathlib import Path

random.seed(2026_11_29)  # cố định để kết quả lặp lại được

ROOT = Path(__file__).resolve().parent.parent
V900 = ROOT / "app/src/main/resources/db/demo/V900__demo_data.sql"

# ---------------------------------------------------------------------------
# Bước 1: Đọc sản phẩm từ V900. Mỗi dòng có dạng:
#   ('SP001', 'Ống nhựa PPR D20 (4m)', 1, 1, 'cây', 45000, 33000, 120, 20, NOW(), NOW())
# ---------------------------------------------------------------------------
ROW = re.compile(r"\('(SP\d+)', '([^']*)', \d+, \d+, '([^']*)', (\d+), (\d+), ([\d.]+), ([\d.]+), NOW\(\), NOW\(\)\)")
products = {}
for m in ROW.finditer(V900.read_text(encoding="utf-8")):
    code, name, unit, price, cost, stock, thr = m.groups()
    products[code] = {"name": name, "unit": unit, "price": int(price), "cost": int(cost),
                      "stock": float(stock), "thr": float(thr)}
assert len(products) >= 40, "Không đọc được sản phẩm từ V900"

# Sản phẩm KHÔNG bán trong 60 ngày (để demo hàng bán chậm)
NEVER_SOLD = {"SP014", "SP020", "SP026", "SP030", "SP038", "SP040", "SP045"}
# Hàng bán nhiều (vật tư tiêu hao, gạch) -> chọn với xác suất cao hơn
POPULAR = {"SP001", "SP002", "SP004", "SP005", "SP010", "SP012", "SP015", "SP016",
           "SP032", "SP039", "SP041", "SP043", "SP046", "SP047"}

codes = [c for c in products if c not in NEVER_SOLD and products[c]["stock"] > 0]
# Hàng giá trị lớn (>= 2 triệu: điều hoà, bếp từ, máy lọc…) bán thưa hơn, để doanh thu mô phỏng
# phù hợp hộ kinh doanh < 1 tỷ đồng/năm (phỏng vấn câu 22): mục tiêu ~70–80 triệu/tháng.
weights = [3 if c in POPULAR else (0.25 if products[c]["price"] >= 2_000_000 else 1) for c in codes]

SELLERS = ["Bố", "Mẹ", "Con gái"]
CUSTOMERS = [None, None, None, "Anh Tuấn", "Chị Hoa", "Chú Bình", "Anh Dũng (thợ điện)", "Cô Lan", "Anh Hùng (xây dựng)"]

# Tồn còn lại trong lúc mô phỏng (để không bán quá tồn)
remaining = {c: products[c]["stock"] for c in products}


def qty_for(code):
    """Số lượng hợp lý cho một món: vật tư nhỏ mua nhiều, thiết bị lớn mua 1."""
    p = products[code]
    if p["price"] <= 10000:
        return random.choice([2, 5, 5, 10])
    if p["unit"] in ("thùng", "bao", "gói"):
        return random.choice([1, 2, 2, 3, 4])
    if p["unit"] == "m²":
        return random.choice([1.5, 2, 2.5])
    if p["price"] <= 100000:
        return random.choice([1, 1, 2, 3])
    return 1


def sql_str(s):
    """Chuỗi SQL có dấu nháy, hoặc NULL."""
    return "NULL" if s is None else "'" + s.replace("'", "''") + "'"


out = [
    "-- ĐƠN BÁN MẪU 60 NGÀY GẦN NHẤT – chỉ nạp với profile demo (CSDL qlbh_demo). KHÔNG dùng cho cửa hàng thật.",
    "-- Sinh bởi scripts/gen_demo_orders.py – KHÔNG sửa tay (xem chú thích đầu script).",
    "-- Mỗi đơn: INSERT đơn -> @o = id vừa tạo -> INSERT từng món -> trừ tồn + ghi sổ kho SALE -> sinh mã đơn.",
    "",
    "-- Đẩy ngày 'tồn đầu kỳ' về trước 61 ngày để sổ kho đúng thứ tự thời gian",
    "UPDATE stock_movement SET created_at = TIMESTAMP(CURDATE() - INTERVAL 61 DAY, '07:00:00') WHERE movement_type = 'OPENING';",
    "UPDATE product SET created_at = TIMESTAMP(CURDATE() - INTERVAL 61 DAY, '07:00:00'), updated_at = TIMESTAMP(CURDATE() - INTERVAL 61 DAY, '07:00:00');",
    "",
]

order_count = 0
cancel_days = {45, 12}  # ngày có 1 đơn bị huỷ (đơn đầu tiên của ngày đó)

# ---------------------------------------------------------------------------
# Bước 2: Mô phỏng từng ngày, từ 60 ngày trước đến hôm qua (theo đúng thứ tự thời gian)
# ---------------------------------------------------------------------------
for days_ago in range(60, 0, -1):
    n_orders = random.choice([1, 2, 2, 3, 3, 4])
    hours = sorted(random.sample(range(7, 22), n_orders))
    for k, hour in enumerate(hours):
        # Chọn 1–4 sản phẩm khác nhau còn hàng
        picked = []
        for code in random.choices(codes, weights=weights, k=random.choice([1, 1, 2, 2, 3, 4])):
            if code in picked:
                continue
            q = qty_for(code)
            if remaining[code] - q < 0:
                continue  # không đủ hàng -> bỏ món này
            picked.append(code)
            remaining[code] -= q
            products[code].setdefault("_q", {})[(days_ago, k)] = q
        if not picked:
            continue

        when = f"TIMESTAMP(CURDATE() - INTERVAL {days_ago} DAY, '{hour:02d}:{random.randint(0, 59):02d}:00')"
        seller = random.choice(SELLERS)
        customer = random.choice(CUSTOMERS)

        # Giá: thỉnh thoảng giảm 5% cho khách quen (làm tròn nghìn đồng)
        lines = []
        for code in picked:
            p = products[code]
            q = p["_q"][(days_ago, k)]
            unit_price = p["price"]
            if customer and random.random() < 0.3:
                unit_price = int(round(p["price"] * 0.95 / 1000) * 1000)
            line_total = int(round(unit_price * q))
            lines.append((code, q, unit_price, line_total))
        subtotal = sum(l[3] for l in lines)
        discount = 10000 if subtotal >= 1_000_000 and random.random() < 0.3 else 0
        total = subtotal - discount

        # Thanh toán: chủ yếu trả đủ; có đặt cọc / nợ
        r = random.random()
        if r < 0.10:
            paid, status = int(round(total * 0.3 / 1000) * 1000), "PARTIAL"   # đặt cọc ~30%
        elif r < 0.15:
            paid, status = 0, "UNPAID"                                       # mua chịu
        else:
            paid, status = total, "PAID"
        if paid >= total:
            status = "PAID"
        if paid == 0 and total > 0 and status != "UNPAID":
            status = "UNPAID"
        method = "TRANSFER" if random.random() < 0.3 else "CASH"
        note = {"PARTIAL": "Khách đặt cọc, hẹn trả nốt", "UNPAID": "Mua chịu, cuối tháng trả"}.get(status)
        if status != "PAID" and customer is None:
            customer = "Khách lẻ (nợ)"
        cancelled = days_ago in cancel_days and k == 0

        out.append(f"-- Đơn {days_ago} ngày trước, {hour}h – {seller}")
        out.append(
            "INSERT INTO sales_order (order_date, seller_id, customer_name, subtotal, discount_amount, total_amount, "
            "payment_method, payment_status, paid_amount, note, status, created_at, cancelled_at) VALUES "
            f"({when}, (SELECT id FROM seller WHERE name = '{seller}'), {sql_str(customer)}, {subtotal}, {discount}, {total}, "
            f"'{method}', '{status}', {paid}, {sql_str(note)}, 'COMPLETED', {when}, NULL);")
        out.append("SET @o = LAST_INSERT_ID();")
        out.append("UPDATE sales_order SET code = CONCAT('HD', DATE_FORMAT(order_date, '%y%m%d'), '-', LPAD(id, 5, '0')) WHERE id = @o;")
        for code, q, unit_price, line_total in lines:
            out.append(
                "INSERT INTO sales_order_item (order_id, product_id, product_name, unit, quantity, list_price, unit_price, cost_price, line_total) "
                f"SELECT @o, id, name, unit, {q}, sale_price, {unit_price}, cost_price, {line_total} FROM product WHERE code = '{code}';")
            out.append(f"UPDATE product SET stock_qty = stock_qty - {q} WHERE code = '{code}';")
            out.append(
                "INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) "
                f"SELECT id, 'SALE', -{q}, stock_qty, 'SALES_ORDER', @o, (SELECT code FROM sales_order WHERE id = @o), {when} "
                f"FROM product WHERE code = '{code}';")
        if cancelled:
            # Huỷ đơn: hoàn kho từng món + đánh dấu CANCELLED (giống OrderService.cancel)
            out.append("-- Đơn này bị huỷ sau đó -> hoàn kho")
            for code, q, _, _ in lines:
                remaining[code] += q
                out.append(f"UPDATE product SET stock_qty = stock_qty + {q} WHERE code = '{code}';")
                out.append(
                    "INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, ref_type, ref_id, note, created_at) "
                    f"SELECT id, 'CANCEL_SALE', {q}, stock_qty, 'SALES_ORDER', @o, CONCAT('Huỷ ', (SELECT code FROM sales_order WHERE id = @o)), "
                    f"{when} + INTERVAL 1 HOUR FROM product WHERE code = '{code}';")
            out.append(f"UPDATE sales_order SET status = 'CANCELLED', cancelled_at = {when} + INTERVAL 1 HOUR WHERE id = @o;")
        out.append("")
        order_count += 1

sys.stdout.write("\n".join(out) + "\n")

# Tóm tắt in ra stderr (không vào file SQL) để người chạy kiểm tra nhanh
low = [c for c in products if remaining[c] <= products[c]["thr"]]
print(f"{order_count} đơn; sản phẩm sắp hết/hết sau mô phỏng: {len(low)} ({', '.join(low)})", file=sys.stderr)
