/**
 * FILE: static/js/ui.js
 * THUỘC MODULE: Giao diện dùng chung (Frontend).
 * AI GỌI NÓ: Mọi trang (index.html, products.html, inventory.html, orders.html, reports.html).
 *
 * CÔNG DỤNG:
 * - Đổi các mã tiếng Anh từ backend (enum) sang chữ tiếng Việt + huy hiệu màu (mục 3.3).
 * - Hiển thị thông báo đẹp bằng Bootstrap Toast thay cho alert() (mục 3.2).
 * - Hộp thoại xác nhận dùng chung bằng Bootstrap Modal thay cho confirm() (hỗ trợ xác nhận 2 lần khi huỷ đơn).
 * - Định dạng ngày YYYY-MM-DD theo giờ máy địa phương (tránh lệch múi giờ UTC), xử lý nhập số tiền / số lượng.
 * - Tách gọn phần chọn người bán (localStorage) để sau D15 dễ thay thế (mục 7).
 */
const Ui = (() => {
  // Khóa lưu người bán gần nhất trong trình duyệt (localStorage tồn tại ngay cả khi tắt trình duyệt)
  const LAST_SELLER_KEY = 'qlbh_last_seller_id';

  // --- Bảng ánh xạ mã (enum) -> tiếng Việt theo đúng mục 3.3 của docs/frontendInstruction.md ---
  const STOCK_BADGE = {
    IN_STOCK: '<span class="badge bg-success badge-stock">Còn hàng</span>',
    LOW: '<span class="badge bg-warning text-dark badge-stock">Sắp hết</span>',
    OUT: '<span class="badge bg-danger badge-stock">Hết hàng</span>',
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
    PAID: '<span class="badge bg-success">Đã trả đủ</span>',
    PARTIAL: '<span class="badge bg-warning text-dark">Đặt cọc – còn nợ</span>',
    UNPAID: '<span class="badge bg-danger">Chưa trả (nợ)</span>',
  };

  const ORDER_STATUS_LABEL = {
    COMPLETED: 'Hoàn thành',
    CANCELLED: 'Đã huỷ',
  };

  const ORDER_STATUS_BADGE = {
    COMPLETED: '<span class="badge bg-primary">Hoàn thành</span>',
    CANCELLED: '<span class="badge bg-secondary">Đã huỷ</span>',
  };

  const MOVEMENT_TYPE_LABEL = {
    OPENING: 'Tồn đầu',
    SALE: 'Bán hàng',
    CANCEL_SALE: 'Huỷ đơn (hoàn kho)',
    RECEIPT: 'Nhập hàng',
    ADJUSTMENT: 'Kiểm kê',
  };

  const MOVEMENT_TYPE_BADGE = {
    OPENING: '<span class="badge bg-secondary">Tồn đầu</span>',
    SALE: '<span class="badge bg-primary">Bán hàng</span>',
    CANCEL_SALE: '<span class="badge bg-info text-dark">Huỷ đơn (hoàn kho)</span>',
    RECEIPT: '<span class="badge bg-success">Nhập hàng</span>',
    ADJUSTMENT: '<span class="badge bg-warning text-dark">Kiểm kê</span>',
  };

  /**
   * Tránh lỗi XSS khi chèn chuỗi văn bản của người dùng vào HTML.
   * Ví dụ: esc('<script>') -> '&lt;script&gt;'.
   *
   * @param s giá trị bất kỳ (nếu null/undefined đổi thành chuỗi rỗng)
   * @return chuỗi an toàn để đưa vào innerHTML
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
   * Đổi một đối tượng Date sang chuỗi 'YYYY-MM-DD' theo giờ địa phương (giờ Việt Nam).
   * Tại sao không dùng toISOString().slice(0, 10)?
   * - toISOString() đổi sang giờ UTC (chậm hơn Việt Nam 7 tiếng), nên lúc 01:00 sáng ngày 29/11
   *   ở Việt Nam sẽ bị biến thành '2026-11-28' (sai ngày).
   *
   * @param d đối tượng Date, mặc định là ngày hôm nay
   * @return chuỗi YYYY-MM-DD, ví dụ '2026-11-29'
   */
  function toIsoDate(d = new Date()) {
    const year = d.getFullYear();
    // padStart(2, '0'): thêm số 0 ở đầu nếu nhỏ hơn 10, ví dụ tháng 5 -> '05'
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  /**
   * Định dạng chuỗi ngày giờ từ backend ("2026-11-29T20:15:03") sang định dạng Việt Nam.
   * Ví dụ: "2026-11-29T20:15:03" -> "20:15:03 29/11/2026".
   *
   * @param isoStr chuỗi ngày giờ ISO từ API
   * @return chuỗi dễ đọc hoặc '-' nếu trống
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

  /**
   * Đọc số nguyên (tiền VND) từ ô nhập liệu, bỏ qua dấu chấm / phẩy / khoảng trắng người dùng gõ.
   * Ví dụ: parseMoney("45.000") -> 45000; parseMoney("") -> 0.
   *
   * @param val giá trị chuỗi hoặc số
   * @param fallback giá trị mặc định nếu ô trống hoặc không hợp lệ
   * @return số nguyên không âm (hoặc fallback)
   */
  function parseMoney(val, fallback = 0) {
    if (val === null || val === undefined) return fallback;
    const cleaned = String(val).replace(/[^\d]/g, '');
    if (cleaned === '') return fallback;
    const num = Number(cleaned);
    return Number.isFinite(num) ? Math.round(num) : fallback;
  }

  /**
   * Đọc số lượng (có thể lẻ như 45,5 m² hoặc 45.5 m²).
   * Đổi dấu phẩy ',' kiểu Việt Nam sang dấu chấm '.' để JavaScript hiểu được.
   *
   * @param val giá trị nhập
   * @param fallback giá trị mặc định nếu không hợp lệ
   * @return số thực hoặc fallback
   */
  function parseQty(val, fallback = 0) {
    if (val === null || val === undefined) return fallback;
    const cleaned = String(val).trim().replace(',', '.');
    if (cleaned === '') return fallback;
    const num = Number(cleaned);
    return Number.isFinite(num) ? num : fallback;
  }

  /**
   * Định dạng số nguyên có dấu chấm nghìn (không kèm chữ 'đ') dùng cho gợi ý dưới ô nhập tiền.
   * Ví dụ: 805000 -> "805.000".
   */
  function formatNumberInput(n) {
    if (n === null || n === undefined || n === '') return '';
    const num = Number(n);
    if (!Number.isFinite(num)) return '';
    return new Intl.NumberFormat('vi-VN').format(Math.round(num));
  }

  /**
   * Tạo (nếu chưa có) vùng chứa các thông báo nổi Toast ở góc màn hình.
   */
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
   * Hiện thông báo nổi bằng Bootstrap Toast (thay cho alert() khô cứng).
   * Ví dụ: Ui.toast('Đã lưu đơn HD261129-00015', 'success').
   *
   * @param message nội dung thông báo tiếng Việt
   * @param type    'success' | 'danger' | 'warning' | 'info'
   * @param delayMs thời gian tự ẩn (mặc định 4000ms)
   */
  function toast(message, type = 'info', delayMs = 4000) {
    // Bước 1: Chọn màu nền và màu chữ tương phản cao cho dễ đọc
    const bgMap = {
      success: 'text-bg-success',
      danger: 'text-bg-danger',
      warning: 'text-bg-warning',
      info: 'text-bg-primary',
    };
    const cls = bgMap[type] || 'text-bg-dark';

    // Bước 2: Tạo phần tử DOM của Toast và gắn vào container
    const container = ensureToastContainer();
    const el = document.createElement('div');
    el.className = `toast align-items-center ${cls} border-0 shadow`;
    el.setAttribute('role', 'alert');
    el.setAttribute('aria-live', 'assertive');
    el.setAttribute('aria-atomic', 'true');
    el.innerHTML = `
      <div class="d-flex">
        <div class="toast-body fw-semibold">${esc(message)}</div>
        <button type="button" class="btn-close ${type === 'warning' ? '' : 'btn-close-white'} me-2 m-auto"
                data-bs-dismiss="toast" aria-label="Đóng"></button>
      </div>`;
    container.appendChild(el);

    // Bước 3: Khởi tạo Bootstrap Toast, tự xoá khỏi DOM sau khi đóng để không nặng bộ nhớ
    const instance = new bootstrap.Toast(el, { delay: delayMs });
    el.addEventListener('hidden.bs.toast', () => el.remove());
    instance.show();
  }

  /**
   * Đổi mã lỗi từ backend thành thông báo dễ hiểu bằng tiếng Việt (mục 3.2).
   * Ví dụ: PIN_BLOCKED -> "Bạn đã nhập sai PIN quá nhiều lần, vui lòng thử lại sau ít phút."
   *
   * @param err đối tượng Error do Api.* ném ra
   * @return chuỗi thông báo tiếng Việt
   */
  function errorMessage(err) {
    if (!err) return 'Có lỗi xảy ra, vui lòng thử lại.';
    switch (err.code) {
      case 'PIN_INVALID':
        return 'Mã PIN không đúng. Vui lòng kiểm tra lại.';
      case 'PIN_BLOCKED':
        return 'Bạn đã nhập sai PIN quá 5 lần. Vui lòng thử lại sau ít phút.';
      case 'PIN_REQUIRED':
        return 'Cần nhập mã PIN chủ cửa hàng để thực hiện chức năng này.';
      case 'INVALID_DISCOUNT':
        return err.message || 'Số tiền giảm giá không được lớn hơn tổng tiền hàng.';
      case 'INVALID_PAYMENT':
        return err.message || 'Số tiền khách trả không được lớn hơn tổng đơn hàng.';
      case 'ORDER_CANCELLED':
        return err.message || 'Đơn hàng này đã bị huỷ, không thể thao tác thêm.';
      case 'NO_CHANGE':
        return err.message || 'Số đếm thực tế trùng với tồn hệ thống, không có thay đổi nào.';
      case 'INVALID_RANGE':
        return err.message || 'Ngày kết thúc không được nhỏ hơn ngày bắt đầu.';
      case 'DATA_CONFLICT':
        return err.message || 'Dữ liệu bị trùng (ví dụ tên hoặc mã đã tồn tại).';
      case 'NOT_FOUND':
        return err.message || 'Không tìm thấy dữ liệu yêu cầu.';
      case 'NOT_IMPLEMENTED':
        return 'Chức năng này đang được phát triển (giai đoạn 2).';
      default:
        return err.message || 'Có lỗi xảy ra, vui lòng thử lại.';
    }
  }

  /**
   * Xoá toàn bộ trạng thái lỗi đỏ (is-invalid) trong một biểu mẫu (form).
   *
   * @param formEl phần tử DOM của <form> hoặc vùng chứa ô nhập
   */
  function clearFieldErrors(formEl) {
    if (!formEl) return;
    formEl.querySelectorAll('.is-invalid').forEach((el) => el.classList.remove('is-invalid'));
    formEl.querySelectorAll('.invalid-feedback[data-dynamic="true"]').forEach((el) => el.remove());
  }

  /**
   * Tô đỏ các ô nhập bị lỗi khi backend trả về VALIDATION_ERROR với details = { "tênTrường": "lý do" }.
   * Tìm ô nhập theo thuộc tính [name="tênTrường"] hoặc [data-field="tênTrường"].
   *
   * @param formEl  phần tử chứa các ô nhập
   * @param details object ánh xạ tên trường -> thông báo lỗi
   * @return true nếu đã gắn được ít nhất 1 lỗi lên ô nhập
   */
  function applyValidationErrors(formEl, details) {
    if (!formEl || !details || typeof details !== 'object') return false;
    clearFieldErrors(formEl);
    let matched = false;
    // Object.entries: biến { name: "không được trống" } thành mảng [["name", "không được trống"]]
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
   * Hiện hộp thoại xác nhận bằng Bootstrap Modal (thay cho confirm() mặc định của trình duyệt).
   * Trả về Promise<boolean>: true nếu người dùng bấm nút xác nhận, false nếu bấm Huỷ/đóng.
   *
   * @param options { title, message, confirmText, cancelText, confirmClass }
   * @return Promise<boolean>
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
      // Bước 1: Tạo hoặc tái sử dụng 1 modal xác nhận duy nhất trong DOM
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

      // Bước 2: Gán tiêu đề, nội dung và nhãn nút
      document.getElementById('app-confirm-title').textContent = title;
      document.getElementById('app-confirm-body').textContent = message;
      document.getElementById('app-confirm-cancel').textContent = cancelText;
      const okBtn = document.getElementById('app-confirm-ok');
      okBtn.textContent = confirmText;
      okBtn.className = `btn flex-fill ${confirmClass}`;

      // Bước 3: Lắng nghe kết quả (đảm bảo chỉ resolve đúng 1 lần)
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
   * Tải danh sách người bán từ GET /api/sellers và đổ vào thẻ <select>.
   * Tách riêng ở đây theo gợi ý mục 7 (sau khi làm phân quyền D15 chỉ cần sửa 1 chỗ này).
   *
   * @param selectEl      thẻ <select> cần đổ dữ liệu
   * @param options       { includeAllOption: boolean, rememberLast: boolean }
   * @return danh sách người bán từ backend
   */
  async function initSellerSelect(selectEl, options = {}) {
    const { includeAllOption = false, rememberLast = false } = options;
    const sellers = await Api.get('/api/sellers');
    const activeSellers = sellers.filter((s) => s.active !== false);

    let html = includeAllOption ? '<option value="">Tất cả người bán</option>' : '';
    html += activeSellers
      .map((s) => `<option value="${s.id}">${esc(s.name)}</option>`)
      .join('');
    selectEl.innerHTML = html;

    if (rememberLast && activeSellers.length > 0) {
      const saved = localStorage.getItem(LAST_SELLER_KEY);
      if (saved && activeSellers.some((s) => String(s.id) === saved)) {
        selectEl.value = saved;
      }
      selectEl.addEventListener('change', () => {
        if (selectEl.value) localStorage.setItem(LAST_SELLER_KEY, selectEl.value);
      });
    }
    return activeSellers;
  }

  /**
   * Bọc lệnh gọi API báo cáo cần PIN chủ cửa hàng (mục 4.2 & mục 7).
   * Gọi thẳng Api.withOwnerPin để giữ đúng quy ước không sửa api.js.
   * Sau D15 chỉ cần thay hàm này gọi thẳng fn() là xong toàn bộ trang báo cáo.
   *
   * @param fn hàm trả về Promise gọi API báo cáo
   */
  function runWithOwnerPin(fn) {
    return Api.withOwnerPin(fn);
  }

  return {
    esc,
    toIsoDate,
    formatDateTime,
    parseMoney,
    parseQty,
    formatNumberInput,
    toast,
    errorMessage,
    clearFieldErrors,
    applyValidationErrors,
    confirmModal,
    initSellerSelect,
    runWithOwnerPin,
    stockBadge: (s) => STOCK_BADGE[s] || esc(s),
    paymentMethodLabel: (m) => PAYMENT_METHOD_LABEL[m] || esc(m),
    paymentStatusLabel: (s) => PAYMENT_STATUS_LABEL[s] || esc(s),
    paymentStatusBadge: (s) => PAYMENT_STATUS_BADGE[s] || esc(s),
    orderStatusLabel: (s) => ORDER_STATUS_LABEL[s] || esc(s),
    orderStatusBadge: (s) => ORDER_STATUS_BADGE[s] || esc(s),
    movementTypeLabel: (t) => MOVEMENT_TYPE_LABEL[t] || esc(t),
    movementTypeBadge: (t) => MOVEMENT_TYPE_BADGE[t] || esc(t),
  };
})();
