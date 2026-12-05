/**
 * FILE: static/js/admin-errors.js
 * THUỘC MODULE: Quản trị (chỉ ADMIN) – NHẬT KÝ LỖI HỆ THỐNG (D22, thêm 05/12/2026).
 * AI GỌI NÓ: static/admin.html (sau admin.js).
 *
 * CÔNG DỤNG:
 * - Hiện các lỗi bất ngờ backend đã ghi (GET /api/admin/errors?unresolvedOnly=true), mới nhất trước.
 * - Xem chi tiết + vết lỗi (GET /api/admin/errors/{id}), sao chép để gửi người sửa code.
 * - Đánh dấu "Đã xử lý" / "Mở lại" (POST /api/admin/errors/{id}/resolve {"resolved": true|false}).
 *
 * Luồng thực tế: người dùng gặp thông báo "Đã xảy ra lỗi hệ thống (mã E-7K3M9Q)…" -> báo mã cho quản trị viên
 * -> quản trị viên tìm mã đó ở đây (Ctrl+F) -> xem vết lỗi -> sửa -> bấm "Đã xử lý".
 */
(() => {
  const elList = document.getElementById('err-list');
  const elBadge = document.getElementById('err-unresolved-badge');
  const elOnly = document.getElementById('err-unresolved-only');
  const detailModal = new bootstrap.Modal(document.getElementById('errorDetailModal'));
  let rows = [];

  /** Tải danh sách lỗi theo công tắc "Chỉ lỗi chưa xử lý". */
  async function loadErrors() {
    try {
      const data = await Api.get('/api/admin/errors?unresolvedOnly=' + (elOnly.checked ? 'true' : 'false'));
      rows = data.items || [];
      elBadge.textContent = String(data.unresolvedCount || 0);
      elBadge.classList.toggle('d-none', !data.unresolvedCount);
      render();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /** Vẽ danh sách dạng thẻ (dùng tốt trên cả máy tính và điện thoại). */
  function render() {
    if (rows.length === 0) {
      elList.innerHTML = `<div class="text-center text-muted py-4 bg-white border rounded-3">
        <i class="bi bi-emoji-smile"></i> ${elOnly.checked ? 'Không có lỗi nào chưa xử lý.' : 'Chưa ghi nhận lỗi nào.'}</div>`;
      return;
    }
    elList.innerHTML = rows.map((e) => `
      <div class="card ${e.resolved ? 'is-hidden-item' : 'border-danger-subtle'}">
        <div class="card-body py-2 px-3">
          <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
            <div class="min-w-0">
              <div class="fw-bold">
                <code class="fs-6">${Ui.esc(e.errorCode)}</code>
                <span class="small text-muted ms-2">${Ui.formatDateTime(e.occurredAt)}</span>
                ${e.resolved
                  ? `<span class="badge bg-success-subtle text-success border border-success-subtle ms-1">Đã xử lý${e.resolvedBy ? ' – ' + Ui.esc(e.resolvedBy) : ''}</span>`
                  : '<span class="badge bg-danger ms-1">Chưa xử lý</span>'}
              </div>
              <div class="small">
                <span class="text-muted">Người dùng:</span> ${Ui.esc(e.username || '(chưa đăng nhập)')}
                · <span class="text-muted">Chức năng:</span> <code>${Ui.esc(e.httpMethod || '')} ${Ui.esc(e.path || '')}</code>
              </div>
              <div class="small text-danger text-break">${Ui.esc(shortType(e.exceptionType))}${e.message ? ': ' + Ui.esc(e.message) : ''}</div>
            </div>
            <div class="d-flex gap-2 flex-shrink-0">
              <button type="button" class="btn btn-outline-primary btn-sm" data-err-detail="${e.id}">Chi tiết</button>
              ${e.resolved
                ? `<button type="button" class="btn btn-outline-secondary btn-sm" data-err-resolve="${e.id}" data-resolved="false">Mở lại</button>`
                : `<button type="button" class="btn btn-success btn-sm" data-err-resolve="${e.id}" data-resolved="true">Đã xử lý</button>`}
            </div>
          </div>
        </div>
      </div>`).join('');
  }

  /** "java.lang.NullPointerException" -> "NullPointerException" cho gọn. */
  function shortType(type) {
    if (!type) return 'Lỗi';
    const i = type.lastIndexOf('.');
    return i >= 0 ? type.substring(i + 1) : type;
  }

  async function openDetail(id) {
    try {
      const d = await Api.get(`/api/admin/errors/${id}`);
      const e = d.summary;
      document.getElementById('err-detail-title').textContent = `Lỗi ${e.errorCode}`;
      document.getElementById('err-detail-meta').innerHTML = `
        <div><span class="text-muted">Thời gian:</span> ${Ui.formatDateTime(e.occurredAt)}
          · <span class="text-muted">Người dùng:</span> ${Ui.esc(e.username || '(chưa đăng nhập)')}</div>
        <div><span class="text-muted">Chức năng:</span> <code>${Ui.esc(e.httpMethod || '')} ${Ui.esc(e.path || '')}</code></div>
        <div class="text-danger text-break"><span class="text-muted">Lỗi:</span> ${Ui.esc(e.exceptionType)}${e.message ? ': ' + Ui.esc(e.message) : ''}</div>`;
      document.getElementById('err-detail-stack').textContent = d.stackTrace || '(không có)';
      detailModal.show();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  async function setResolved(id, resolved) {
    try {
      await Api.post(`/api/admin/errors/${id}/resolve`, { resolved });
      Ui.toast(resolved ? 'Đã đánh dấu đã xử lý.' : 'Đã mở lại lỗi.', 'success');
      await loadErrors();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== GẮN SỰ KIỆN ====================
  elList.addEventListener('click', (ev) => {
    const detailBtn = ev.target.closest('[data-err-detail]');
    if (detailBtn) {
      openDetail(Number(detailBtn.dataset.errDetail));
      return;
    }
    const resolveBtn = ev.target.closest('[data-err-resolve]');
    if (resolveBtn) setResolved(Number(resolveBtn.dataset.errResolve), resolveBtn.dataset.resolved === 'true');
  });
  elOnly.addEventListener('change', loadErrors);
  document.getElementById('btn-err-refresh').addEventListener('click', loadErrors);
  document.getElementById('btn-err-copy').addEventListener('click', async () => {
    const text = document.getElementById('err-detail-title').textContent + '\n'
      + document.getElementById('err-detail-meta').innerText + '\n\n'
      + document.getElementById('err-detail-stack').textContent;
    try {
      await navigator.clipboard.writeText(text);
      Ui.toast('Đã sao chép.', 'success');
    } catch (_) {
      Ui.toast('Trình duyệt không cho sao chép tự động – hãy bôi đen rồi Ctrl+C.', 'warning');
    }
  });

  // ==================== KHỞI CHẠY ====================
  (async () => {
    const me = await Ui.ready();
    if (me.role !== 'ADMIN') return;   // layout.js đã chuyển trang nếu không phải ADMIN
    await loadErrors();
  })();
})();
