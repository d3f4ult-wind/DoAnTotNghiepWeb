/**
 * Gọi REST API dùng chung cho mọi trang.
 * - Tự lấy CSRF token (GET /api/csrf) và gửi kèm khi POST/PUT/PATCH/DELETE.
 * - 401 -> chuyển về trang đăng nhập.
 * - download(url, tenFileMacDinh): tải file (ví dụ Excel sổ doanh thu) mà vẫn báo lỗi đẹp nếu server trả lỗi.
 * (Hàm withOwnerPin của cơ chế "PIN chủ" cũ – D01 – đã xoá ngày 03/12/2026: báo cáo giờ bảo vệ theo vai trò.)
 */
const Api = (() => {
  let csrf = null;

  async function loadCsrf() {
    const res = await fetch('/api/csrf', { credentials: 'same-origin' });
    csrf = await res.json();
    return csrf;
  }

  async function request(method, url, body, retried = false) {
    const headers = { Accept: 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (method !== 'GET') {
      if (!csrf) await loadCsrf();
      headers[csrf.headerName] = csrf.token;
    }
    const res = await fetch(url, {
      method,
      headers,
      credentials: 'same-origin',
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });

    if (res.status === 401) {
      location.href = '/login.html';
      throw new Error('Chưa đăng nhập');
    }
    const data = res.status === 204 ? null : await res.json().catch(() => null);

    // Token CSRF hết hạn (phiên mới) -> lấy lại và thử 1 lần
    if (res.status === 403 && !data?.code && method !== 'GET' && !retried) {
      await loadCsrf();
      return request(method, url, body, true);
    }
    if (!res.ok) {
      const err = new Error(data?.message || `Lỗi ${res.status}`);
      err.status = res.status;
      err.code = data?.code;
      err.details = data?.details;
      throw err;
    }
    return data;
  }

  /**
   * Tải file từ server (GET) và lưu về máy.
   * Tại sao không dùng location.href = url? Vì nếu server trả LỖI (ví dụ 400 ngày sai, 403 không đủ quyền)
   * thì trình duyệt sẽ mở ra một trang JSON khó hiểu. Ở đây ta đọc lỗi và ném ra như Api.get,
   * để trang gọi hiện thông báo bằng Ui.toast.
   *
   * Ví dụ: await Api.download('/api/reports/revenue/export?from=2026-11-01&to=2026-11-30', 'so-doanh-thu.xlsx');
   *
   * @param url          đường dẫn API trả về file
   * @param fallbackName tên file dùng khi server không gửi tên (header Content-Disposition)
   */
  async function download(url, fallbackName) {
    // Bước 1: Gọi API như bình thường (cookie phiên đi kèm nhờ credentials: 'same-origin').
    const res = await fetch(url, { credentials: 'same-origin' });
    if (res.status === 401) {
      location.href = '/login.html';
      throw new Error('Chưa đăng nhập');
    }
    // Bước 2: Lỗi -> đọc JSON lỗi và ném ra giống request().
    if (!res.ok) {
      const data = await res.json().catch(() => null);
      const err = new Error(data?.message || `Lỗi ${res.status}`);
      err.status = res.status;
      err.code = data?.code;
      throw err;
    }
    // Bước 3: Lấy tên file từ header: attachment; filename="so-doanh-thu_2026-11-01_2026-11-30.xlsx"
    const cd = res.headers.get('Content-Disposition') || '';
    const match = /filename="?([^";]+)"?/.exec(cd);
    const name = match ? match[1] : fallbackName;
    // Bước 4: Đổi nội dung thành Blob, tạo link tạm có thuộc tính download rồi "bấm" vào để lưu file.
    const blob = await res.blob();
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = name;
    document.body.appendChild(link);
    link.click();
    link.remove();
    // Bước 5: Giải phóng bộ nhớ của link tạm (để chậm một chút cho trình duyệt kịp bắt đầu tải).
    setTimeout(() => URL.revokeObjectURL(link.href), 10000);
  }

  async function logout() {
    if (!csrf) await loadCsrf();
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/logout';
    const input = document.createElement('input');
    input.type = 'hidden';
    input.name = csrf.parameterName;
    input.value = csrf.token;
    form.appendChild(input);
    document.body.appendChild(form);
    form.submit();
  }

  const moneyFmt = new Intl.NumberFormat('vi-VN');
  const qtyFmt = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 2 });

  return {
    get: (url) => request('GET', url),
    post: (url, body) => request('POST', url, body ?? {}),
    put: (url, body) => request('PUT', url, body),
    patch: (url, body) => request('PATCH', url, body),
    del: (url) => request('DELETE', url),
    download,
    logout,
    loadCsrf,
    money: (n) => moneyFmt.format(Number(n ?? 0)) + ' đ',
    qty: (n) => qtyFmt.format(Number(n ?? 0)),
  };
})();
