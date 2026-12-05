/**
 * FILE: static/js/products.js
 * THUỘC MODULE: Danh mục (Sản phẩm, Nhóm hàng, Nhà phân phối).
 * AI GỌI NÓ: static/products.html.
 *
 * CÔNG DỤNG (cập nhật phân quyền D15 – mục 4.3, 4.4, 4.5, 5.5 & mục 7 #3):
 * - OWNER: đầy đủ tìm kiếm, thêm, sửa, ngừng kinh doanh sản phẩm; thêm/sửa/ẩn nhóm hàng & NPP; xem giá nhập.
 * - STAFF: chỉ xem và tìm kiếm; mọi nút thêm/sửa/ẩn và cột giá nhập được ẩn (backend cũng chặn 403).
 *
 * (05/12/2026 – rà soát "kịch bản xấu", D22/D23):
 * - Nhóm hàng / NPP đã ẩn mà sản phẩm vẫn đang gắn: ô chọn trong form sửa vẫn hiện "(đã ẩn)" để lưu KHÔNG làm
 *   mất liên kết (trước đây ô bị trống -> lưu là xoá NPP khỏi sản phẩm).
 * - Công tắc "Hiện cả mục đã ẩn": hiện sản phẩm ngừng kinh doanh, nhóm / NPP đã ẩn kèm nút "Khôi phục".
 * - Giá / số lượng kiểm tra chặt (Ui.checkMoney / Ui.checkQty): gõ chữ -> báo lỗi đúng ô, không âm thầm thành 0.
 * - Ẩn nhóm còn sản phẩm: backend chặn (CATEGORY_IN_USE) và báo rõ số sản phẩm; ẩn NPP: báo số sản phẩm vẫn giữ NPP.
 */
