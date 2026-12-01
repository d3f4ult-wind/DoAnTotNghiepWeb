/**
 * FILE: static/js/ui.js
 * THUỘC MODULE: Giao diện dùng chung (Frontend).
 * AI GỌI NÓ: Mọi trang HTML và layout.js.
 *
 * CÔNG DỤNG:
 * - Đổi toàn bộ mã enum từ backend sang tiếng Việt + huy hiệu màu (mục 3.3, cập nhật D15).
 * - Hiển thị thông báo nổi Bootstrap Toast thay cho alert() và hộp xác nhận Bootstrap Modal thay confirm().
 * - Xử lý định dạng ngày YYYY-MM-DD theo giờ Việt Nam, đọc tiền/số lượng, gắn lỗi VALIDATION_ERROR lên ô nhập.
 * - Quản lý thông tin người đang đăng nhập (GET /api/me) dùng chung cho mọi trang.
 */
const Ui = (() => {
  // --- Bảng đổi mã tiếng Anh -> tiếng Việt theo đúng mục 3.3 ---
  const STOCK_BADGE = {
    IN_STOCK: '<span class="badge bg-success-subtle text-success border border-success-subtle badge-stock"><i class="bi bi-check-circle-fill me-1"></i>Còn hàng</span>',
    LOW: '<span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle badge-stock"><i class="bi bi-exclamation-triangle-fill me-1"></i>Sắp hết</span>',
    OUT: '<span class="badge bg-danger-subtle text-danger border border-danger-subtle badge-stock"><i class="bi bi-x-circle-fill me-1"></i>Hết hàng</span>',
  };

  const PAYMENT_METHOD_LABEL = {
    CASH: 'Tiền mặt',
    TRANSFER: 'Chuyển khoản',
  };

  const PAYMENT_STATUS_LABEL = {
    PAID: 'Đã trả đủ',
    PARTIAL: 'Đặt cọc – còn nợ',
    UNPAID: 'Chưa trả (nợ)',
  };

  const PAYMENT_STATUS_BADGE = {
    PAID: '<span class="badge bg-success-subtle text-success border border-success-subtle">Đã trả đủ</span>',
    PARTIAL: '<span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle">Đặt cọc – còn nợ</span>',
    UNPAID: '<span class="badge bg-danger-subtle text-danger border border-danger-subtle">Chưa trả (nợ)</span>',
  };

  const ORDER_STATUS_LABEL = {
    COMPLETED: 'Hoàn thành',
    CANCELLED: 'Đã huỷ',
  };

  const ORDER_STATUS_BADGE = {
    COMPLETED: '<span class="badge bg-primary-subtle text-primary border border-primary-subtle">Hoàn thành</span>',
    CANCELLED: '<span class="badge bg-secondary-subtle text-secondary border border-secondary-subtle">Đã huỷ</span>',
  };

  const MOVEMENT_TYPE_LABEL = {
    OPENING: 'Tồn đầu',
    SALE: 'Bán hàng',
    CANCEL_SALE: 'Huỷ đơn (hoàn kho)',
    RECEIPT: 'Nhập hàng',
    ADJUSTMENT: 'Kiểm kê',
  };

  const MOVEMENT_TYPE_BADGE = {
    OPENING: '<span class="badge bg-secondary-subtle text-secondary border">Tồn đầu</span>',
    SALE: '<span class="badge bg-primary-subtle text-primary border">Bán hàng</span>',
    CANCEL_SALE: '<span class="badge bg-info-subtle text-info-emphasis border">Huỷ đơn (hoàn kho)</span>',
    RECEIPT: '<span class="badge bg-success-subtle text-success border">Nhập hàng</span>',
    ADJUSTMENT: '<span class="badge bg-warning-subtle text-warning-emphasis border">Kiểm kê</span>',
  };

  const ROLE_LABEL = {
    ADMIN: 'Quản trị viên',
    OWNER: 'Chủ cửa hàng',
    STAFF: 'Nhân viên',
  };

  const ROLE_BADGE = {
    ADMIN: '<span class="badge bg-dark">Quản trị viên</span>',
    OWNER: '<span class="badge bg-primary">Chủ cửa hàng</span>',
    STAFF: '<span class="badge bg-success">Nhân viên</span>',
  };

  /**
   * Tránh lỗi XSS khi đưa văn bản của người dùng vào chuỗi HTML.
   * Ví dụ: esc('<b>A</b>') -> '&lt;b&gt;A&lt;/b&gt;'.
   */
  function esc(s) {
    return String(s ?? '').replace(/[&<>"']/g, (c) => ({
      '&': '&amp;',
      '<': '&lt;',
      '>': '&gt;',
      '"': '&quot;',
      "'": '&#39;',
    }[c]));
  }

  /**
   * Đổi Date thành chuỗi 'YYYY-MM-DD' theo giờ máy địa phương (tránh lệch múi giờ UTC).
   */
  function toIsoDate(d = new Date()) {
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  /**
   * Định dạng chuỗi ngày giờ ISO từ backend ("2026-12-01T20:15:03") sang định dạng Việt Nam.
   */
  function formatDateTime(isoStr) {
    if (!isoStr) return '-';
    const d = new Date(isoStr);
    if (Number.isNaN(d.getTime())) return String(isoStr);
    return d.toLocaleString('vi-VN', {
      hour: '2-digit',
      minute: '2-digit',
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    });
  }

  /** Đọc số nguyên (tiền VND), bỏ qua dấu chấm / phẩy / chữ người dùng gõ. */
  function parseMoney(val, fallback = 0) {
    if (val === null || val === undefined) return fallback;
    const cleaned = String(val).replace(/[^\d]/g, '');
    if (cleaned === '') return fallback;
    const num = Number(cleaned);
    return Number.isFinite(num) ? Math.round(num) : fallback;
  }

  /** Đọc số lượng (hỗ trợ số lẻ như 45,5 m² hoặc 45.5 m²). */
  function parseQty(val, fallback = 0) {
    if (val === null || val === undefined) return fallback;
    const cleaned = String(val).trim().replace(',', '.');
    if (cleaned === '') return fallback;
    const num = Number(cleaned);
    return Number.isFinite(num) ? num : fallback;
  }

  /** Tạo vùng chứa thông báo nổi Toast nếu chưa tồn tại. */
  function ensureToastContainer() {
    let el = document.getElementById('app-toast-container');
    if (!el) {
      el = document.createElement('div');
      el.id = 'app-toast-container';
      el.className = 'toast-container-app';
      document.body.appendChild(el);
    }
    return el;
  }

  /**
   * Hiện thông báo nổi bằng Bootstrap Toast (thay cho alert()).
   *
   * @param message nội dung tiếng Việt
   * @param type    'success' | 'danger' | 'warning' | 'info'
   * @param delayMs thời gian tự đóng (mặc định 3800ms)
   */
  function toast(message, type = 'info', delayMs = 3800) {
    const styleMap = {
      success: { cls: 'text-bg-success', icon: 'bi-check-circle-fill' },
      danger: { cls: 'text-bg-danger', icon: 'bi-exclamation-octagon-fill' },
      warning: { cls: 'text-bg-warning', icon: 'bi-exclamation-triangle-fill' },
      info: { cls: 'text-bg-primary', icon: 'bi-info-circle-fill' },
    };
    const cfg = styleMap[type] || styleMap.info;

    const container = ensureToastContainer();
    const el = document.createElement('div');
    el.className = `toast align-items-center ${cfg.cls} border-0 shadow`;
    el.setAttribute('role', 'alert');
    el.setAttribute('aria-live', 'assertive');
    el.setAttribute('aria-atomic', 'true');
    el.innerHTML = `
      <div class="d-flex">
        <div class="toast-body fw-semibold d-flex align-items-center gap-2">
          <i class="bi ${cfg.icon}"></i>
          <span>${esc(message)}</span>
        </div>
        <button type="button" class="btn-close ${type === 'warning' ? '' : 'btn-close-white'} me-2 m-auto"
                data-bs-dismiss="toast" aria-label="Đóng"></button>
      </div>`;
    container.appendChild(el);

    const instance = new bootstrap.Toast(el, { delay: delayMs });
    el.addEventListener('hidden.bs.toast', () => el.remove());
    instance.show();
  }

  /**
   * Đổi mã lỗi nghiệp vụ của backend (bảng mục 3.2) sang câu tiếng Việt dễ hiểu.
   *
   * @param err đối tượng Error từ Api.*
   */
  function errorMessage(err) {
    if (!err) return 'Có lỗi xảy ra, vui lòng thử lại.';
    switch (err.code) {
      case 'FORBIDDEN':
        return err.message || 'Bạn không có quyền thực hiện thao tác này.';
      case 'PIN_INVALID':
        return 'Mã PIN không đúng. Vui lòng kiểm tra lại.';
      case 'PIN_BLOCKED':
        return 'Sai PIN 5 lần liên tiếp. Vui lòng thử lại sau 5 phút.';
      case 'PIN_REQUIRED':
        return err.message || 'Tài khoản Chủ cửa hàng / Nhân viên bắt buộc phải có mã PIN (4–6 chữ số).';
      case 'WRONG_PASSWORD':
        return err.message || 'Mật khẩu hiện tại không đúng.';
      case 'USERNAME_TAKEN':
        return err.message || 'Tên đăng nhập này đã tồn tại.';
      case 'SELLER_NAME_TAKEN':
        return err.message || 'Tên hiển thị này đã trùng với một người bán khác.';
      case 'ROLE_CHANGE_NOT_ALLOWED':
        return err.message || 'Chỉ được đổi vai trò giữa Chủ cửa hàng và Nhân viên.';
      case 'CANNOT_DEACTIVATE_SELF':
        return err.message || 'Không thể tự khoá tài khoản đang đăng nhập.';
      case 'LAST_ADMIN':
        return err.message || 'Không thể khoá quản trị viên cuối cùng của hệ thống.';
      case 'INVALID_DISCOUNT':
        return err.message || 'Giảm giá không được lớn hơn tổng tiền hàng.';
      case 'INVALID_PAYMENT':
        return err.message || 'Tiền khách trả không được lớn hơn tổng đơn.';
      case 'ORDER_CANCELLED':
        return err.message || 'Đơn hàng này đã bị huỷ, không thể thao tác thêm.';
      case 'NO_CHANGE':
        return err.message || 'Số thực tế trùng với số hệ thống, không có thay đổi.';
      case 'INVALID_RANGE':
        return err.message || 'Ngày kết thúc không được nhỏ hơn ngày bắt đầu.';
      case 'INVALID_LIMIT':
      case 'INVALID_DAYS':
        return err.message || 'Tham số số ngày / số lượng nằm ngoài giới hạn cho phép.';
      case 'DATA_CONFLICT':
        return err.message || 'Dữ liệu bị trùng (ví dụ tên nhóm hàng hoặc mã sản phẩm đã tồn tại).';
      case 'NOT_FOUND':
        return err.message || 'Không tìm thấy dữ liệu yêu cầu.';
      case 'NOT_IMPLEMENTED':
        return 'Chức năng này đang được phát triển.';
      default:
        return err.message || 'Có lỗi xảy ra, vui lòng thử lại.';
    }
  }

  /** Xoá trạng thái lỗi đỏ trên toàn bộ ô nhập trong một form. */
  function clearFieldErrors(formEl) {
    if (!formEl) return;
    formEl.querySelectorAll('.is-invalid').forEach((el) => el.classList.remove('is-invalid'));
    formEl.querySelectorAll('.invalid-feedback[data-dynamic="true"]').forEach((el) => el.remove());
  }

  /**
   * Tô đỏ các ô nhập tương ứng khi backend trả về VALIDATION_ERROR.
   *
   * @param formEl  phần tử chứa form
   * @param details object { "tênTrường": "lý do" }
   */
  function applyValidationErrors(formEl, details) {
    if (!formEl || !details || typeof details !== 'object') return false;
    clearFieldErrors(formEl);
    let matched = false;
    for (const [field, msg] of Object.entries(details)) {
      const input = formEl.querySelector(`[name="${field}"], [data-field="${field}"]`);
      if (input) {
        matched = true;
        input.classList.add('is-invalid');
        const fb = document.createElement('div');
        fb.className = 'invalid-feedback';
        fb.dataset.dynamic = 'true';
        fb.textContent = String(msg);
        input.insertAdjacentElement('afterend', fb);
      }
    }
    return matched;
  }

  /**
   * Hộp thoại xác nhận dùng chung (thay confirm() của trình duyệt).
   * Trả về Promise<boolean>.
   */
  function confirmModal(options) {
    const {
      title = 'Xác nhận',
      message = 'Bạn có chắc chắn muốn thực hiện thao tác này?',
      confirmText = 'Xác nhận',
      cancelText = 'Quay lại',
      confirmClass = 'btn-danger',
    } = options || {};

    return new Promise((resolve) => {
      let modalEl = document.getElementById('app-confirm-modal');
      if (!modalEl) {
        modalEl = document.createElement('div');
        modalEl.id = 'app-confirm-modal';
        modalEl.className = 'modal fade';
        modalEl.tabIndex = -1;
        modalEl.innerHTML = `
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
              <div class="modal-header">
                <h5 class="modal-title fw-bold" id="app-confirm-title"></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
              </div>
              <div class="modal-body" id="app-confirm-body" style="white-space: pre-line;"></div>
              <div class="modal-footer gap-2">
                <button type="button" class="btn btn-outline-secondary flex-fill" data-bs-dismiss="modal" id="app-confirm-cancel"></button>
                <button type="button" class="btn flex-fill" id="app-confirm-ok"></button>
              </div>
            </div>
          </div>`;
        document.body.appendChild(modalEl);
      }

      document.getElementById('app-confirm-title').textContent = title;
      document.getElementById('app-confirm-body').textContent = message;
      document.getElementById('app-confirm-cancel').textContent = cancelText;
      const okBtn = document.getElementById('app-confirm-ok');
      okBtn.textContent = confirmText;
      okBtn.className = `btn flex-fill ${confirmClass}`;

      const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
      let decided = false;

      const onOk = () => {
        decided = true;
        modal.hide();
        resolve(true);
      };
      const onHidden = () => {
        okBtn.removeEventListener('click', onOk);
        modalEl.removeEventListener('hidden.bs.modal', onHidden);
        if (!decided) resolve(false);
      };

      okBtn.addEventListener('click', onOk);
      modalEl.addEventListener('hidden.bs.modal', onHidden);
      modal.show();
    });
  }

  /**
   * Đổ danh sách người bán từ GET /api/sellers vào thẻ <select> (chỉ còn dùng cho bộ lọc trang Đơn hàng – mục 4.6).
   */
  async function initSellerFilterSelect(selectEl) {
    const sellers = await Api.get('/api/sellers');
    selectEl.innerHTML = '<option value="">Tất cả người bán</option>' +
      sellers.map((s) => `<option value="${s.id}">${esc(s.name)}</option>`).join('');
    return sellers;
  }

  /**
   * Chờ phiên đăng nhập (GET /api/me) do layout.js tải xong.
   * Mọi trang chỉ cần gọi: const me = await Ui.ready();
   */
  function ready() {
    if (window.AppSessionReady) return window.AppSessionReady;
    return Api.get('/api/me');
  }

  return {
    esc,
    toIsoDate,
    formatDateTime,
    parseMoney,
    parseQty,
    toast,
    errorMessage,
    clearFieldErrors,
    applyValidationErrors,
    confirmModal,
    initSellerFilterSelect,
    ready,
    stockBadge: (s) => STOCK_BADGE[s] || esc(s),
    paymentMethodLabel: (m) => PAYMENT_METHOD_LABEL[m] || esc(m),
    paymentStatusLabel: (s) => PAYMENT_STATUS_LABEL[s] || esc(s),
    paymentStatusBadge: (s) => PAYMENT_STATUS_BADGE[s] || esc(s),
    orderStatusLabel: (s) => ORDER_STATUS_LABEL[s] || esc(s),
    orderStatusBadge: (s) => ORDER_STATUS_BADGE[s] || esc(s),
    movementTypeLabel: (t) => MOVEMENT_TYPE_LABEL[t] || esc(t),
    movementTypeBadge: (t) => MOVEMENT_TYPE_BADGE[t] || esc(t),
    roleLabel: (r) => ROLE_LABEL[r] || esc(r),
    roleBadge: (r) => ROLE_BADGE[r] || esc(r),
  };
})();
