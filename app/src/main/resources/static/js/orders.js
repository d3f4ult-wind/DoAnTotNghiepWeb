/**
 * FILE: static/js/orders.js
 * THUỘC MODULE: Đơn hàng (lịch sử đơn, chi tiết đơn, thu nợ, huỷ đơn).
 * AI GỌI NÓ: static/orders.html.
 *
 * CÔNG DỤNG:
 * - Lọc danh sách đơn (GET /api/orders?from=&to=&sellerId=&paymentStatus=&unpaidOnly=).
 * - Xem chi tiết đơn (GET /api/orders/{id}).
 * - Thu tiền nợ (PATCH /api/orders/{id}/payment): người dùng nhập "số tiền trả thêm",
 *   frontend tự cộng với paidAmount hiện tại để gửi lên TỔNG đã trả đúng quy ước mục 4.7.
 * - Huỷ đơn (POST /api/orders/{id}/cancel): hỏi xác nhận 2 lần, ghi rõ hàng sẽ được hoàn lại kho (mục 5.3).
 */
(() => {
  // Trạng thái bộ lọc & đơn đang mở
  let orders = [];
  let unpaidOnlyMode = false;
  let currentOrder = null;

  // Tham chiếu DOM
  const elFrom = document.getElementById('filter-from');
  const elTo = document.getElementById('filter-to');
  const elSeller = document.getElementById('filter-seller');
  const elPayStatus = document.getElementById('filter-pay-status');
  const elFilterForm = document.getElementById('orders-filter-form');
  const elUnpaidNotice = document.getElementById('unpaid-mode-notice');
  const elBtnQuickUnpaid = document.getElementById('btn-quick-unpaid');

  const elStatCount = document.getElementById('stat-count');
  const elStatTotal = document.getElementById('stat-total');
  const elStatDebt = document.getElementById('stat-debt');
  const elOrderRows = document.getElementById('order-rows');
  const elOrderCards = document.getElementById('order-cards');

  const detailModalEl = document.getElementById('orderDetailModal');
  const detailModal = new bootstrap.Modal(detailModalEl);
  const elDetailTitle = document.getElementById('orderDetailTitle');
  const elDetailBody = document.getElementById('order-detail-body');
  const elDetailFooter = document.getElementById('order-detail-footer');

  /**
   * Tính ngày cách hôm nay đúng N tháng (dùng cho nút nhanh "Đơn còn nợ" lấy 3 tháng gần nhất).
   */
  function monthsAgoIso(months) {
    const d = new Date();
    d.setMonth(d.getMonth() - months);
    return Ui.toIsoDate(d);
  }

  /** Cập nhật giao diện báo hiệu đang bật/tắt chế độ lọc "Đơn còn nợ". */
  function syncUnpaidUi() {
    elUnpaidNotice.classList.toggle('d-none', !unpaidOnlyMode);
    elBtnQuickUnpaid.classList.toggle('btn-danger', unpaidOnlyMode);
    elBtnQuickUnpaid.classList.toggle('btn-warning', !unpaidOnlyMode);
    elPayStatus.disabled = unpaidOnlyMode;
  }

  /** Tải danh sách đơn hàng theo bộ lọc hiện tại (GET /api/orders). */
  async function loadOrders() {
    // Bước 1: Kiểm tra khoảng ngày hợp lệ
    if (elFrom.value && elTo.value && elTo.value < elFrom.value) {
      Ui.toast('Ngày kết thúc không được nhỏ hơn ngày bắt đầu.', 'warning');
      return;
    }

    // Bước 2: Ghép các tham số truy vấn
    const params = new URLSearchParams();
    if (elFrom.value) params.set('from', elFrom.value);
    if (elTo.value) params.set('to', elTo.value);
    if (elSeller.value) params.set('sellerId', elSeller.value);
    if (unpaidOnlyMode) {
      params.set('unpaidOnly', 'true');
    } else if (elPayStatus.value) {
      params.set('paymentStatus', elPayStatus.value);
    }

    elOrderRows.innerHTML = '<tr><td colspan="8" class="text-center py-4 text-muted">Đang tải danh sách đơn…</td></tr>';
    elOrderCards.innerHTML = '<div class="text-center py-4 text-muted">Đang tải danh sách đơn…</div>';

    try {
      orders = await Api.get('/api/orders?' + params.toString());
      renderOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /**
   * Vẽ danh sách đơn hàng:
   * - Tính thanh tổng hợp (chỉ tính các đơn Hoàn thành để không cộng nhầm đơn đã huỷ).
   * - Đơn CANCELLED hiện mờ, gạch ngang (mục 5.3).
   */
  function renderOrders() {
    // Tính tổng nhanh cho các đơn hoàn thành
    const completed = orders.filter((o) => o.status === 'COMPLETED');
    const totalSales = completed.reduce((s, o) => s + Number(o.totalAmount || 0), 0);
    const totalDebt = completed.reduce((s, o) => s + Math.max(0, Number(o.totalAmount || 0) - Number(o.paidAmount || 0)), 0);

    elStatCount.textContent = `${orders.length}`;
    elStatTotal.textContent = Api.money(totalSales);
    elStatDebt.textContent = Api.money(totalDebt);

    if (orders.length === 0) {
      const empty = '<div class="text-center py-4 text-muted">Không có đơn hàng nào khớp bộ lọc.</div>';
      elOrderRows.innerHTML = `<tr><td colspan="8">${empty}</td></tr>`;
      elOrderCards.innerHTML = `<div class="bg-white border rounded">${empty}</div>`;
      return;
    }

    // Bảng trên PC
    elOrderRows.innerHTML = orders.map((o) => {
      const isCancelled = o.status === 'CANCELLED';
      const debt = Math.max(0, Number(o.totalAmount || 0) - Number(o.paidAmount || 0));
      return `
        <tr class="clickable-row ${isCancelled ? 'order-cancelled' : ''}" data-order-id="${o.id}">
          <td class="fw-bold cancel-strike">${Ui.esc(o.code)}</td>
          <td class="text-nowrap">${Ui.formatDateTime(o.orderDate)}</td>
          <td>${Ui.esc(o.sellerName)}</td>
          <td>${Ui.esc(o.customerName || 'Khách lẻ')}</td>
          <td class="money fw-bold cancel-strike">${Api.money(o.totalAmount)}</td>
          <td class="money">
            <div>${Api.money(o.paidAmount)}</div>
            ${!isCancelled && debt > 0 ? `<div class="small text-danger fw-bold">Nợ: ${Api.money(debt)}</div>` : ''}
          </td>
          <td>
            <div>${Ui.paymentStatusBadge(o.paymentStatus)}</div>
            <div class="small text-muted">${Ui.paymentMethodLabel(o.paymentMethod)}</div>
          </td>
          <td>${Ui.orderStatusBadge(o.status)}</td>
        </tr>`;
    }).join('');

    // Thẻ trên điện thoại (< 768px)
    elOrderCards.innerHTML = orders.map((o) => {
      const isCancelled = o.status === 'CANCELLED';
      const debt = Math.max(0, Number(o.totalAmount || 0) - Number(o.paidAmount || 0));
      return `
        <div class="mobile-card clickable-row ${isCancelled ? 'order-cancelled' : ''}" data-order-id="${o.id}">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
            <div>
              <div class="fw-bold cancel-strike">${Ui.esc(o.code)}</div>
              <div class="small text-muted">${Ui.formatDateTime(o.orderDate)} · ${Ui.esc(o.sellerName)}</div>
            </div>
            <div class="text-end flex-shrink-0">
              <div class="fw-bold text-primary money cancel-strike">${Api.money(o.totalAmount)}</div>
              ${isCancelled ? Ui.orderStatusBadge(o.status) : Ui.paymentStatusBadge(o.paymentStatus)}
            </div>
          </div>
          <div class="d-flex justify-content-between align-items-center small pt-2 mt-1 border-top">
            <span class="text-truncate me-2">Khách: <strong>${Ui.esc(o.customerName || 'Khách lẻ')}</strong></span>
            ${!isCancelled && debt > 0
              ? `<span class="text-danger fw-bold text-nowrap">Nợ: ${Api.money(debt)}</span>`
              : `<span class="text-muted text-nowrap">${Ui.paymentMethodLabel(o.paymentMethod)} ›</span>`}
          </div>
        </div>`;
    }).join('');
  }

  /**
   * Mở hộp chi tiết đơn hàng (GET /api/orders/{id}).
   *
   * @param orderId ID đơn hàng
   */
  async function openOrderDetail(orderId) {
    elDetailTitle.textContent = 'Đang tải đơn hàng…';
    elDetailBody.innerHTML = '<div class="text-center py-4 text-muted">Đang tải chi tiết đơn…</div>';
    elDetailFooter.innerHTML = '<button type="button" class="btn btn-outline-secondary ms-auto" data-bs-dismiss="modal">Đóng</button>';
    detailModal.show();

    try {
      currentOrder = await Api.get(`/api/orders/${orderId}`);
      renderOrderDetail(currentOrder);
    } catch (err) {
      elDetailBody.innerHTML = `<div class="alert alert-danger">${Ui.esc(Ui.errorMessage(err))}</div>`;
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /**
   * Vẽ toàn bộ nội dung chi tiết đơn hàng, khu vực Thu tiền nợ và nút Huỷ đơn (nếu chưa huỷ).
   */
  function renderOrderDetail(o) {
    const isCancelled = o.status === 'CANCELLED';
    const remaining = Number(o.remainingAmount || 0);

    elDetailTitle.textContent = `Đơn ${o.code}`;

    // Phần danh sách các món trong đơn
    const itemsHtml = (o.items || []).map((it) => {
      const priceEdited = Number(it.unitPrice) !== Number(it.listPrice);
      return `
        <div class="border-bottom py-2 d-flex justify-content-between align-items-start gap-2">
          <div class="min-w-0">
            <div class="fw-semibold">${Ui.esc(it.productName)}</div>
            <div class="small text-muted">
              ${Api.qty(it.quantity)} ${Ui.esc(it.unit)} × ${Api.money(it.unitPrice)}
              ${priceEdited ? `<span class="text-decoration-line-through ms-1">${Api.money(it.listPrice)}</span>` : ''}
            </div>
          </div>
          <div class="fw-bold money flex-shrink-0">${Api.money(it.lineTotal)}</div>
        </div>`;
    }).join('');

    // Form thu thêm tiền nợ (chỉ dựng sẵn khi đơn chưa huỷ và còn nợ > 0)
    const collectFormHtml = (!isCancelled && remaining > 0) ? `
      <div id="collect-debt-box" class="card border-success mt-3 d-none">
        <div class="card-body bg-success-subtle bg-opacity-25">
          <h6 class="fw-bold text-success mb-2">Thu thêm tiền nợ cho đơn ${Ui.esc(o.code)}</h6>
          <div class="mb-2">
            <div class="d-flex justify-content-between align-items-center mb-1">
              <label class="form-label fw-semibold mb-0" for="collect-extra-amount">Số tiền khách trả thêm lần này (đ)</label>
              <button type="button" class="btn btn-outline-success btn-sm" id="btn-collect-all">Trả hết nợ</button>
            </div>
            <input type="text" inputmode="numeric" class="form-control form-control-lg text-end fw-bold"
                   id="collect-extra-amount" value="${remaining}" placeholder="Nhập số tiền trả thêm">
            <div class="form-text text-end fw-semibold" id="collect-preview"></div>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold mb-1" for="collect-note">Ghi chú thu nợ (không bắt buộc)</label>
            <input type="text" class="form-control" id="collect-note" maxlength="500"
                   value="${Ui.esc(o.note || '')}" placeholder="Ví dụ: Đã trả thêm ngày…">
          </div>
          <div class="d-flex gap-2">
            <button type="button" class="btn btn-outline-secondary flex-fill" id="btn-cancel-collect">Đóng ô thu tiền</button>
            <button type="button" class="btn btn-success fw-bold flex-fill" id="btn-confirm-collect">Xác nhận thu tiền</button>
          </div>
        </div>
      </div>` : '';

    elDetailBody.innerHTML = `
      <div class="${isCancelled ? 'order-cancelled' : ''}">
        <!-- Huy hiệu trạng thái -->
        <div class="d-flex flex-wrap gap-2 mb-3">
          ${Ui.orderStatusBadge(o.status)}
          ${!isCancelled ? Ui.paymentStatusBadge(o.paymentStatus) : ''}
          <span class="badge bg-light text-dark border">${Ui.paymentMethodLabel(o.paymentMethod)}</span>
        </div>

        ${isCancelled ? '<div class="alert alert-secondary py-2 fw-semibold">Đơn hàng này đã bị huỷ và hàng đã được hoàn lại kho.</div>' : ''}

        <!-- Thông tin chung -->
        <div class="bg-light border rounded p-3 mb-3 small">
          <div class="row g-1">
            <div class="col-12 col-sm-6">Thời gian: <strong>${Ui.formatDateTime(o.orderDate)}</strong></div>
            <div class="col-12 col-sm-6">Người bán: <strong>${Ui.esc(o.sellerName)}</strong></div>
            <div class="col-12 col-sm-6">Khách hàng: <strong>${Ui.esc(o.customerName || 'Khách lẻ')}</strong></div>
            <div class="col-12 col-sm-6">SĐT khách: <strong>${Ui.esc(o.customerPhone || '-')}</strong></div>
            ${o.note ? `<div class="col-12 mt-1">Ghi chú: <strong>${Ui.esc(o.note)}</strong></div>` : ''}
          </div>
        </div>

        <!-- Danh sách món -->
        <h6 class="fw-bold mb-1">Danh sách hàng (${(o.items || []).length} món)</h6>
        <div class="mb-3">${itemsHtml}</div>

        <!-- Tổng kết tiền -->
        <div class="bg-light border rounded p-3">
          <div class="d-flex justify-content-between mb-1">
            <span>Tiền hàng:</span>
            <strong>${Api.money(o.subtotal)}</strong>
          </div>
          <div class="d-flex justify-content-between mb-1">
            <span>Giảm giá:</span>
            <strong class="text-danger">${Number(o.discountAmount) > 0 ? '− ' + Api.money(o.discountAmount) : '0 đ'}</strong>
          </div>
          <div class="d-flex justify-content-between fs-5 fw-bold border-top pt-2 mt-2">
            <span>Tổng đơn:</span>
            <span class="text-primary cancel-strike">${Api.money(o.totalAmount)}</span>
          </div>
          <div class="d-flex justify-content-between mt-1">
            <span>Khách đã trả:</span>
            <strong class="text-success">${Api.money(o.paidAmount)}</strong>
          </div>
          ${!isCancelled && remaining > 0 ? `
            <div class="d-flex justify-content-between mt-1 fs-5 fw-bold text-danger">
              <span>Còn nợ:</span>
              <span>${Api.money(remaining)}</span>
            </div>` : ''}
        </div>
      </div>
      ${collectFormHtml}
    `;

    // Chân modal: đơn CANCELLED KHÔNG có nút hành động (mục 5.3)
    if (isCancelled) {
      elDetailFooter.innerHTML = '<button type="button" class="btn btn-outline-secondary ms-auto" data-bs-dismiss="modal">Đóng</button>';
      return;
    }

    elDetailFooter.innerHTML = `
      <button type="button" class="btn btn-outline-danger owner-only-action" id="btn-cancel-order">
        Huỷ đơn
      </button>
      <div class="d-flex gap-2 ms-auto">
        ${remaining > 0 ? '<button type="button" class="btn btn-success fw-bold" id="btn-open-collect">Thu tiền</button>' : ''}
        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button>
      </div>`;

    // Gắn sự kiện cho các nút vừa tạo trong modal
    document.getElementById('btn-cancel-order')?.addEventListener('click', handleCancelOrder);

    if (remaining > 0) {
      const box = document.getElementById('collect-debt-box');
      const inputExtra = document.getElementById('collect-extra-amount');
      const previewEl = document.getElementById('collect-preview');

      const updateCollectPreview = () => {
        const extra = Ui.parseMoney(inputExtra.value, 0);
        const newTotalPaid = Number(o.paidAmount) + extra;
        const afterDebt = Number(o.totalAmount) - newTotalPaid;
        if (extra <= 0) {
          previewEl.className = 'form-text text-end text-danger fw-semibold';
          previewEl.textContent = 'Nhập số tiền trả thêm lớn hơn 0.';
        } else if (newTotalPaid > Number(o.totalAmount)) {
          previewEl.className = 'form-text text-end text-danger fw-semibold';
          previewEl.textContent = `Vượt số tiền còn nợ (${Api.money(remaining)}).`;
        } else {
          previewEl.className = 'form-text text-end text-success fw-semibold';
          previewEl.textContent = `Tổng đã trả mới: ${Api.money(newTotalPaid)} · Còn nợ sau thu: ${Api.money(afterDebt)}`;
        }
      };

      document.getElementById('btn-open-collect').addEventListener('click', () => {
        box.classList.remove('d-none');
        updateCollectPreview();
        box.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
        inputExtra.focus();
      });
      document.getElementById('btn-cancel-collect').addEventListener('click', () => {
        box.classList.add('d-none');
      });
      document.getElementById('btn-collect-all').addEventListener('click', () => {
        inputExtra.value = String(remaining);
        updateCollectPreview();
      });
      inputExtra.addEventListener('input', updateCollectPreview);
      document.getElementById('btn-confirm-collect').addEventListener('click', submitCollectDebt);
    }
  }

  /**
   * Gửi PATCH /api/orders/{id}/payment để thu nợ.
   * LƯU Ý QUAN TRỌNG (mục 4.7): backend nhận paidAmount = TỔNG số tiền khách đã trả từ đầu tới giờ,
   * nên ta lấy (currentOrder.paidAmount + số tiền trả thêm lần này).
   */
  async function submitCollectDebt() {
    if (!currentOrder) return;
    const inputExtra = document.getElementById('collect-extra-amount');
    const inputNote = document.getElementById('collect-note');
    const extra = Ui.parseMoney(inputExtra.value, 0);
    const remaining = Number(currentOrder.remainingAmount || 0);

    if (extra <= 0) {
      Ui.toast('Vui lòng nhập số tiền khách trả thêm lớn hơn 0.', 'warning');
      inputExtra.focus();
      return;
    }
    if (extra > remaining) {
      Ui.toast(`Số tiền trả thêm không được vượt quá số còn nợ (${Api.money(remaining)}).`, 'danger');
      inputExtra.focus();
      return;
    }

    const newTotalPaid = Number(currentOrder.paidAmount) + extra;
    const btn = document.getElementById('btn-confirm-collect');
    btn.disabled = true;
    try {
      currentOrder = await Api.patch(`/api/orders/${currentOrder.id}/payment`, {
        paidAmount: newTotalPaid,
        note: inputNote.value.trim() || null,
      });
      Ui.toast(`Đã thu thêm ${Api.money(extra)} cho đơn ${currentOrder.code}.`, 'success');
      renderOrderDetail(currentOrder);
      await loadOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
      if (err.code === 'ORDER_CANCELLED') {
        await openOrderDetail(currentOrder.id);
        await loadOrders();
      }
    } finally {
      btn.disabled = false;
    }
  }

  /**
   * Huỷ đơn hàng đã hoàn thành (POST /api/orders/{id}/cancel).
   * BẮT BUỘC hỏi xác nhận 2 LẦN và ghi rõ "hàng sẽ được trả lại kho" theo mục 5.3.
   */
  async function handleCancelOrder() {
    if (!currentOrder) return;

    // Bước 1: Hỏi xác nhận lần 1
    const ok1 = await Ui.confirmModal({
      title: `Huỷ đơn ${currentOrder.code}? (Bước 1/2)`,
      message: `Bạn có chắc muốn huỷ đơn ${currentOrder.code} (tổng ${Api.money(currentOrder.totalAmount)})?\n\nLưu ý: Toàn bộ hàng trong đơn sẽ được trả lại kho.`,
      confirmText: 'Tiếp tục huỷ',
      cancelText: 'Giữ lại đơn',
      confirmClass: 'btn-warning',
    });
    if (!ok1) return;

    // Bước 2: Hỏi xác nhận lần 2 (lần cuối)
    const ok2 = await Ui.confirmModal({
      title: `Xác nhận lần cuối huỷ đơn ${currentOrder.code} (Bước 2/2)`,
      message: 'Thao tác huỷ đơn KHÔNG THỂ hoàn tác.\nHàng sẽ được trả lại kho và doanh thu đơn này sẽ bị trừ khỏi báo cáo.\n\nBạn chắc chắn muốn huỷ đơn này?',
      confirmText: 'Xác nhận huỷ đơn',
      cancelText: 'Quay lại',
      confirmClass: 'btn-danger',
    });
    if (!ok2) return;

    // Bước 3: Gọi API huỷ đơn và tải lại giao diện
    try {
      currentOrder = await Api.post(`/api/orders/${currentOrder.id}/cancel`);
      Ui.toast(`Đã huỷ đơn ${currentOrder.code} và hoàn lại tồn kho.`, 'success', 4500);
      renderOrderDetail(currentOrder);
      await loadOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
      if (err.code === 'ORDER_CANCELLED') {
        await openOrderDetail(currentOrder.id);
        await loadOrders();
      }
    }
  }

  // ==================== GẮN SỰ KIỆN ====================

  elFilterForm.addEventListener('submit', (e) => {
    e.preventDefault();
    loadOrders();
  });

  // Nút nhanh "Đơn hôm nay": tắt unpaidOnly và đặt ngày từ/đến = hôm nay
  document.getElementById('btn-quick-today').addEventListener('click', () => {
    const today = Ui.toIsoDate();
    unpaidOnlyMode = false;
    elFrom.value = today;
    elTo.value = today;
    elPayStatus.value = '';
    syncUnpaidUi();
    loadOrders();
  });

  // Nút nhanh "Đơn còn nợ": bật unpaidOnly=true và đặt khoảng ngày 3 tháng gần nhất (mục 5.3)
  elBtnQuickUnpaid.addEventListener('click', () => {
    unpaidOnlyMode = true;
    elFrom.value = monthsAgoIso(3);
    elTo.value = Ui.toIsoDate();
    elPayStatus.value = '';
    syncUnpaidUi();
    loadOrders();
  });

  document.getElementById('btn-exit-unpaid').addEventListener('click', () => {
    unpaidOnlyMode = false;
    syncUnpaidUi();
    loadOrders();
  });

  // Bấm vào dòng bảng hoặc thẻ đơn hàng -> mở chi tiết
  [elOrderRows, elOrderCards].forEach((container) => {
    container.addEventListener('click', (e) => {
      const target = e.target.closest('[data-order-id]');
      if (!target) return;
      openOrderDetail(Number(target.dataset.orderId));
    });
  });

  // ==================== KHỞI CHẠY TRANG ====================
  async function init() {
    const today = Ui.toIsoDate();
    elFrom.value = today;
    elTo.value = today;
    syncUnpaidUi();

    try {
      await Ui.initSellerSelect(elSeller, { includeAllOption: true, rememberLast: false });
      await loadOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