(() => {
  let isOwner = false;
  let products = [];
  let categories = [];      // TẤT CẢ nhóm hàng (kể cả đã ẩn – trường active)
  let suppliers = [];       // TẤT CẢ nhà phân phối (kể cả đã ngừng hợp tác)
  let showHidden = false;   // công tắc "Hiện cả mục đã ẩn" (chỉ CHỦ)
  let searchTimer = null;

  const elQ = document.getElementById('q');
  const elFilterCat = document.getElementById('category');
  const elProductRows = document.getElementById('product-rows');
  const elProductCards = document.getElementById('product-cards');
  const elBadgeProduct = document.getElementById('badge-product-count');
  const elBadgeCategory = document.getElementById('badge-category-count');
  const elBadgeSupplier = document.getElementById('badge-supplier-count');

  const productModal = new bootstrap.Modal(document.getElementById('productModal'));
  const elProductForm = document.getElementById('product-form');
  const elProdId = document.getElementById('prod-id');
  const elProdName = document.getElementById('prod-name');
  const elProdCode = document.getElementById('prod-code');
  const elProdCategory = document.getElementById('prod-category');
  const elProdSupplier = document.getElementById('prod-supplier');
  const elProdUnit = document.getElementById('prod-unit');
  const elProdSalePrice = document.getElementById('prod-sale-price');
  const elProdCostPrice = document.getElementById('prod-cost-price');
  const elProdSalePreview = document.getElementById('prod-sale-preview');
  const elProdCostPreview = document.getElementById('prod-cost-preview');
  const elProdThreshold = document.getElementById('prod-threshold');
  const elProdInitialStock = document.getElementById('prod-initial-stock');
  const elProdInitialWrap = document.getElementById('prod-initial-stock-wrap');
  const elProdCurrentWrap = document.getElementById('prod-current-stock-wrap');
  const elProdCurrentText = document.getElementById('prod-current-stock-text');
  const elBtnDeleteProduct = document.getElementById('btn-delete-product');

  const categoryModal = new bootstrap.Modal(document.getElementById('categoryModal'));
  const elCategoryList = document.getElementById('category-list');
  const elCategoryForm = document.getElementById('category-form');
  const elCatId = document.getElementById('cat-id');
  const elCatName = document.getElementById('cat-name');

  const supplierModal = new bootstrap.Modal(document.getElementById('supplierModal'));
  const elSupplierRows = document.getElementById('supplier-rows');
  const elSupplierCards = document.getElementById('supplier-cards');
  const elSupplierForm = document.getElementById('supplier-form');
  const elSupId = document.getElementById('sup-id');
  const elSupName = document.getElementById('sup-name');
  const elSupPhone = document.getElementById('sup-phone');
  const elSupAddress = document.getElementById('sup-address');
  const elSupNote = document.getElementById('sup-note');
  const elShowHidden = document.getElementById('show-hidden');

  /** Nhãn "Đã ẩn" nhỏ cạnh tên. */
  const hiddenBadge = (text = 'Đã ẩn') => `<span class="badge badge-hidden ms-1">${text}</span>`;

  /** Danh sách đang dùng (active) – cho ô chọn trong form và bộ lọc. */
  const activeOnly = (list) => list.filter((x) => x.active !== false);

  /** Danh sách để HIỂN THỊ ở tab: đang dùng, hoặc tất cả khi bật công tắc. */
  const visibleList = (list) => (showHidden ? list : activeOnly(list));

  // ==================== 1. NHÓM HÀNG ====================
  async function loadCategories() {
    // Lấy cả nhóm đã ẩn để: (1) form sửa sản phẩm hiện đúng nhóm cũ, (2) khôi phục khi bật công tắc.
    categories = await Api.get('/api/categories?includeInactive=true');
    const active = activeOnly(categories);
    elBadgeCategory.textContent = String(active.length);

    const prevFilter = elFilterCat.value;
    elFilterCat.innerHTML = '<option value="">Tất cả nhóm hàng</option>' +
      visibleList(categories).map((c) => `<option value="${c.id}">${Ui.esc(c.name)}${c.active === false ? ' (đã ẩn)' : ''}</option>`).join('');
    if (categories.some((c) => String(c.id) === prevFilter)) elFilterCat.value = prevFilter;

    fillCategorySelect(null);

    renderCategories();
  }

  /**
   * Đổ ô chọn nhóm hàng trong form sản phẩm: các nhóm đang dùng
   * + nhóm hiện tại của sản phẩm nếu nhóm đó đã bị ẩn (để lưu không bị mất / không bị đổi nhóm).
   */
  function fillCategorySelect(currentId) {
    const list = activeOnly(categories);
    const current = categories.find((c) => c.id === currentId);
    if (current && current.active === false) list.push(current);
    elProdCategory.innerHTML = list.length === 0
      ? '<option value="">-- Chưa có nhóm hàng --</option>'
      : list.map((c) => `<option value="${c.id}">${Ui.esc(c.name)}${c.active === false ? ' (đã ẩn)' : ''}</option>`).join('');
  }

  function renderCategories() {
    const list = visibleList(categories);
    if (list.length === 0) {
      elCategoryList.innerHTML = '<div class="text-center text-muted py-4 bg-white border rounded-3">Chưa có nhóm hàng nào.</div>';
      return;
    }
    elCategoryList.innerHTML = list.map((c) => {
      const hidden = c.active === false;
      let actions = '';
      if (isOwner && hidden) {
        actions = `<button type="button" class="btn btn-outline-success btn-sm" data-cat-restore="${c.id}">Khôi phục</button>`;
      } else if (isOwner) {
        actions = `
              <button type="button" class="btn btn-outline-primary btn-sm" data-cat-edit="${c.id}">Sửa</button>
              <button type="button" class="btn btn-outline-danger btn-sm" data-cat-del="${c.id}">Ẩn nhóm</button>`;
      }
      return `
      <div class="card ${hidden ? 'is-hidden-item' : ''}">
        <div class="card-body py-2 px-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
          <div class="fw-bold d-flex align-items-center gap-2">
            <i class="bi bi-tag-fill text-primary"></i>
            <span>${Ui.esc(c.name)}</span>${hidden ? hiddenBadge() : ''}
          </div>
          ${actions ? `<div class="d-flex gap-2">${actions}</div>` : ''}
        </div>
      </div>`;
    }).join('');
  }

  function openCategoryModal(cat = null) {
    if (!isOwner) return;
    Ui.clearFieldErrors(elCategoryForm);
    elCatId.value = cat ? String(cat.id) : '';
    elCatName.value = cat ? cat.name : '';
    document.getElementById('categoryModalTitle').textContent = cat ? 'Sửa nhóm hàng' : 'Thêm nhóm hàng';
    categoryModal.show();
    setTimeout(() => elCatName.focus(), 180);
  }

  async function saveCategory(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elCategoryForm);
    const id = elCatId.value;
    const name = elCatName.value.trim();
    if (!name) {
      Ui.applyValidationErrors(elCategoryForm, { name: 'Vui lòng nhập tên nhóm hàng.' });
      return;
    }
    const btn = document.getElementById('btn-save-category');
    btn.disabled = true;
    try {
      if (id) {
        await Api.put(`/api/categories/${id}`, { name });
        Ui.toast('Đã cập nhật nhóm hàng.', 'success');
      } else {
        await Api.post('/api/categories', { name });
        Ui.toast('Đã thêm nhóm hàng mới.', 'success');
      }
      categoryModal.hide();
      await loadCategories();
      await searchProducts();
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elCategoryForm, err.details);
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  async function deleteCategory(id) {
    const cat = categories.find((c) => c.id === id);
    if (!cat || !isOwner) return;
    const ok = await Ui.confirmModal({
      title: 'Ẩn nhóm hàng?',
      message: `Bạn chắc chắn muốn ẩn nhóm hàng "${cat.name}"?\n`
        + 'Chỉ ẩn được khi nhóm KHÔNG còn sản phẩm đang kinh doanh. Dữ liệu cũ vẫn được giữ, có thể khôi phục.',
      confirmText: 'Ẩn nhóm hàng',
      confirmClass: 'btn-danger',
    });
    if (!ok) return;
    try {
      await Api.del(`/api/categories/${id}`);
      Ui.toast(`Đã ẩn nhóm "${cat.name}".`, 'success');
      await loadCategories();
    } catch (err) {
      // CATEGORY_IN_USE: backend báo rõ "còn N sản phẩm đang kinh doanh…" -> hiện lâu hơn để kịp đọc.
      Ui.toast(Ui.errorMessage(err), 'danger', err.code === 'CATEGORY_IN_USE' ? 8000 : undefined);
    }
  }

  /** Khôi phục nhóm hàng đã ẩn (POST /api/categories/{id}/restore). */
  async function restoreCategory(id) {
    try {
      const cat = await Api.post(`/api/categories/${id}/restore`);
      Ui.toast(`Đã khôi phục nhóm "${cat.name}".`, 'success');
      await loadCategories();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== 2. NHÀ PHÂN PHỐI ====================
  async function loadSuppliers() {
    suppliers = await Api.get('/api/suppliers?includeInactive=true');
    elBadgeSupplier.textContent = String(activeOnly(suppliers).length);
    fillSupplierSelect(null);
    renderSuppliers();
  }

  /**
   * Đổ ô chọn NPP trong form sản phẩm: các NPP đang hợp tác
   * + NPP hiện tại của sản phẩm nếu đã ngừng hợp tác (giữ nguyên khi lưu – xem đầu file).
   */
  function fillSupplierSelect(currentId) {
    const list = activeOnly(suppliers);
    const current = suppliers.find((s) => s.id === currentId);
    if (current && current.active === false) list.push(current);
    elProdSupplier.innerHTML = '<option value="">-- Không chọn --</option>' +
      list.map((s) => `<option value="${s.id}">${Ui.esc(s.name)}${s.active === false ? ' (ngừng hợp tác)' : ''}</option>`).join('');
  }

  /** Nút thao tác cho một NPP: đang hợp tác -> Sửa / Ẩn; đã ngừng -> Khôi phục. */
  function supplierActions(s, extraCls = '') {
    if (s.active === false) {
      return `<button type="button" class="btn btn-outline-success btn-sm ${extraCls}" data-sup-restore="${s.id}">Khôi phục</button>`;
    }
    return `<button type="button" class="btn btn-outline-primary btn-sm me-1 ${extraCls}" data-sup-edit="${s.id}">Sửa</button>
          <button type="button" class="btn btn-outline-danger btn-sm ${extraCls}" data-sup-del="${s.id}">Ẩn</button>`;
  }

  function renderSuppliers() {
    const list = visibleList(suppliers);
    if (list.length === 0) {
      elSupplierRows.innerHTML = '<tr><td colspan="5" class="text-center py-4 text-muted">Chưa có nhà phân phối nào.</td></tr>';
      elSupplierCards.innerHTML = '<div class="text-center py-4 text-muted bg-white border rounded-3">Chưa có nhà phân phối nào.</div>';
      return;
    }
    elSupplierRows.innerHTML = list.map((s) => `
      <tr class="${s.active === false ? 'is-hidden-item' : ''}">
        <td class="fw-bold">${Ui.esc(s.name)}${s.active === false ? hiddenBadge('Ngừng hợp tác') : ''}</td>
        <td>${Ui.esc(s.phone || '-')}</td>
        <td>${Ui.esc(s.address || '-')}</td>
        <td class="small text-muted">${Ui.esc(s.note || '-')}</td>
        <td class="text-end text-nowrap owner-only-col">
          ${supplierActions(s)}
        </td>
      </tr>`).join('');

    elSupplierCards.innerHTML = list.map((s) => `
      <div class="mobile-card ${s.active === false ? 'is-hidden-item' : ''}">
        <div class="fw-bold mb-1">${Ui.esc(s.name)}${s.active === false ? hiddenBadge('Ngừng hợp tác') : ''}</div>
        ${s.phone ? `<div class="small">SĐT: <strong>${Ui.esc(s.phone)}</strong></div>` : ''}
        ${s.address ? `<div class="small text-muted">Địa chỉ: ${Ui.esc(s.address)}</div>` : ''}
        ${s.note ? `<div class="small text-muted">Ghi chú: ${Ui.esc(s.note)}</div>` : ''}
        ${isOwner ? `
          <div class="d-flex gap-2 mt-2 pt-2 border-top">
            ${supplierActions(s, 'flex-fill')}
          </div>` : ''}
      </div>`).join('');
  }

  function openSupplierModal(sup = null) {
    if (!isOwner) return;
    Ui.clearFieldErrors(elSupplierForm);
    elSupId.value = sup ? String(sup.id) : '';
    elSupName.value = sup ? sup.name : '';
    elSupPhone.value = sup ? (sup.phone || '') : '';
    elSupAddress.value = sup ? (sup.address || '') : '';
    elSupNote.value = sup ? (sup.note || '') : '';
    document.getElementById('supplierModalTitle').textContent = sup ? 'Sửa nhà phân phối' : 'Thêm nhà phân phối';
    supplierModal.show();
    setTimeout(() => elSupName.focus(), 180);
  }

  async function saveSupplier(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elSupplierForm);
    const id = elSupId.value;
    const body = {
      name: elSupName.value.trim(),
      phone: elSupPhone.value.trim() || null,
      address: elSupAddress.value.trim() || null,
      note: elSupNote.value.trim() || null,
    };
    if (!body.name) {
      Ui.applyValidationErrors(elSupplierForm, { name: 'Vui lòng nhập tên nhà phân phối.' });
      return;
    }
    const btn = document.getElementById('btn-save-supplier');
    btn.disabled = true;
    try {
      if (id) {
        await Api.put(`/api/suppliers/${id}`, body);
        Ui.toast('Đã cập nhật nhà phân phối.', 'success');
      } else {
        await Api.post('/api/suppliers', body);
        Ui.toast('Đã thêm nhà phân phối mới.', 'success');
      }
      supplierModal.hide();
      await loadSuppliers();
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elSupplierForm, err.details);
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  async function deleteSupplier(id) {
    const sup = suppliers.find((s) => s.id === id);
    if (!sup || !isOwner) return;
    const ok = await Ui.confirmModal({
      title: 'Ngừng hợp tác với nhà phân phối?',
      message: `Ẩn nhà phân phối "${sup.name}"?\n\n`
        + '• Sản phẩm đang gắn NPP này VẪN GIỮ tên NPP và vẫn bán bình thường.\n'
        + '• Không chọn được NPP này cho sản phẩm mới hoặc phiếu nhập mới.\n'
        + '• Có thể khôi phục lại sau.',
      confirmText: 'Ẩn nhà phân phối',
      confirmClass: 'btn-danger',
    });
    if (!ok) return;
    try {
      const res = await Api.del(`/api/suppliers/${id}`);
      const count = res && res.productCount ? res.productCount : 0;
      Ui.toast(count > 0
        ? `Đã ẩn "${sup.name}". ${count} sản phẩm vẫn giữ tên NPP này.`
        : `Đã ẩn "${sup.name}".`, 'success', 5000);
      await loadSuppliers();
      await searchProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /** Hợp tác lại với NPP đã ngừng (POST /api/suppliers/{id}/restore). */
  async function restoreSupplier(id) {
    try {
      const sup = await Api.post(`/api/suppliers/${id}/restore`);
      Ui.toast(`Đã khôi phục nhà phân phối "${sup.name}".`, 'success');
      await loadSuppliers();
      await searchProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== 3. SẢN PHẨM ====================
  async function searchProducts() {
    const params = new URLSearchParams();
    const q = elQ.value.trim();
    const categoryId = elFilterCat.value;
    if (q) params.set('q', q);
    if (categoryId) params.set('categoryId', categoryId);
    if (showHidden) params.set('includeInactive', 'true');

    try {
      products = await Api.get('/api/products' + (params.toString() ? '?' + params : ''));
      elBadgeProduct.textContent = String(products.length);
      renderProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  function renderProducts() {
    if (products.length === 0) {
      elProductRows.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">Không tìm thấy sản phẩm nào.</td></tr>';
      elProductCards.innerHTML = '<div class="text-center py-4 text-muted bg-white border rounded-3">Không tìm thấy sản phẩm nào.</div>';
      return;
    }

    elProductRows.innerHTML = products.map((p) => `
      <tr class="${isOwner ? 'clickable-row' : ''} ${p.active === false ? 'is-hidden-item' : ''}" ${isOwner ? `data-prod-edit="${p.id}"` : ''}>
        <td>
          <div class="fw-bold">${Ui.esc(p.name)}${p.active === false ? hiddenBadge('Ngừng kinh doanh') : ''}</div>
          <div class="small text-muted">
            ${p.code ? Ui.esc(p.code) : 'Chưa có mã'}${supplierText(p)}
          </div>
          ${restoreButton(p)}
        </td>
        <td>${Ui.esc(p.categoryName)}${p.categoryActive === false ? ' <span class="small text-muted">(nhóm đã ẩn)</span>' : ''}</td>
        <td>${Ui.esc(p.unit)}</td>
        <td class="money fw-bold text-primary">${Api.money(p.salePrice)}</td>
        <td class="money text-muted owner-only-col">${Api.money(p.costPrice)}</td>
        <td class="money fw-bold">${Api.qty(p.stockQty)}</td>
        <td>${Ui.stockBadge(p.stockStatus)}</td>
      </tr>`).join('');

    elProductCards.innerHTML = products.map((p) => {
      const cardCls = p.stockStatus === 'OUT' ? 'row-out' : (p.stockStatus === 'LOW' ? 'row-low' : '');
      return `
        <div class="mobile-card ${cardCls} ${isOwner ? 'clickable-row' : ''} ${p.active === false ? 'is-hidden-item' : ''}" ${isOwner ? `data-prod-edit="${p.id}"` : ''}>
          <div class="d-flex justify-content-between align-items-start gap-2">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(p.name)}${p.active === false ? hiddenBadge('Ngừng kinh doanh') : ''}</div>
              ${restoreButton(p)}
              <div class="small text-muted">${Ui.esc(p.categoryName)} · ĐVT: ${Ui.esc(p.unit)}</div>
            </div>
            <div class="text-end flex-shrink-0">
              <div class="fw-bold text-primary money">${Api.money(p.salePrice)}</div>
              ${Ui.stockBadge(p.stockStatus)}
            </div>
          </div>
          <div class="d-flex justify-content-between align-items-center mt-2 pt-2 border-top small">
            <span>Tồn kho: <strong>${Api.qty(p.stockQty)}</strong> ${Ui.esc(p.unit)}</span>
            ${isOwner ? '<span class="text-primary fw-semibold">Bấm để sửa ›</span>' : ''}
          </div>
        </div>`;
    }).join('');
  }

  /** " · Tên NPP" (kèm "(ngừng hợp tác)" nếu NPP đã ẩn). */
  function supplierText(p) {
    if (!p.supplierName) return '';
    return ' · ' + Ui.esc(p.supplierName) + (p.supplierActive === false ? ' (ngừng hợp tác)' : '');
  }

  /** Nút "Kinh doanh lại" cho sản phẩm đã ngừng (chỉ CHỦ). */
  function restoreButton(p) {
    if (!isOwner || p.active !== false) return '';
    return `<button type="button" class="btn btn-outline-success btn-sm mt-1" data-prod-restore="${p.id}">Kinh doanh lại</button>`;
  }

  /** Kinh doanh lại sản phẩm (POST /api/products/{id}/restore). */
  async function restoreProduct(id) {
    try {
      const prod = await Api.post(`/api/products/${id}/restore`);
      Ui.toast(`"${prod.name}" đã được kinh doanh lại.`, 'success');
      await searchProducts();
    } catch (err) {
      // CATEGORY_INACTIVE: nhóm của sản phẩm đang bị ẩn -> backend nhắc khôi phục nhóm trước.
      Ui.toast(Ui.errorMessage(err), 'danger', 6000);
    }
  }

  function updatePricePreviews() {
    elProdSalePreview.textContent = Api.money(Ui.parseMoney(elProdSalePrice.value, 0));
    elProdCostPreview.textContent = Api.money(Ui.parseMoney(elProdCostPrice.value, 0));
  }

  function openProductModal(prod = null) {
    if (!isOwner) return;
    Ui.clearFieldErrors(elProductForm);
    const isEdit = Boolean(prod);

    document.getElementById('productModalTitle').textContent = isEdit ? 'Sửa thông tin sản phẩm' : 'Thêm sản phẩm mới';
    elProdId.value = isEdit ? String(prod.id) : '';
    elProdName.value = isEdit ? prod.name : '';
    elProdCode.value = isEdit ? (prod.code || '') : '';
    // Đổ lại 2 ô chọn, giữ nhóm / NPP hiện tại của sản phẩm kể cả khi chúng đã bị ẩn (xem đầu file).
    fillCategorySelect(isEdit ? prod.categoryId : null);
    fillSupplierSelect(isEdit ? prod.supplierId : null);
    const firstActiveCat = activeOnly(categories)[0];
    elProdCategory.value = isEdit ? String(prod.categoryId) : (firstActiveCat ? String(firstActiveCat.id) : '');
    elProdSupplier.value = isEdit && prod.supplierId ? String(prod.supplierId) : '';
    elProdUnit.value = isEdit ? prod.unit : '';
    elProdSalePrice.value = isEdit ? String(prod.salePrice) : '';
    elProdCostPrice.value = isEdit ? String(prod.costPrice) : '';
    elProdThreshold.value = isEdit ? String(prod.lowStockThreshold ?? 0) : '0';
    elProdInitialStock.value = '0';

    elProdInitialWrap.classList.toggle('d-none', isEdit);
    elProdCurrentWrap.classList.toggle('d-none', !isEdit);
    elBtnDeleteProduct.classList.toggle('d-none', !isEdit || prod.active === false);
    if (isEdit) elProdCurrentText.textContent = `${Api.qty(prod.stockQty)} ${prod.unit}`;

    updatePricePreviews();
    productModal.show();
    setTimeout(() => elProdName.focus(), 180);
  }

  async function saveProduct(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elProductForm);
    const id = elProdId.value;
    const isEdit = Boolean(id);

    const errors = {};
    const name = elProdName.value.trim();
    const categoryId = elProdCategory.value ? Number(elProdCategory.value) : null;
    const unit = elProdUnit.value.trim();
    const salePriceRaw = elProdSalePrice.value.trim();
    const costPriceRaw = elProdCostPrice.value.trim();

    if (!name) errors.name = 'Vui lòng nhập tên sản phẩm.';
    if (!categoryId) errors.categoryId = 'Vui lòng chọn nhóm hàng.';
    if (!unit) errors.unit = 'Vui lòng nhập đơn vị tính.';
    // Kiểm tra số CHẶT: gõ chữ / số lẻ / số âm / quá lớn -> báo lỗi đúng ô (trước đây "abc" âm thầm thành 0 đ).
    const salePrice = Ui.checkMoney(salePriceRaw, 'Giá bán');
    const costPrice = Ui.checkMoney(costPriceRaw, 'Giá nhập');
    const threshold = Ui.checkQty(elProdThreshold.value, 'Ngưỡng sắp hết', { required: false, positive: false });
    const initial = isEdit ? { value: 0, error: null }
      : Ui.checkQty(elProdInitialStock.value, 'Tồn đầu kỳ', { required: false, positive: false });
    if (salePrice.error) errors.salePrice = salePrice.error;
    if (costPrice.error) errors.costPrice = costPrice.error;
    if (threshold.error) errors.lowStockThreshold = threshold.error;
    if (initial.error) errors.initialStock = initial.error;

    if (Object.keys(errors).length > 0) {
      Ui.applyValidationErrors(elProductForm, errors);
      Ui.toast(Object.values(errors)[0], 'warning');
      return;
    }
    // Giá bán thấp hơn giá nhập: vẫn cho lưu (có lúc bán xả hàng) nhưng hỏi lại cho chắc.
    if (salePrice.value < costPrice.value) {
      const okLoss = await Ui.confirmModal({
        title: 'Giá bán thấp hơn giá nhập?',
        message: `Giá bán ${Api.money(salePrice.value)} thấp hơn giá nhập ${Api.money(costPrice.value)} – bán sẽ bị lỗ.\nVẫn lưu?`,
        confirmText: 'Vẫn lưu',
        confirmClass: 'btn-warning',
      });
      if (!okLoss) return;
    }

    const body = {
      code: elProdCode.value.trim() || null,
      name,
      categoryId,
      supplierId: elProdSupplier.value ? Number(elProdSupplier.value) : null,
      unit,
      salePrice: salePrice.value,
      costPrice: costPrice.value,
      lowStockThreshold: threshold.value ?? 0,
    };
    if (!isEdit) body.initialStock = initial.value ?? 0;

    const btn = document.getElementById('btn-save-product');
    btn.disabled = true;
    try {
      if (isEdit) {
        await Api.put(`/api/products/${id}`, body);
        Ui.toast(`Đã cập nhật "${name}".`, 'success');
      } else {
        await Api.post('/api/products', body);
        Ui.toast(`Đã thêm sản phẩm "${name}".`, 'success');
      }
      productModal.hide();
      await searchProducts();
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elProductForm, err.details);
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  async function deleteCurrentProduct() {
    const id = Number(elProdId.value);
    const prod = products.find((p) => p.id === id);
    if (!prod || !isOwner) return;
    const ok = await Ui.confirmModal({
      title: 'Ngừng kinh doanh sản phẩm?',
      message: `Bạn chắc chắn muốn ngừng kinh doanh "${prod.name}"?\nSản phẩm sẽ bị ẩn khỏi màn hình bán hàng nhưng đơn hàng cũ vẫn được giữ nguyên.`,
      confirmText: 'Ngừng kinh doanh',
      confirmClass: 'btn-danger',
    });
    if (!ok) return;
    try {
      await Api.del(`/api/products/${id}`);
      productModal.hide();
      Ui.toast(`Đã ngừng kinh doanh "${prod.name}".`, 'success');
      await searchProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== GẮN SỰ KIỆN ====================
  elQ.addEventListener('input', () => { clearTimeout(searchTimer); searchTimer = setTimeout(searchProducts, 250); });
  elFilterCat.addEventListener('change', searchProducts);
  document.getElementById('btn-add-product').addEventListener('click', () => openProductModal(null));

  [elProductRows, elProductCards].forEach((container) => {
    container.addEventListener('click', (e) => {
      if (!isOwner) return;
      // Nút "Kinh doanh lại" nằm TRONG dòng có thể bấm để sửa -> xử lý trước và dừng.
      const restoreBtn = e.target.closest('[data-prod-restore]');
      if (restoreBtn) {
        restoreProduct(Number(restoreBtn.dataset.prodRestore));
        return;
      }
      const target = e.target.closest('[data-prod-edit]');
      if (!target) return;
      const prod = products.find((p) => p.id === Number(target.dataset.prodEdit));
      if (prod) openProductModal(prod);
    });
  });

  elProdSalePrice.addEventListener('input', updatePricePreviews);
  elProdCostPrice.addEventListener('input', updatePricePreviews);
  elProductForm.addEventListener('submit', saveProduct);
  elBtnDeleteProduct.addEventListener('click', deleteCurrentProduct);

  document.getElementById('btn-add-category').addEventListener('click', () => openCategoryModal(null));
  elCategoryForm.addEventListener('submit', saveCategory);
  elCategoryList.addEventListener('click', (e) => {
    if (!isOwner) return;
    const editBtn = e.target.closest('[data-cat-edit]');
    if (editBtn) {
      const cat = categories.find((c) => c.id === Number(editBtn.dataset.catEdit));
      if (cat) openCategoryModal(cat);
      return;
    }
    const delBtn = e.target.closest('[data-cat-del]');
    if (delBtn) {
      deleteCategory(Number(delBtn.dataset.catDel));
      return;
    }
    const restoreBtn = e.target.closest('[data-cat-restore]');
    if (restoreBtn) restoreCategory(Number(restoreBtn.dataset.catRestore));
  });

  document.getElementById('btn-add-supplier').addEventListener('click', () => openSupplierModal(null));
  elSupplierForm.addEventListener('submit', saveSupplier);
  [elSupplierRows, elSupplierCards].forEach((container) => {
    container.addEventListener('click', (e) => {
      if (!isOwner) return;
      const editBtn = e.target.closest('[data-sup-edit]');
      if (editBtn) {
        const sup = suppliers.find((s) => s.id === Number(editBtn.dataset.supEdit));
        if (sup) openSupplierModal(sup);
        return;
      }
      const delBtn = e.target.closest('[data-sup-del]');
      if (delBtn) {
        deleteSupplier(Number(delBtn.dataset.supDel));
        return;
      }
      const restoreBtn = e.target.closest('[data-sup-restore]');
      if (restoreBtn) restoreSupplier(Number(restoreBtn.dataset.supRestore));
    });
  });

  // Công tắc "Hiện cả mục đã ẩn": vẽ lại cả 3 tab (danh mục đã có sẵn đủ, sản phẩm thì tải lại).
  elShowHidden.addEventListener('change', async () => {
    showHidden = elShowHidden.checked;
    renderCategories();
    renderSuppliers();
    await loadCategories();   // bộ lọc nhóm hàng có / không có nhóm đã ẩn
    await searchProducts();
  });

  // ==================== KHỞI CHẠY ====================
  async function init() {
    const me = await Ui.ready();
    if (me.role === 'ADMIN') return;
    isOwner = me.role === 'OWNER';

    try {
      await Promise.all([loadCategories(), loadSuppliers()]);
      await searchProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
