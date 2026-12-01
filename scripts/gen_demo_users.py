"""
SINH TÀI KHOẢN DEMO (phân quyền D15) -> app/src/main/resources/db/demo/V902__demo_users.sql

Cần Python 3 + thư viện bcrypt (pip install bcrypt). Chạy từ thư mục gốc dự án:
    python scripts/gen_demo_users.py > app/src/main/resources/db/demo/V902__demo_users.sql

Tạo 5 tài khoản CHỈ DÙNG CHO DEMO (mật khẩu yếu, công khai trong tài liệu – KHÔNG dùng cho quán thật):

    Tên đăng nhập | Mật khẩu   | PIN  | Vai trò | Gắn với người bán
    admin         | admin123   | –    | ADMIN   | –
    bo            | bo123      | 1111 | OWNER   | Bố
    me            | me123      | 2222 | OWNER   | Mẹ
    con           | con123     | 3333 | OWNER   | Con gái
    nhanvien      | nhanvien123| 4444 | STAFF   | Nhân viên A (tạo mới)

Mật khẩu và PIN được BĂM bằng BCrypt (giống Spring Security), lưu dạng "{bcrypt}$2b$10$..."
-> trong CSDL không có mật khẩu gốc.

Lưu ý: vì V902 đã tạo sẵn tài khoản, InitialDataRunner (tạo ADMIN từ biến môi trường) sẽ bỏ qua ở chế độ demo.
LƯU Ý FLYWAY: đã chạy vào CSDL demo rồi thì KHÔNG sửa file SQL nữa – muốn sinh lại thì DROP DATABASE qlbh_demo.
"""
import sys

import bcrypt


def h(secret: str) -> str:
    """Băm BCrypt (cost 10, giống mặc định Spring) + tiền tố {bcrypt} cho DelegatingPasswordEncoder."""
    return "{bcrypt}" + bcrypt.hashpw(secret.encode(), bcrypt.gensalt(rounds=10)).decode()


# (tên đăng nhập, tên hiển thị, mật khẩu, PIN, vai trò, tên người bán trong bảng seller)
USERS = [
    ("admin", "Quản trị viên", "admin123", None, "ADMIN", None),
    ("bo", "Bố", "bo123", "1111", "OWNER", "Bố"),
    ("me", "Mẹ", "me123", "2222", "OWNER", "Mẹ"),
    ("con", "Con gái", "con123", "3333", "OWNER", "Con gái"),
    ("nhanvien", "Nhân viên A", "nhanvien123", "4444", "STAFF", "Nhân viên A"),
]

out = [
    "-- TÀI KHOẢN DEMO (D15) – chỉ nạp với profile demo (CSDL qlbh_demo). KHÔNG dùng cho cửa hàng thật.",
    "-- Sinh bởi scripts/gen_demo_users.py – KHÔNG sửa tay. Danh sách mật khẩu / PIN: xem chú thích đầu script.",
    "",
    "-- Người bán mới cho tài khoản nhân viên (Bố, Mẹ, Con gái đã có từ V900)",
    "INSERT INTO seller (name) VALUES ('Nhân viên A');",
    "",
]
for username, display, password, pin, role, seller in USERS:
    seller_sql = "NULL" if seller is None else f"(SELECT id FROM seller WHERE name = '{seller}')"
    pin_sql = "NULL" if pin is None else f"'{h(pin)}'"
    out.append(
        "INSERT INTO app_user (username, display_name, password_hash, created_at, role, pin_hash, active, seller_id) VALUES "
        f"('{username}', '{display}', '{h(password)}', NOW(), '{role}', {pin_sql}, TRUE, {seller_sql});")

sys.stdout.write("\n".join(out) + "\n")
