/**
 * FILE: static/js/inventory.js
 * THUỘC MODULE: Kho (Hàng sắp hết / hết, Nhập hàng, Kiểm kê & Sổ kho).
 * AI GỌI NÓ: static/inventory.html.
 *
 * CÔNG DỤNG (cập nhật phân quyền D15 – mục 4.8, 5.2 & mục 7 #3):
 * - OWNER + STAFF: xem hàng sắp hết, lập phiếu nhập hàng, xem 50 phiếu nhập gần nhất.
 * - CHỈ OWNER: kiểm kê điều chỉnh tồn kho và xem sổ kho (tab Kiểm kê ẩn với STAFF).
 * - (05/12/2026 – D22) Số lượng / giá nhập / số đếm kiểm kê kiểm tra CHẶT (Ui.checkQty / checkMoney):
 *   gõ sai -> ô đỏ + câu lỗi, không gửi. Backend còn chặn sản phẩm đã ngừng kinh doanh và NPP đã ngừng hợp tác.
 */
(() => {
  let isOwner = false;
  let lowStockList = [];
  let recSearchResults = [];
  let receiptItems = [];
  let adjSearchResults = [];
  let selectedAdjProduct = null;

  let recSearchTimer = null;
  let adjSearchTimer = null;

  const elBadgeLow = document.getElementById('badge-low-count');
  const elLowRows = document.getElementById('low-stock-rows');
  const elLowCards = document.getElementById('low-stock-cards');

  const elRecSearchQ = document.getElementById('rec-search-q');
  const elRecSearchStatus = document.getElementById('rec-search-status');
  const elRecSearchResults = document.getElementById('rec-search-results');
  const elRecSupplier = document.getElementById('rec-supplier');
  const elRecNote = document.getElementById('rec-note');
  const elRecUpdateCost = document.getElementById('rec-update-cost');
  const elRecItems = document.getElementById('rec-items');
  const elRecItemCount = document.getElementById('rec-item-count');
  const elRecTotal = document.getElementById('rec-total');
  const elBtnSubmitReceipt = document.getElementById('btn-submit-receipt');
  const elHistoryRows = document.getElementById('receipt-history-rows');
  const elHistoryCards = document.getElementById('receipt-history-cards');

  const elAdjSearchQ = document.getElementById('adj-search-q');
  const elAdjSearchStatus = document.getElementById('adj-search-status');
  const elAdjSearchResults = document.getElementById('adj-search-results');
  const elAdjPanelEmpty = document.getElementById('adj-panel-empty');
  const elAdjPanelActive = document.getElementById('adj-panel-active');
  const elAdjProdName = document.getElementById('adj-prod-name');
  const elAdjProdMeta = document.getElementById('adj-prod-meta');
  const elAdjSystemQty = document.getElementById('adj-system-qty');
  const elAdjDiffPreview = document.getElementById('adj-diff-preview');
  const elAdjForm = document.getElementById('adj-form');
  const elAdjActualQty = document.getElementById('adj-actual-qty');
  const elAdjNote = document.getElementById('adj-note');
  const elBtnSubmitAdjust = document.getElementById('btn-submit-adjust');
  const elMovementsCard = document.getElementById('movements-card');
  const elMovementsTitle = document.getElementById('movements-prod-title');
  const elMovementsRows = document.getElementById('movements-rows');
  const elMovementsCards = document.getElementById('movements-cards');

  // ==================== TAB 1: HÀNG SẮP HẾT / HẾT ====================
  async function loadLowStock() {
    try {
      lowStockList = await Api.get('/api/inventory/low-stock');
      elBadgeLow.textContent = String(lowStockList.length);
      renderLowStock();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  function renderLowStock() {
    if (lowStockList.length === 0) {
      const okHtml = '<div class="text-center py-4 text-success fw-semibold"><i class="bi bi-check-circle-fill me-2"></i>Tất cả mặt hàng đều đang còn đủ tồn kho.</div>';
      elLowRows.innerHTML = `<tr><td colspan="7">${okHtml}</td></tr>`;
      elLowCards.innerHTML = `<div class="card">${okHtml}</div>`;
      return;
    }

    elLowRows.innerHTML = lowStockList.map((p) => {
      const rowCls = p.stockStatus === 'OUT' ? 'table-danger' : 'table-warning';
      return `
        <tr class="${rowCls}">
          <td>
            <div class="fw-bold">${Ui.esc(p.name)}</div>
            <div class="small text-muted">${Ui.esc(p.code || '')}</div>
          </td>
          <td>${Ui.esc(p.categoryName)}</td>
          <td>${Ui.esc(p.supplierName || '-')}</td>
          <td class="money fw-bold">${Api.qty(p.stockQty)} ${Ui.esc(p.unit)}</td>
          <td class="money">${Api.qty(p.lowStockThreshold)} ${Ui.esc(p.unit)}</td>
          <td>${Ui.stockBadge(p.stockStatus)}</td>
          <td class="text-end">
            <button type="button" class="btn btn-success btn-sm fw-semibold" data-quick-import="${p.id}">
              <i class="bi bi-box-arrow-in-down"></i>
              <span>Nhập hàng</span>
            </button>
          </td>
        </tr>`;
    }).join('');

    elLowCards.innerHTML = lowStockList.map((p) => {
      const cardCls = p.stockStatus === 'OUT' ? 'row-out' : 'row-low';
      return `
        <div class="mobile-card ${cardCls}">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(p.name)}</div>
              <div class="small text-muted">${Ui.esc(p.categoryName)}${p.supplierName ? ' · ' + Ui.esc(p.supplierName) : ''}</div>
            </div>
            <div class="flex-shrink-0">${Ui.stockBadge(p.stockStatus)}</div>
          </div>
          <div class="d-flex justify-content-between align-items-center gap-2 pt-2 border-top">
            <div class="small">
              Tồn: <strong class="text-danger">${Api.qty(p.stockQty)}</strong> / ngưỡng ${Api.qty(p.lowStockThreshold)} ${Ui.esc(p.unit)}
            </div>
            <button type="button" class="btn btn-success btn-sm fw-semibold" data-quick-import="${p.id}">Nhập hàng</button>
          </div>
        </div>`;
    }).join('');
  }

  // ==================== TAB 2: NHẬP HÀNG ====================
  async function loadSuppliers() {
    const suppliers = await Api.get('/api/suppliers');
    elRecSupplier.innerHTML = '<option value="">-- Không chọn --</option>' +
      suppliers.map((s) => `<option value="${s.id}">${Ui.esc(s.name)}</option>`).join('');
  }

  async function searchForReceipt() {
    const q = elRecSearchQ.value.trim();
    const url = '/api/products' + (q ? '?q=' + encodeURIComponent(q) : '');
    try {
      recSearchResults = await Api.get(url);
      elRecSearchStatus.textContent = recSearchResults.length
        ? `${recSearchResults.length} sản phẩm · Bấm để thêm vào phiếu nhập:`
        : 'Không tìm thấy sản phẩm phù hợp.';
      elRecSearchResults.innerHTML = recSearchResults.map((p) => `
        <div class="search-result-item ${p.stockStatus === 'OUT' ? 'stock-out' : (p.stockStatus === 'LOW' ? 'stock-low' : '')}"
             role="button" tabindex="0" data-rec-add="${p.id}">
          <div class="d-flex justify-content-between align-items-start gap-2">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(p.name)}</div>
              <div class="small text-muted">
                Tồn: ${Api.qty(p.stockQty)} ${Ui.esc(p.unit)}
                ${isOwner ? ' · Giá nhập gần nhất: ' + Api.money(p.costPrice) : ''}
              </div>
            </div>
            <div class="flex-shrink-0">${Ui.stockBadge(p.stockStatus)}</div>
          </div>
        </div>`).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  function addProductToReceipt(product) {
    if (!product) return;
    const existing = receiptItems.find((i) => i.productId === product.id);
    if (existing) {
      existing.quantity = Math.round((Number(existing.quantity) + 1) * 100) / 100;
    } else {
      receiptItems.push({
        productId: product.id,
        name: product.name,
        unit: product.unit,
        quantity: 1,
        costPrice: Number(product.costPrice || 0),
        supplierId: product.supplierId || null,
      });
    }
    if (!elRecSupplier.value && product.supplierId) elRecSupplier.value = String(product.supplierId);
    renderReceiptItems();
    Ui.toast(`Đã thêm "${product.name}" vào phiếu nhập`, 'info', 1500);
  }

  function renderReceiptItems() {
    elRecItemCount.textContent = `${receiptItems.length} mặt hàng`;
    if (receiptItems.length === 0) {
      elRecItems.innerHTML = `
        <div class="text-center text-muted py-4 border rounded-3 bg-light">
          Chưa có hàng trong phiếu nhập. Bấm chọn sản phẩm bên cạnh (hoặc bấm "Nhập hàng" ở tab Hàng sắp hết).
        </div>`;
      elRecTotal.textContent = '0 đ';
      return;
    }

    elRecItems.innerHTML = receiptItems.map((item, idx) => {
      const sub = Math.round(Number(item.quantity || 0) * Number(item.costPrice || 0));
      return `
        <div class="border rounded-3 p-2 bg-white">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
            <div class="fw-bold">${Ui.esc(item.name)} <span class="small fw-normal text-muted">(${Ui.esc(item.unit)})</span></div>
            <button type="button" class="btn btn-outline-danger btn-sm flex-shrink-0" data-rec-remove="${idx}">Xoá</button>
          </div>
          <div class="row g-2">
            <div class="col-6">
              <label class="small text-muted mb-1">Số lượng nhập</label>
              <input type="text" inputmode="decimal" class="form-control text-end fw-bold"
                     data-rec-qty="${idx}" value="${Number.isFinite(item.quantity) ? item.quantity : ''}">
            </div>
            <div class="col-6">
              <label class="small text-muted mb-1">Giá nhập (đ)</label>
              <input type="text" inputmode="numeric" class="form-control text-end"
                     data-rec-cost="${idx}" value="${Number.isFinite(item.costPrice) ? item.costPrice : ''}">
            </div>
          </div>
          <div class="d-flex justify-content-between align-items-center mt-2 pt-2 border-top">
            <span class="small text-muted">Thành tiền nhập:</span>
            <strong class="text-success money" data-rec-sub="${idx}">${Api.money(sub)}</strong>
          </div>
        </div>`;
    }).join('');

    updateReceiptTotal();
  }

  function updateReceiptTotal() {
    const total = receiptItems.reduce(
      (sum, item) => sum + Math.round(Number(item.quantity || 0) * Number(item.costPrice || 0)),
      0
    );
    elRecTotal.textContent = Api.money(total);
  }

  async function submitReceipt() {
    if (receiptItems.length === 0) {
      Ui.toast('Phiếu nhập đang trống. Vui lòng thêm ít nhất 1 sản phẩm.', 'warning');
      return;
    }
    for (const item of receiptItems) {
      if (!Number.isFinite(item.quantity) || item.quantity <= 0) {
        Ui.toast(`Số lượng nhập của "${item.name}" không hợp lệ (phải là số > 0, tối đa 2 chữ số lẻ).`, 'warning');
        return;
      }
      if (!Number.isFinite(item.costPrice) || item.costPrice < 0) {
        Ui.toast(`Giá nhập của "${item.name}" không hợp lệ (chỉ chữ số, không có số lẻ).`, 'warning');
        return;
      }
    }

    const body = {
      supplierId: elRecSupplier.value ? Number(elRecSupplier.value) : null,
      note: elRecNote.value.trim() || null,
      updateCostPrice: elRecUpdateCost.checked,
      items: receiptItems.map((i) => ({
        productId: i.productId,
        quantity: Number(i.quantity),
        costPrice: Number(i.costPrice),
      })),
    };

    elBtnSubmitReceipt.disabled = true;
    try {
      const res = await Api.post('/api/inventory/receipts', body);
      Ui.toast(`Đã lưu phiếu nhập ${res.code} (${Api.money(res.totalAmount)})`, 'success', 4200);
      receiptItems = [];
      elRecNote.value = '';
      renderReceiptItems();
      const jobs = [loadRecentReceipts(), loadLowStock(), searchForReceipt()];
      if (isOwner) jobs.push(searchForAdjust());
      await Promise.all(jobs);
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      elBtnSubmitReceipt.disabled = false;
    }
  }

  async function loadRecentReceipts() {
    try {
      const list = await Api.get('/api/inventory/receipts');
      if (list.length === 0) {
        elHistoryRows.innerHTML = '<tr><td colspan="5" class="text-center py-3 text-muted">Chưa có phiếu nhập nào.</td></tr>';
        elHistoryCards.innerHTML = '<div class="text-center py-3 text-muted">Chưa có phiếu nhập nào.</div>';
        return;
      }
      elHistoryRows.innerHTML = list.map((r) => `
        <tr>
          <td class="fw-bold">${Ui.esc(r.code)}</td>
          <td>${Ui.formatDateTime(r.receiptDate)}</td>
          <td>${Ui.esc(r.supplierName || 'Không ghi NPP')}</td>
          <td class="money">${r.itemCount} món</td>
          <td class="money fw-bold text-success">${Api.money(r.totalAmount)}</td>
        </tr>`).join('');

      elHistoryCards.innerHTML = list.map((r) => `
        <div class="mobile-card">
          <div class="d-flex justify-content-between align-items-start gap-2">
            <div>
              <div class="fw-bold">${Ui.esc(r.code)}</div>
              <div class="small text-muted">${Ui.formatDateTime(r.receiptDate)}</div>
            </div>
            <div class="fw-bold text-success money">${Api.money(r.totalAmount)}</div>
          </div>
          <div class="small text-muted mt-1">NPP: ${Ui.esc(r.supplierName || 'Không ghi')} · ${r.itemCount} mặt hàng</div>
        </div>`).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== TAB 3: KIỂM KÊ & SỔ KHO (CHỈ OWNER) ====================
  async function searchForAdjust() {
    if (!isOwner) return;
    const q = elAdjSearchQ.value.trim();
    const url = '/api/products' + (q ? '?q=' + encodeURIComponent(q) : '');
    try {
      adjSearchResults = await Api.get(url);
      elAdjSearchStatus.textContent = adjSearchResults.length
        ? `${adjSearchResults.length} sản phẩm · Bấm chọn để kiểm kê:`
        : 'Không tìm thấy sản phẩm phù hợp.';
      elAdjSearchResults.innerHTML = adjSearchResults.map((p) => {
        const activeCls = selectedAdjProduct && selectedAdjProduct.id === p.id ? 'border-primary border-2' : '';
        return `
          <div class="search-result-item ${activeCls}" role="button" tabindex="0" data-adj-select="${p.id}">
            <div class="d-flex justify-content-between align-items-start gap-2">
              <div class="min-w-0">
                <div class="fw-bold">${Ui.esc(p.name)}</div>
                <div class="small text-muted">${Ui.esc(p.categoryName)} · ĐVT: ${Ui.esc(p.unit)}</div>
              </div>
              <div class="text-end flex-shrink-0">
                <div class="fw-bold">${Api.qty(p.stockQty)} ${Ui.esc(p.unit)}</div>
                ${Ui.stockBadge(p.stockStatus)}
              </div>
            </div>
          </div>`;
      }).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  function selectAdjustProduct(prod) {
    selectedAdjProduct = prod;
    Ui.clearFieldErrors(elAdjForm);
    elAdjPanelEmpty.classList.add('d-none');
    elAdjPanelActive.classList.remove('d-none');
    elAdjProdName.textContent = prod.name;
    elAdjProdMeta.textContent = `${prod.code ? prod.code + ' · ' : ''}${prod.categoryName} · ĐVT: ${prod.unit}`;
    elAdjSystemQty.textContent = `${Api.qty(prod.stockQty)} ${prod.unit}`;
    elAdjActualQty.value = String(prod.stockQty);
    elAdjNote.value = '';
    updateAdjustDiffPreview();
    searchForAdjust();
    loadMovements(prod);
  }

  function updateAdjustDiffPreview() {
    if (!selectedAdjProduct) return;
    const raw = elAdjActualQty.value.trim();
    if (raw === '') {
      elAdjDiffPreview.textContent = '-';
      elAdjDiffPreview.className = 'kpi-value text-muted';
      return;
    }
    const actual = Ui.parseQty(raw, 0);
    const diff = Math.round((actual - Number(selectedAdjProduct.stockQty)) * 100) / 100;
    if (diff > 0) {
      elAdjDiffPreview.textContent = `+${Api.qty(diff)} ${selectedAdjProduct.unit}`;
      elAdjDiffPreview.className = 'kpi-value text-success';
    } else if (diff < 0) {
      elAdjDiffPreview.textContent = `${Api.qty(diff)} ${selectedAdjProduct.unit}`;
      elAdjDiffPreview.className = 'kpi-value text-danger';
    } else {
      elAdjDiffPreview.textContent = '0 (khớp sổ)';
      elAdjDiffPreview.className = 'kpi-value text-secondary';
    }
  }

  async function submitAdjustment(e) {
    e.preventDefault();
    if (!selectedAdjProduct || !isOwner) return;
    Ui.clearFieldErrors(elAdjForm);

    const raw = elAdjActualQty.value.trim();
    if (raw === '') {
      Ui.applyValidationErrors(elAdjForm, { actualQty: 'Vui lòng nhập số đếm thực tế.' });
      return;
    }
    // Số đếm thực tế: cho phép 0 (hết sạch hàng), không cho chữ / số âm / quá 2 chữ số lẻ.
    const check = Ui.checkQty(raw, 'Số đếm thực tế', { positive: false });
    if (check.error) {
      Ui.applyValidationErrors(elAdjForm, { actualQty: check.error });
      return;
    }
    const actualQty = check.value;

    elBtnSubmitAdjust.disabled = true;
    try {
      const movement = await Api.post('/api/inventory/adjustments', {
        productId: selectedAdjProduct.id,
        actualQty,
        note: elAdjNote.value.trim() || null,
      });
      selectedAdjProduct.stockQty = Number(movement.stockAfter);
      elAdjSystemQty.textContent = `${Api.qty(movement.stockAfter)} ${selectedAdjProduct.unit}`;
      elAdjNote.value = '';
      updateAdjustDiffPreview();
      Ui.toast(`Đã lưu kiểm kê cho "${selectedAdjProduct.name}". Tồn mới: ${Api.qty(movement.stockAfter)}`, 'success');
      await Promise.all([loadMovements(selectedAdjProduct), loadLowStock(), searchForAdjust(), searchForReceipt()]);
    } catch (err) {
      if (err.code === 'NO_CHANGE') Ui.toast(Ui.errorMessage(err), 'info');
      else if (err.code === 'VALIDATION_ERROR') {
        Ui.applyValidationErrors(elAdjForm, err.details);
        Ui.toast(Ui.errorMessage(err), 'danger');
      } else Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      elBtnSubmitAdjust.disabled = false;
    }
  }

  async function loadMovements(prod) {
    if (!prod) return;
    elMovementsCard.classList.remove('d-none');
    elMovementsTitle.textContent = prod.name;
    elMovementsRows.innerHTML = '<tr><td colspan="5" class="text-center py-3 text-muted">Đang tải sổ kho…</td></tr>';
    elMovementsCards.innerHTML = '<div class="text-center py-3 text-muted">Đang tải sổ kho…</div>';

    try {
      const list = await Api.get(`/api/inventory/movements?productId=${prod.id}`);
      if (list.length === 0) {
        elMovementsRows.innerHTML = '<tr><td colspan="5" class="text-center py-3 text-muted">Chưa có biến động nào.</td></tr>';
        elMovementsCards.innerHTML = '<div class="text-center py-3 text-muted">Chưa có biến động nào.</div>';
        return;
      }

      elMovementsRows.innerHTML = list.map((m) => {
        const change = Number(m.quantityChange);
        const cls = change > 0 ? 'text-success fw-bold' : (change < 0 ? 'text-danger fw-bold' : '');
        const str = (change > 0 ? '+' : '') + Api.qty(change);
        return `
          <tr>
            <td class="text-nowrap">${Ui.formatDateTime(m.createdAt)}</td>
            <td>${Ui.movementTypeBadge(m.type)}</td>
            <td class="money ${cls}">${str}</td>
            <td class="money fw-bold">${Api.qty(m.stockAfter)}</td>
            <td class="small text-muted">${Ui.esc(m.note || '-')}</td>
          </tr>`;
      }).join('');

      elMovementsCards.innerHTML = list.map((m) => {
        const change = Number(m.quantityChange);
        const cls = change > 0 ? 'text-success fw-bold' : (change < 0 ? 'text-danger fw-bold' : '');
        const str = (change > 0 ? '+' : '') + Api.qty(change);
        return `
          <div class="mobile-card">
            <div class="d-flex justify-content-between align-items-center gap-2 mb-1">
              ${Ui.movementTypeBadge(m.type)}
              <span class="small text-muted">${Ui.formatDateTime(m.createdAt)}</span>
            </div>
            <div class="d-flex justify-content-between align-items-center">
              <span>Thay đổi: <span class="${cls}">${str}</span></span>
              <span>Tồn sau: <strong>${Api.qty(m.stockAfter)}</strong></span>
            </div>
            ${m.note ? `<div class="small text-muted mt-1">${Ui.esc(m.note)}</div>` : ''}
          </div>`;
      }).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== GẮN SỰ KIỆN ====================
  document.getElementById('btn-refresh-low').addEventListener('click', loadLowStock);
  [elLowRows, elLowCards].forEach((el) => {
    el.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-quick-import]');
      if (!btn) return;
      const prod = lowStockList.find((p) => p.id === Number(btn.dataset.quickImport));
      if (!prod) return;
      addProductToReceipt(prod);
      bootstrap.Tab.getOrCreateInstance(document.getElementById('tab-receipt-btn')).show();
    });
  });

  elRecSearchQ.addEventListener('input', () => { clearTimeout(recSearchTimer); recSearchTimer = setTimeout(searchForReceipt, 250); });
  elRecSearchResults.addEventListener('click', (e) => {
    const item = e.target.closest('[data-rec-add]');
    if (!item) return;
    addProductToReceipt(recSearchResults.find((p) => p.id === Number(item.dataset.recAdd)));
  });
  elRecItems.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-rec-remove]');
    if (!btn) return;
    receiptItems.splice(Number(btn.dataset.recRemove), 1);
    renderReceiptItems();
  });
  elRecItems.addEventListener('input', (e) => {
    const qtyInput = e.target.closest('[data-rec-qty]');
    if (qtyInput) {
      const idx = Number(qtyInput.dataset.recQty);
      const r = Ui.checkQty(qtyInput.value, 'Số lượng nhập');
      Ui.setFieldError(qtyInput, r.error);
      receiptItems[idx].quantity = r.error ? NaN : r.value;
      const subEl = elRecItems.querySelector(`[data-rec-sub="${idx}"]`);
      if (subEl) subEl.textContent = Api.money(Math.round((receiptItems[idx].quantity || 0) * (receiptItems[idx].costPrice || 0)));
      updateReceiptTotal();
      return;
    }
    const costInput = e.target.closest('[data-rec-cost]');
    if (costInput) {
      const idx = Number(costInput.dataset.recCost);
      const r = Ui.checkMoney(costInput.value, 'Giá nhập');
      Ui.setFieldError(costInput, r.error);
      receiptItems[idx].costPrice = r.error ? NaN : r.value;
      const subEl = elRecItems.querySelector(`[data-rec-sub="${idx}"]`);
      if (subEl) subEl.textContent = Api.money(Math.round((receiptItems[idx].quantity || 0) * (receiptItems[idx].costPrice || 0)));
      updateReceiptTotal();
    }
  });
  document.getElementById('btn-clear-receipt').addEventListener('click', async () => {
    if (receiptItems.length === 0) return;
    const ok = await Ui.confirmModal({
      title: 'Xoá phiếu nhập nháp?',
      message: 'Bạn chắc chắn muốn xoá toàn bộ sản phẩm đang chọn trong phiếu nhập?',
      confirmText: 'Xoá phiếu nháp',
      confirmClass: 'btn-danger',
    });
    if (ok) {
      receiptItems = [];
      renderReceiptItems();
    }
  });
  elBtnSubmitReceipt.addEventListener('click', submitReceipt);
  document.getElementById('btn-refresh-receipts').addEventListener('click', loadRecentReceipts);

  elAdjSearchQ.addEventListener('input', () => { clearTimeout(adjSearchTimer); adjSearchTimer = setTimeout(searchForAdjust, 250); });
  elAdjSearchResults.addEventListener('click', (e) => {
    const item = e.target.closest('[data-adj-select]');
    if (!item) return;
    const prod = adjSearchResults.find((p) => p.id === Number(item.dataset.adjSelect));
    if (prod) selectAdjustProduct(prod);
  });
  elAdjActualQty.addEventListener('input', updateAdjustDiffPreview);
  elAdjForm.addEventListener('submit', submitAdjustment);
  document.getElementById('btn-load-movements').addEventListener('click', () => {
    if (selectedAdjProduct) loadMovements(selectedAdjProduct);
  });

  // ==================== KHỞI CHẠY ====================
  async function init() {
    const me = await Ui.ready();
    if (me.role === 'ADMIN') return;
    isOwner = me.role === 'OWNER';

    renderReceiptItems();
    try {
      const jobs = [loadLowStock(), loadSuppliers(), searchForReceipt(), loadRecentReceipts()];
      if (isOwner) jobs.push(searchForAdjust());
      await Promise.all(jobs);
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
