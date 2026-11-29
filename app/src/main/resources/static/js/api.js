/**
 * Gọi REST API dùng chung cho mọi trang.
 * - Tự lấy CSRF token (GET /api/csrf) và gửi kèm khi POST/PUT/PATCH/DELETE.
 * - 401 -> chuyển về trang đăng nhập.
 * - PIN_REQUIRED -> hỏi PIN chủ cửa hàng rồi thử lại (dùng cho báo cáo).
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

  /** Chạy fn; nếu server đòi PIN chủ thì hỏi PIN, mở khoá và chạy lại. */
  async function withOwnerPin(fn) {
    try {
      return await fn();
    } catch (e) {
      if (e.code !== 'PIN_REQUIRED') throw e;
      const pin = prompt('Nhập mã PIN chủ cửa hàng để xem báo cáo:'); // TODO: thay bằng modal Bootstrap
      if (!pin) throw e;
      await request('POST', '/api/owner/unlock', { pin });
      return fn();
    }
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
    withOwnerPin,
    logout,
    loadCsrf,
    money: (n) => moneyFmt.format(Number(n ?? 0)) + ' đ',
    qty: (n) => qtyFmt.format(Number(n ?? 0)),
  };
})();
