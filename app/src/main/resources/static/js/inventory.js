/**
 * FILE: static/js/inventory.js
 * THUỘC MODULE: Kho (Hàng sắp hết / hết, Nhập hàng, Kiểm kê & Sổ kho).
 * AI GỌI NÓ: static/inventory.html.
 *
 * CÔNG DỤNG:
 * - Tab 1: Tải GET /api/inventory/low-stock; bấm "Nhập hàng" chuyển thẳng sản phẩm đó sang tab Nhập hàng.
 * - Tab 2: Lập phiếu nhập nhiều món (POST /api/inventory/receipts) và xem 50 phiếu nhập gần nhất (GET /api/inventory/receipts).
 * - Tab 3: Chọn sản phẩm, nhập số đếm thực tế (POST /api/inventory/adjustments) và xem sổ kho (GET /api/inventory/movements?productId=).
 */
(() => {
  // Dữ liệu đang giữ trong bộ nhớ
  let lowStockList = [];
  let recSearchResults = [];
  let receiptItems = [];      // Các dòng trong phiếu nhập: { productId, name, unit, quantity, costPrice, supplierId }
  let adjSearchResults = [];
  let selectedAdjProduct = null;

  let recSearchTimer = null;
  let adjSearchTimer = null;

  // Tham chiếu DOM – Tab 1 (Hàng sắp hết)
  const elBadgeLow = document.getElementById('badge-low-count');
  const elLowRows = document.getElementById('low-stock-rows');
  const elLowCards = document.getElementById('low-stock-cards');

  // Tham chiếu DOM – Tab 2 (Nhập hàng)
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

  // Tham chiếu DOM – Tab 3 (Kiểm kê & Sổ kho)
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

  /** Tải danh sách hàng sắp hết & hết hàng (GET /api/inventory/low-stock). */
  async function loadLowStock() {
    try {
      lowStockList = await Api.get('/api/inventory/low-stock');
      elBadgeLow.textContent = String(lowStockList.length);
      renderLowStock();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /** Vẽ bảng/thẻ hàng sắp hết với màu đỏ (OUT) và vàng (LOW) + nút "Nhập hàng" ở từng dòng. */
  function renderLowStock() {
    if (lowStockList.length === 0) {
      const okHtml = '<div class="text-center py-4 text-success fw-semibold">Tất cả mặt hàng đều đang còn đủ tồn kho.</div>';
      elLowRows.innerHTML = `<tr><td colspan="7">${okHtml}</td></tr>`;
      elLowCards.innerHTML = `<div class="bg-white border rounded">${okHtml}</div>`;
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
              Nhập hàng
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
            <button type="button" class="btn btn-success btn-sm fw-semibold" data-quick-import="${p.id}">
              Nhập hàng
            </button>
          </div>
        </div>`;
    }).join('');
  }

  // ==================== TAB 2: NHẬP HÀNG ====================

  /** Tải danh sách nhà phân phối cho ô chọn ở phiếu nhập. */
  async function loadSuppliers() {
    const suppliers = await Api.get('/api/suppliers');
    elRecSupplier.innerHTML = '<option value="">-- Không chọn --</option>' +
      suppliers.map((s) => `<option value="${s.id}">${Ui.esc(s.name)}</option>`).join('');
  }

  /** Tìm sản phẩm để thêm vào phiếu nhập. */
  async function searchForReceipt() {
    const q = elRecSearchQ.value.trim();
    const url = '/api/products' + (q ? '?q=' + encodeURIComponent(q) : '');
    try {
      recSearchResults = await Api.get(url);
      elRecSearchStatus.textContent = recSearchResults.length
        ? `Tìm thấy ${recSearchResults.length} sản phẩm. Bấm để thêm vào phiếu nhập:`
        : 'Không tìm thấy sản phẩm phù hợp.';
      elRecSearchResults.innerHTML = recSearchResults.map((p) => `
        <div class="search-result-item ${p.stockStatus === 'OUT' ? 'stock-out' : (p.stockStatus === 'LOW' ? 'stock-low' : '')}"
             role="button" tabindex="0" data-rec-add="${p.id}">
          <div class="d-flex justify-content-between align-items-start gap-2">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(p.name)}</div>
              <div class="small text-muted">Tồn: ${Api.qty(p.stockQty)} ${Ui.esc(p.unit)} · Giá nhập gần nhất: ${Api.money(p.costPrice)}</div>
            </div>
            <div class="flex-shrink-0">${Ui.stockBadge(p.stockStatus)}</div>
          </div>
        </div>`).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /**
   * Thêm một sản phẩm vào phiếu nhập (gợi ý sẵn giá nhập costPrice hiện tại – mục 5.2).
   * Nếu sản phẩm đã có trong phiếu thì tăng số lượng nhập thêm 1.
   */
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

    // Nếu phiếu chưa chọn nhà phân phối và sản phẩm có nhà phân phối mặc định -> tự gợi ý luôn
    if (!elRecSupplier.value && product.supplierId) {
      elRecSupplier.value = String(product.supplierId);
    }

    renderReceiptItems();
    Ui.toast(`Đã thêm "${product.name}" vào phiếu nhập`, 'info', 1600);
  }

  /** Vẽ lại các dòng trong phiếu nhập và tính tổng tiền nhập. */
  function renderReceiptItems() {
    elRecItemCount.textContent = `${receiptItems.length} mặt hàng`;
    if (receiptItems.length === 0) {
      elRecItems.innerHTML = `
        <div class="text-center text-muted py-4 border rounded bg-light">
          Chưa có hàng trong phiếu nhập. Bấm chọn sản phẩm bên cạnh (hoặc bấm "Nhập hàng" từ tab Hàng sắp hết).
        </div>`;
      elRecTotal.textContent = '0 đ';
      return;
    }

    elRecItems.innerHTML = receiptItems.map((item, idx) => {
      const sub = Math.round(Number(item.quantity || 0) * Number(item.costPrice || 0));
      return `
        <div class="border rounded p-2 bg-white">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
            <div class="fw-bold">${Ui.esc(item.name)} <span class="small fw-normal text-muted">(${Ui.esc(item.unit)})</span></div>
            <button type="button" class="btn btn-outline-danger btn-sm flex-shrink-0"
                    data-rec-remove="${idx}">Xoá</button>
          </div>
          <div class="row g-2">
            <div class="col-6">
              <label class="small text-muted mb-1">Số lượng nhập</label>
              <input type="text" inputmode="decimal" class="form-control text-end fw-bold"
                     data-rec-qty="${idx}" value="${item.quantity}">
            </div>
            <div class="col-6">
              <label class="small text-muted mb-1">Giá nhập (đ)</label>
              <input type="text" inputmode="numeric" class="form-control text-end"
                     data-rec-cost="${idx}" value="${item.costPrice}">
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

  /** Tính và hiển thị tổng tiền của cả phiếu nhập. */
  function updateReceiptTotal() {
    const total = receiptItems.reduce(
      (sum, item) => sum + Math.round(Number(item.quantity || 0) * Number(item.costPrice || 0)),
      0
    );
    elRecTotal.textContent = Api.money(total);
  }

  /** Gửi POST /api/inventory/receipts để lưu phiếu nhập và cộng tồn kho. */
  async function submitReceipt() {
    // Bước 1: Kiểm tra phiếu có ít nhất 1 mặt hàng với số lượng > 0
    if (receiptItems.length === 0) {
      Ui.toast('Phiếu nhập đang trống. Vui lòng thêm ít nhất 1 sản phẩm.', 'warning');
      return;
    }
    for (const item of receiptItems) {
      if (!Number.isFinite(item.quantity) || item.quantity <= 0) {
        Ui.toast(`Số lượng nhập của "${item.name}" phải lớn hơn 0.`, 'warning');
        return;
      }
      if (!Number.isFinite(item.costPrice) || item.costPrice < 0) {
        Ui.toast(`Giá nhập của "${item.name}" không hợp lệ.`, 'warning');
        return;
      }
    }

    // Bước 2: Đóng gói body đúng theo mục 4.8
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
      Ui.toast(`Đã lưu phiếu nhập ${res.code} (${Api.money(res.totalAmount)})`, 'success', 4500);
      // Xoá phiếu nháp và tải lại toàn bộ số liệu tồn kho + lịch sử phiếu nhập
      receiptItems = [];
      elRecNote.value = '';
      renderReceiptItems();
      await Promise.all([loadRecentReceipts(), loadLowStock(), searchForReceipt(), searchForAdjust()]);
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      elBtnSubmitReceipt.disabled = false;
    }
  }

  /** Tải 50 phiếu nhập gần nhất (GET /api/inventory/receipts). */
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
          <div class="small text-muted mt-1">
            NPP: ${Ui.esc(r.supplierName || 'Không ghi')} · ${r.itemCount} mặt hàng
          </div>
        </div>`).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== TAB 3: KIỂM KÊ & SỔ KHO ====================

  /** Tìm sản phẩm để kiểm kê hoặc xem sổ kho. */
  async function searchForAdjust() {
    const q = elAdjSearchQ.value.trim();
    const url = '/api/products' + (q ? '?q=' + encodeURIComponent(q) : '');
    try {
      adjSearchResults = await Api.get(url);
      elAdjSearchStatus.textContent = adjSearchResults.length
        ? `Tìm thấy ${adjSearchResults.length} sản phẩm. Bấm chọn để kiểm kê:`
        : 'Không tìm thấy sản phẩm phù hợp.';
      elAdjSearchResults.innerHTML = adjSearchResults.map((p) => {
        const activeCls = selectedAdjProduct && selectedAdjProduct.id === p.id ? 'border-primary border-2 bg-primary-subtle bg-opacity-10' : '';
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

  /** Chọn một sản phẩm ở tab Kiểm kê để hiện số tồn hệ thống và chuẩn bị nhập số đếm thực tế. */
  function selectAdjustProduct(prod) {
    selectedAdjProduct = prod;
    Ui.clearFieldErrors(elAdjForm);
    elAdjPanelEmpty.classList.add('d-none');
    elAdjPanelActive.classList.remove('d-none');

    elAdjProdName.textContent = prod.name;
    elAdjProdMeta.textContent = `${prod.code ? prod.code + ' · ' : ''}${prod.categoryName} · Đơn vị tính: ${prod.unit}`;
    elAdjSystemQty.textContent = `${Api.qty(prod.stockQty)} ${prod.unit}`;
    elAdjActualQty.value = String(prod.stockQty);
    elAdjNote.value = '';
    updateAdjustDiffPreview();

    // Đánh dấu sản phẩm đang chọn và tự tải sổ kho để người dùng tiện đối chiếu
    searchForAdjust();
    loadMovements(prod);
  }

  /** Tính và tô màu chênh lệch kiểm kê (Thực tế − Hệ thống) ngay khi gõ. */
  function updateAdjustDiffPreview() {
    if (!selectedAdjProduct) return;
    const raw = elAdjActualQty.value.trim();
    if (raw === '') {
      elAdjDiffPreview.textContent = '-';
      elAdjDiffPreview.className = 'fs-3 fw-bold text-muted';
      return;
    }
    const actual = Ui.parseQty(raw, 0);
    const diff = Math.round((actual - Number(selectedAdjProduct.stockQty)) * 100) / 100;
    if (diff > 0) {
      elAdjDiffPreview.textContent = `+${Api.qty(diff)} ${selectedAdjProduct.unit}`;
      elAdjDiffPreview.className = 'fs-3 fw-bold text-success';
    } else if (diff < 0) {
      elAdjDiffPreview.textContent = `${Api.qty(diff)} ${selectedAdjProduct.unit}`;
      elAdjDiffPreview.className = 'fs-3 fw-bold text-danger';
    } else {
      elAdjDiffPreview.textContent = `0 (khớp sổ)`;
      elAdjDiffPreview.className = 'fs-3 fw-bold text-secondary';
    }
  }

  /** Gửi POST /api/inventory/adjustments để ghi nhận kết quả kiểm kê. */
  async function submitAdjustment(e) {
    e.preventDefault();
    if (!selectedAdjProduct) return;
    Ui.clearFieldErrors(elAdjForm);

    const raw = elAdjActualQty.value.trim();
    if (raw === '') {
      Ui.applyValidationErrors(elAdjForm, { actualQty: 'Vui lòng nhập số đếm thực tế.' });
      return;
    }
    const actualQty = Ui.parseQty(raw, -1);
    if (actualQty < 0) {
      Ui.applyValidationErrors(elAdjForm, { actualQty: 'Số đếm thực tế phải lớn hơn hoặc bằng 0.' });
      return;
    }

    elBtnSubmitAdjust.disabled = true;
    try {
      const movement = await Api.post('/api/inventory/adjustments', {
        productId: selectedAdjProduct.id,
        actualQty,
        note: elAdjNote.value.trim() || null,
      });

      // Cập nhật lại tồn kho hiển thị ngay theo stockAfter backend trả về
      selectedAdjProduct.stockQty = Number(movement.stockAfter);
      elAdjSystemQty.textContent = `${Api.qty(movement.stockAfter)} ${selectedAdjProduct.unit}`;
      elAdjNote.value = '';
      updateAdjustDiffPreview();

      Ui.toast(`Đã lưu kiểm kê cho "${selectedAdjProduct.name}". Tồn mới: ${Api.qty(movement.stockAfter)}`, 'success');
      await Promise.all([loadMovements(selectedAdjProduct), loadLowStock(), searchForAdjust(), searchForReceipt()]);
    } catch (err) {
      // Quy ước mục 3.2: NO_CHANGE -> thông báo nhẹ thay vì báo lỗi đỏ
      if (err.code === 'NO_CHANGE') {
        Ui.toast(Ui.errorMessage(err), 'info');
      } else if (err.code === 'VALIDATION_ERROR') {
        Ui.applyValidationErrors(elAdjForm, err.details);
        Ui.toast(Ui.errorMessage(err), 'danger');
      } else {
        Ui.toast(Ui.errorMessage(err), 'danger');
      }
    } finally {
      elBtnSubmitAdjust.disabled = false;
    }
  }

  /** Tải và hiển thị sổ kho (GET /api/inventory/movements?productId=...) của sản phẩm đang chọn. */
  async function loadMovements(prod) {
    if (!prod) return;
    elMovementsCard.classList.remove('d-none');
    elMovementsTitle.textContent = prod.name;
    elMovementsRows.innerHTML = '<tr><td colspan="5" class="text-center py-3 text-muted">Đang tải sổ kho…</td></tr>';
    elMovementsCards.innerHTML = '<div class="text-center py-3 text-muted">Đang tải sổ kho…</div>';

    try {
      const list = await Api.get(`/api/inventory/movements?productId=${prod.id}`);
      if (list.length === 0) {
        elMovementsRows.innerHTML = '<tr><td colspan="5" class="text-center py-3 text-muted">Chưa có biến động nào trong sổ kho.</td></tr>';
        elMovementsCards.innerHTML = '<div class="text-center py-3 text-muted">Chưa có biến động nào.</div>';
        return;
      }

      elMovementsRows.innerHTML = list.map((m) => {
        const change = Number(m.quantityChange);
        const changeCls = change > 0 ? 'text-success fw-bold' : (change < 0 ? 'text-danger fw-bold' : '');
        const changeStr = (change > 0 ? '+' : '') + Api.qty(change);
        return `
          <tr>
            <td class="text-nowrap">${Ui.formatDateTime(m.createdAt)}</td>
            <td>${Ui.movementTypeBadge(m.type)}</td>
            <td class="money ${changeCls}">${changeStr}</td>
            <td class="money fw-bold">${Api.qty(m.stockAfter)}</td>
            <td class="small text-muted">${Ui.esc(m.note || '-')}</td>
          </tr>`;
      }).join('');

      elMovementsCards.innerHTML = list.map((m) => {
        const change = Number(m.quantityChange);
        const changeCls = change > 0 ? 'text-success fw-bold' : (change < 0 ? 'text-danger fw-bold' : '');
        const changeStr = (change > 0 ? '+' : '') + Api.qty(change);
        return `
          <div class="mobile-card">
            <div class="d-flex justify-content-between align-items-center gap-2 mb-1">
              ${Ui.movementTypeBadge(m.type)}
              <span class="small text-muted">${Ui.formatDateTime(m.createdAt)}</span>
            </div>
            <div class="d-flex justify-content-between align-items-center">
              <span>Thay đổi: <span class="${changeCls}">${changeStr}</span></span>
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

  // Tab 1: Làm mới & bấm nút "Nhập hàng" ở 1 sản phẩm sắp hết -> chuyển sang tab Nhập hàng
  document.getElementById('btn-refresh-low').addEventListener('click', loadLowStock);
  [elLowRows, elLowCards].forEach((el) => {
    el.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-quick-import]');
      if (!btn) return;
      const prod = lowStockList.find((p) => p.id === Number(btn.dataset.quickImport));
      if (!prod) return;
      addProductToReceipt(prod);
      // Chuyển ngay sang tab Nhập hàng
      bootstrap.Tab.getOrCreateInstance(document.getElementById('tab-receipt-btn')).show();
    });
  });

  // Tab 2: Tìm kiếm, thêm, sửa, xoá món & lưu phiếu nhập
  elRecSearchQ.addEventListener('input', () => {
    clearTimeout(recSearchTimer);
    recSearchTimer = setTimeout(searchForReceipt, 250);
  });
  elRecSearchResults.addEventListener('click', (e) => {
    const item = e.target.closest('[data-rec-add]');
    if (!item) return;
    const prod = recSearchResults.find((p) => p.id === Number(item.dataset.recAdd));
    addProductToReceipt(prod);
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
      receiptItems[idx].quantity = Ui.parseQty(qtyInput.value, 0);
      const subEl = elRecItems.querySelector(`[data-rec-sub="${idx}"]`);
      if (subEl) subEl.textContent = Api.money(Math.round(receiptItems[idx].quantity * receiptItems[idx].costPrice));
      updateReceiptTotal();
      return;
    }
    const costInput = e.target.closest('[data-rec-cost]');
    if (costInput) {
      const idx = Number(costInput.dataset.recCost);
      receiptItems[idx].costPrice = Ui.parseMoney(costInput.value, 0);
      const subEl = elRecItems.querySelector(`[data-rec-sub="${idx}"]`);
      if (subEl) subEl.textContent = Api.money(Math.round(receiptItems[idx].quantity * receiptItems[idx].costPrice));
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

  // Tab 3: Kiểm kê & xem sổ kho
  elAdjSearchQ.addEventListener('input', () => {
    clearTimeout(adjSearchTimer);
    adjSearchTimer = setTimeout(searchForAdjust, 250);
  });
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

  // ==================== KHỞI CHẠY TRANG ====================
  async function init() {
    try {
      await Promise.all([
        loadLowStock(),
        loadSuppliers(),
        searchForReceipt(),
        loadRecentReceipts(),
        searchForAdjust(),
      ]);
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
