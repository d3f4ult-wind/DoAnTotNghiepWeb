/**
 * FILE: static/js/orders.js
 * THUỘC MODULE: Đơn hàng (lịch sử đơn, chi tiết đơn, thu nợ, huỷ đơn).
 * AI GỌI NÓ: static/orders.html.
 *
 * CÔNG DỤNG (cập nhật D15 – mục 4.6, 4.7, 5.3 & mục 7 #3):
 * - Lọc đơn theo ngày, người bán (GET /api/sellers), trạng thái thanh toán, và nút nhanh "Đơn còn nợ" (unpaidOnly=true).
 * - F18 (03/12/2026): lọc theo SẢN PHẨM – ô gợi ý lấy từ GET /api/products, gửi productId cho GET /api/orders.
 *   Khi chọn sản phẩm mà khoảng ngày chỉ có 1 ngày, tự mở rộng "Từ ngày" về 3 tháng trước (tra lịch sử thường cần dài).
 * - Xem chi tiết đơn (GET /api/orders/{id}) & thu tiền nợ (PATCH /api/orders/{id}/payment gửi TỔNG đã trả).
 * - Nút "Huỷ đơn" CHỈ hiện với vai trò OWNER; hỏi xác nhận 2 lần ghi rõ hàng sẽ được trả lại kho.
 */
(() => {
  let isOwner = false;
  let orders = [];
  let unpaidOnlyMode = false;
  let currentOrder = null;

  const elFrom = document.getElementById('filter-from');
  const elTo = document.getElementById('filter-to');
  const elSeller = document.getElementById('filter-seller');
  const elPayStatus = document.getElementById('filter-pay-status');
  const elProduct = document.getElementById('filter-product');
  const elProductOptions = document.getElementById('filter-product-options');
  // Bảng tra "chữ hiện trong ô" -> id sản phẩm (datalist chỉ trả về chữ, không trả về id).
  const productIdByLabel = new Map();
  const elFilterForm = document.getElementById('orders-filter-form');
  const elUnpaidNotice = document.getElementById('unpaid-mode-notice');
  const elBtnQuickUnpaid = document.getElementById('btn-quick-unpaid');

  const elStatCount = document.getElementById('stat-count');
  const elStatTotal = document.getElementById('stat-total');
  const elStatDebt = document.getElementById('stat-debt');
  const elOrderRows = document.getElementById('order-rows');
  const elOrderCards = document.getElementById('order-cards');

  const detailModal = new bootstrap.Modal(document.getElementById('orderDetailModal'));
  const elDetailTitle = document.getElementById('orderDetailTitle');
  const elDetailBody = document.getElementById('order-detail-body');
  const elDetailFooter = document.getElementById('order-detail-footer');

  function monthsAgoIso(months) {
    const d = new Date();
    d.setMonth(d.getMonth() - months);
    return Ui.toIsoDate(d);
  }

  function syncUnpaidUi() {
    elUnpaidNotice.classList.toggle('d-none', !unpaidOnlyMode);
    elBtnQuickUnpaid.classList.toggle('btn-danger', unpaidOnlyMode);
    elBtnQuickUnpaid.classList.toggle('btn-warning', !unpaidOnlyMode);
    elPayStatus.disabled = unpaidOnlyMode;
  }

  /** Nhãn của một sản phẩm trong ô gợi ý, ví dụ "SP004 – Co PPR D20". */
  function productLabel(p) {
    return (p.code ? p.code + ' – ' : '') + p.name;
  }

  /** F18: nạp danh sách sản phẩm vào ô gợi ý (datalist). Gọi 1 lần khi mở trang. */
  async function loadProductOptions() {
    const products = await Api.get('/api/products');
    productIdByLabel.clear();
    elProductOptions.innerHTML = products.map((p) => {
      const label = productLabel(p);
      productIdByLabel.set(label, p.id);
      return `<option value="${Ui.esc(label)}"></option>`;
    }).join('');
  }

  /**
   * Đọc ô "Sản phẩm": trống -> null (mọi sản phẩm); khớp gợi ý -> id; gõ linh tinh -> undefined (báo lỗi).
   */
  function selectedProductId() {
    const text = elProduct.value.trim();
    if (!text) return null;
    return productIdByLabel.get(text);
  }

  async function loadOrders() {
    if (elFrom.value && elTo.value && elTo.value < elFrom.value) {
      Ui.toast('Ngày kết thúc không được nhỏ hơn ngày bắt đầu.', 'warning');
      return;
    }
    const productId = selectedProductId();
    if (productId === undefined) {
      Ui.toast('Hãy chọn sản phẩm trong danh sách gợi ý (hoặc xoá trống ô Sản phẩm).', 'warning');
      elProduct.focus();
      return;
    }

    const params = new URLSearchParams();
    if (elFrom.value) params.set('from', elFrom.value);
    if (elTo.value) params.set('to', elTo.value);
    if (elSeller.value) params.set('sellerId', elSeller.value);
    if (productId) params.set('productId', productId);
    if (unpaidOnlyMode) params.set('unpaidOnly', 'true');
    else if (elPayStatus.value) params.set('paymentStatus', elPayStatus.value);

    elOrderRows.innerHTML = '<tr><td colspan="8" class="text-center py-4 text-muted">Đang tải danh sách đơn…</td></tr>';
    elOrderCards.innerHTML = '<div class="text-center py-4 text-muted">Đang tải danh sách đơn…</div>';

    try {
      orders = await Api.get('/api/orders?' + params.toString());
      renderOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  function renderOrders() {
    const completed = orders.filter((o) => o.status === 'COMPLETED');
    const totalSales = completed.reduce((s, o) => s + Number(o.totalAmount || 0), 0);
    const totalDebt = completed.reduce((s, o) => s + Math.max(0, Number(o.totalAmount || 0) - Number(o.paidAmount || 0)), 0);

    elStatCount.textContent = String(orders.length);
    elStatTotal.textContent = Api.money(totalSales);
    elStatDebt.textContent = Api.money(totalDebt);

    if (orders.length === 0) {
      const empty = '<div class="text-center py-4 text-muted">Không có đơn hàng nào khớp bộ lọc.</div>';
      elOrderRows.innerHTML = `<tr><td colspan="8">${empty}</td></tr>`;
      elOrderCards.innerHTML = `<div class="card">${empty}</div>`;
      return;
    }

    elOrderRows.innerHTML = orders.map((o) => {
      const isCancelled = o.status === 'CANCELLED';
      const debt = Math.max(0, Number(o.totalAmount || 0) - Number(o.paidAmount || 0));
      return `
        <tr class="clickable-row ${isCancelled ? 'order-cancelled' : ''}" data-order-id="${o.id}">
          <td class="fw-bold cancel-strike">${Ui.esc(o.code)}</td>
          <td class="text-nowrap">${Ui.formatDateTime(o.orderDate)}</td>
          <td>${Ui.esc(o.sellerName)}</td>
          <td>${Ui.esc(o.customerName || 'Khách lẻ')}</td>
          <td class="money fw-bold text-primary cancel-strike">${Api.money(o.totalAmount)}</td>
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

  function renderOrderDetail(o) {
    const isCancelled = o.status === 'CANCELLED';
    const remaining = Number(o.remainingAmount || 0);
    elDetailTitle.textContent = `Đơn ${o.code}`;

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

    const collectFormHtml = (!isCancelled && remaining > 0) ? `
      <div id="collect-debt-box" class="card border-success mt-3 d-none">
        <div class="card-body" style="background: var(--brand-accent-soft);">
          <h6 class="fw-bold text-success mb-2"><i class="bi bi-cash-coin me-1"></i>Thu thêm tiền nợ – ${Ui.esc(o.code)}</h6>
          <div class="mb-2">
            <div class="d-flex justify-content-between align-items-center mb-1 gap-2">
              <label class="form-label fw-semibold mb-0" for="collect-extra-amount">Số tiền khách trả thêm (đ)</label>
              <button type="button" class="btn btn-outline-success btn-sm" id="btn-collect-all">Trả hết nợ</button>
            </div>
            <input type="text" inputmode="numeric" class="form-control form-control-lg text-end fw-bold"
                   id="collect-extra-amount" value="${remaining}" placeholder="Nhập số tiền trả thêm">
            <div class="form-text text-end fw-semibold" id="collect-preview"></div>
          </div>
          <div class="mb-3">
            <label class="form-label fw-semibold mb-1" for="collect-note">Ghi chú thu nợ (không bắt buộc)</label>
            <input type="text" class="form-control" id="collect-note" maxlength="500"
                   value="${Ui.esc(o.note || '')}" placeholder="Ví dụ: Đã trả hết ngày…">
          </div>
          <div class="d-flex gap-2">
            <button type="button" class="btn btn-outline-secondary flex-fill" id="btn-cancel-collect">Đóng ô thu</button>
            <button type="button" class="btn btn-success fw-bold flex-fill" id="btn-confirm-collect">Xác nhận thu tiền</button>
          </div>
        </div>
      </div>` : '';

    elDetailBody.innerHTML = `
      <div class="${isCancelled ? 'order-cancelled' : ''}">
        <div class="d-flex flex-wrap gap-2 mb-3">
          ${Ui.orderStatusBadge(o.status)}
          ${!isCancelled ? Ui.paymentStatusBadge(o.paymentStatus) : ''}
          <span class="badge bg-light text-dark border">${Ui.paymentMethodLabel(o.paymentMethod)}</span>
        </div>

        ${isCancelled ? '<div class="alert alert-secondary py-2 fw-semibold">Đơn hàng này đã bị huỷ và hàng đã được hoàn lại kho.</div>' : ''}

        <div class="bg-light border rounded-3 p-3 mb-3 small">
          <div class="row g-1">
            <div class="col-12 col-sm-6">Thời gian: <strong>${Ui.formatDateTime(o.orderDate)}</strong></div>
            <div class="col-12 col-sm-6">Người bán: <strong>${Ui.esc(o.sellerName)}</strong></div>
            <div class="col-12 col-sm-6">Khách hàng: <strong>${Ui.esc(o.customerName || 'Khách lẻ')}</strong></div>
            <div class="col-12 col-sm-6">SĐT khách: <strong>${Ui.esc(o.customerPhone || '-')}</strong></div>
            ${o.note ? `<div class="col-12 mt-1">Ghi chú: <strong>${Ui.esc(o.note)}</strong></div>` : ''}
          </div>
        </div>

        <h6 class="fw-bold mb-1">Danh sách hàng (${(o.items || []).length} món)</h6>
        <div class="mb-3">${itemsHtml}</div>

        <div class="rounded-3 p-3" style="background: var(--brand-primary-soft); border: 1px solid #c7ddf2;">
          <div class="d-flex justify-content-between mb-1">
            <span>Tiền hàng:</span>
            <strong>${Api.money(o.subtotal)}</strong>
          </div>
          <div class="d-flex justify-content-between mb-1">
            <span>Giảm giá:</span>
            <strong class="text-danger">${Number(o.discountAmount) > 0 ? '− ' + Api.money(o.discountAmount) : '0 đ'}</strong>
          </div>
          <div class="d-flex justify-content-between fs-5 fw-bold border-top pt-2 mt-2" style="border-color: #c7ddf2 !important;">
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
      ${collectFormHtml}`;

    if (isCancelled) {
      elDetailFooter.innerHTML = '<button type="button" class="btn btn-outline-secondary ms-auto" data-bs-dismiss="modal">Đóng</button>';
      return;
    }

    // D15: chỉ OWNER thấy nút Huỷ đơn (mục 7 #3)
    elDetailFooter.innerHTML = `
      ${isOwner ? '<button type="button" class="btn btn-outline-danger" id="btn-cancel-order"><i class="bi bi-x-octagon"></i><span>Huỷ đơn</span></button>' : ''}
      <div class="d-flex gap-2 ms-auto">
        ${remaining > 0 ? '<button type="button" class="btn btn-success fw-bold" id="btn-open-collect"><i class="bi bi-cash-coin"></i><span>Thu tiền</span></button>' : ''}
        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button>
      </div>`;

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
      document.getElementById('btn-cancel-collect').addEventListener('click', () => box.classList.add('d-none'));
      document.getElementById('btn-collect-all').addEventListener('click', () => {
        inputExtra.value = String(remaining);
        updateCollectPreview();
      });
      inputExtra.addEventListener('input', updateCollectPreview);
      document.getElementById('btn-confirm-collect').addEventListener('click', submitCollectDebt);
    }
  }

  /** Gửi PATCH /api/orders/{id}/payment với paidAmount = TỔNG đã trả (mục 4.7). */
  async function submitCollectDebt() {
    if (!currentOrder) return;
    const inputExtra = document.getElementById('collect-extra-amount');
    const inputNote = document.getElementById('collect-note');
    // Kiểm tra chặt (D22): gõ chữ / số lẻ -> báo lỗi dưới ô thay vì âm thầm bỏ ký tự.
    const check = Ui.checkMoney(inputExtra.value, 'Số tiền trả thêm', { positive: true });
    Ui.setFieldError(inputExtra, check.error);
    if (check.error) {
      inputExtra.focus();
      return;
    }
    const extra = check.value;
    const remaining = Number(currentOrder.remainingAmount || 0);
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
      // Đơn vừa bị huỷ / vừa được máy khác thu tiền -> tải lại để thấy số mới nhất.
      if (['ORDER_CANCELLED', 'INVALID_PAYMENT', 'CONCURRENT_UPDATE'].includes(err.code)) {
        await openOrderDetail(currentOrder.id);
        await loadOrders();
      }
    } finally {
      btn.disabled = false;
    }
  }

  /** Huỷ đơn hàng (CHỈ OWNER): bắt buộc hỏi xác nhận 2 lần, ghi rõ hàng sẽ được trả lại kho (mục 5.3). */
  async function handleCancelOrder() {
    if (!currentOrder || !isOwner) return;

    const ok1 = await Ui.confirmModal({
      title: `Huỷ đơn ${currentOrder.code}? (Bước 1/2)`,
      message: `Bạn có chắc muốn huỷ đơn ${currentOrder.code} (tổng ${Api.money(currentOrder.totalAmount)})?\n\nLưu ý: Hàng trong đơn sẽ được trả lại kho.`,
      confirmText: 'Tiếp tục huỷ',
      cancelText: 'Giữ lại đơn',
      confirmClass: 'btn-warning',
    });
    if (!ok1) return;

    const ok2 = await Ui.confirmModal({
      title: `Xác nhận lần cuối huỷ đơn ${currentOrder.code} (Bước 2/2)`,
      message: 'Thao tác huỷ đơn KHÔNG THỂ hoàn tác.\nToàn bộ hàng trong đơn sẽ được trả lại kho và trừ khỏi doanh thu.'
        // Khách đã trả tiền: nhắc hoàn tiền (hệ thống không tự ghi khoản hoàn – chủ tự trả lại khách).
        + (Number(currentOrder.paidAmount) > 0
          ? `\n\n⚠ Khách đã trả ${Api.money(currentOrder.paidAmount)} cho đơn này – nhớ HOÀN LẠI TIỀN cho khách.`
          : '')
        + '\n\nBạn chắc chắn muốn huỷ đơn này?',
      confirmText: 'Xác nhận huỷ đơn',
      cancelText: 'Quay lại',
      confirmClass: 'btn-danger',
    });
    if (!ok2) return;

    try {
      currentOrder = await Api.post(`/api/orders/${currentOrder.id}/cancel`);
      Ui.toast(`Đã huỷ đơn ${currentOrder.code} và hoàn lại kho.`, 'success', 4200);
      renderOrderDetail(currentOrder);
      await loadOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
      // Đơn đã bị huỷ ở máy khác trước đó -> tải lại cho đúng trạng thái.
      if (err.code === 'ORDER_CANCELLED') {
        await openOrderDetail(currentOrder.id);
        await loadOrders();
      }
    }
  }

  // ==================== GẮN SỰ KIỆN ====================
  elFilterForm.addEventListener('submit', (e) => { e.preventDefault(); loadOrders(); });

  // F18: chọn xong một sản phẩm trong gợi ý -> nếu đang xem 1 ngày thì mở rộng về 3 tháng rồi lọc luôn.
  elProduct.addEventListener('change', () => {
    const productId = selectedProductId();
    if (productId === undefined) return;               // đang gõ dở, chưa chọn
    if (productId && elFrom.value === elTo.value) {
      elFrom.value = monthsAgoIso(3);
      elTo.value = Ui.toIsoDate();
    }
    loadOrders();
  });

  document.getElementById('btn-quick-today').addEventListener('click', () => {
    const today = Ui.toIsoDate();
    unpaidOnlyMode = false;
    elFrom.value = today;
    elTo.value = today;
    elPayStatus.value = '';
    syncUnpaidUi();
    loadOrders();
  });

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

  [elOrderRows, elOrderCards].forEach((container) => {
    container.addEventListener('click', (e) => {
      const target = e.target.closest('[data-order-id]');
      if (target) openOrderDetail(Number(target.dataset.orderId));
    });
  });

  // ==================== KHỞI CHẠY ====================
  async function init() {
    const me = await Ui.ready();
    if (me.role === 'ADMIN') return;
    isOwner = me.role === 'OWNER';

    const today = Ui.toIsoDate();
    elFrom.value = today;
    elTo.value = today;
    syncUnpaidUi();

    try {
      await Ui.initSellerFilterSelect(elSeller);
      await loadProductOptions();
      await loadOrders();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
