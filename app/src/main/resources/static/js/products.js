/**
 * FILE: static/js/products.js
 * THUỘC MODULE: Danh mục (Sản phẩm, Nhóm hàng, Nhà phân phối).
 * AI GỌI NÓ: static/products.html.
 *
 * CÔNG DỤNG:
 * - Tìm kiếm, thêm, sửa, ngừng kinh doanh sản phẩm (API mục 4.5).
 * - Xem, thêm, sửa, ẩn nhóm hàng (API mục 4.3) và nhà phân phối (API mục 4.4).
 * - Hiển thị bảng trên PC và chuyển sang thẻ (card) trên điện thoại để không có thanh cuộn ngang ở 360px.
 */
(() => {
  // Dữ liệu đang nạp trong trang
  let products = [];
  let categories = [];
  let suppliers = [];
  let searchTimer = null;

  // Tham chiếu DOM – tab Sản phẩm
  const elQ = document.getElementById('q');
  const elFilterCat = document.getElementById('category');
  const elProductRows = document.getElementById('product-rows');
  const elProductCards = document.getElementById('product-cards');
  const elBadgeProduct = document.getElementById('badge-product-count');
  const elBadgeCategory = document.getElementById('badge-category-count');
  const elBadgeSupplier = document.getElementById('badge-supplier-count');

  // Modal Sản phẩm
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

  // Modal Nhóm hàng
  const categoryModal = new bootstrap.Modal(document.getElementById('categoryModal'));
  const elCategoryList = document.getElementById('category-list');
  const elCategoryForm = document.getElementById('category-form');
  const elCatId = document.getElementById('cat-id');
  const elCatName = document.getElementById('cat-name');

  // Modal Nhà phân phối
  const supplierModal = new bootstrap.Modal(document.getElementById('supplierModal'));
  const elSupplierRows = document.getElementById('supplier-rows');
  const elSupplierCards = document.getElementById('supplier-cards');
  const elSupplierForm = document.getElementById('supplier-form');
  const elSupId = document.getElementById('sup-id');
  const elSupName = document.getElementById('sup-name');
  const elSupPhone = document.getElementById('sup-phone');
  const elSupAddress = document.getElementById('sup-address');
  const elSupNote = document.getElementById('sup-note');

  // ==================== 1. NHÓM HÀNG ====================

  /**
   * Tải danh sách nhóm hàng (GET /api/categories) và cập nhật đồng thời:
   * - ô lọc nhóm ở tab Sản phẩm
   * - ô chọn nhóm trong modal Sản phẩm
   * - danh sách quản lý ở tab Nhóm hàng
   */
  async function loadCategories() {
    categories = await Api.get('/api/categories');
    elBadgeCategory.textContent = String(categories.length);

    // Giữ lại giá trị lọc người dùng đang chọn nếu còn tồn tại
    const prevFilter = elFilterCat.value;
    elFilterCat.innerHTML = '<option value="">Tất cả nhóm hàng</option>' +
      categories.map((c) => `<option value="${c.id}">${Ui.esc(c.name)}</option>`).join('');
    if (categories.some((c) => String(c.id) === prevFilter)) {
      elFilterCat.value = prevFilter;
    }

    elProdCategory.innerHTML = categories.length === 0
      ? '<option value="">-- Chưa có nhóm hàng --</option>'
      : categories.map((c) => `<option value="${c.id}">${Ui.esc(c.name)}</option>`).join('');

    renderCategories();
  }

  /** Vẽ danh sách nhóm hàng ở tab Nhóm hàng. */
  function renderCategories() {
    if (categories.length === 0) {
      elCategoryList.innerHTML = '<div class="text-center text-muted py-4 bg-white border rounded">Chưa có nhóm hàng nào.</div>';
      return;
    }
    elCategoryList.innerHTML = categories.map((c) => `
      <div class="bg-white border rounded p-3 d-flex justify-content-between align-items-center flex-wrap gap-2">
        <div class="fw-bold">${Ui.esc(c.name)}</div>
        <div class="d-flex gap-2">
          <button type="button" class="btn btn-outline-primary btn-sm" data-cat-edit="${c.id}">Sửa</button>
          <button type="button" class="btn btn-outline-danger btn-sm" data-cat-del="${c.id}">Ẩn nhóm</button>
        </div>
      </div>`).join('');
  }

  /** Mở modal thêm hoặc sửa nhóm hàng. */
  function openCategoryModal(cat = null) {
    Ui.clearFieldErrors(elCategoryForm);
    elCatId.value = cat ? String(cat.id) : '';
    elCatName.value = cat ? cat.name : '';
    document.getElementById('categoryModalTitle').textContent = cat ? 'Sửa nhóm hàng' : 'Thêm nhóm hàng';
    categoryModal.show();
    setTimeout(() => elCatName.focus(), 200);
  }

  /** Lưu nhóm hàng (POST hoặc PUT /api/categories). */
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
      if (err.code === 'VALIDATION_ERROR') {
        Ui.applyValidationErrors(elCategoryForm, err.details);
      }
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  /** Ẩn (xoá mềm) nhóm hàng sau khi hỏi xác nhận. */
  async function deleteCategory(id) {
    const cat = categories.find((c) => c.id === id);
    if (!cat) return;
    const ok = await Ui.confirmModal({
      title: 'Ẩn nhóm hàng?',
      message: `Bạn chắc chắn muốn ẩn nhóm hàng "${cat.name}"?\nDữ liệu cũ vẫn được giữ an toàn.`,
      confirmText: 'Ẩn nhóm hàng',
      confirmClass: 'btn-danger',
    });
    if (!ok) return;
    try {
      await Api.del(`/api/categories/${id}`);
      Ui.toast(`Đã ẩn nhóm "${cat.name}".`, 'success');
      await loadCategories();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== 2. NHÀ PHÂN PHỐI ====================

  /** Tải danh sách nhà phân phối (GET /api/suppliers) và đổ vào dropdown + tab Nhà phân phối. */
  async function loadSuppliers() {
    suppliers = await Api.get('/api/suppliers');
    elBadgeSupplier.textContent = String(suppliers.length);

    elProdSupplier.innerHTML = '<option value="">-- Không chọn --</option>' +
      suppliers.map((s) => `<option value="${s.id}">${Ui.esc(s.name)}</option>`).join('');

    renderSuppliers();
  }

  /** Vẽ danh sách nhà phân phối (bảng trên PC, thẻ trên điện thoại). */
  function renderSuppliers() {
    if (suppliers.length === 0) {
      elSupplierRows.innerHTML = '<tr><td colspan="5" class="text-center py-4 text-muted">Chưa có nhà phân phối nào.</td></tr>';
      elSupplierCards.innerHTML = '<div class="text-center py-4 text-muted bg-white border rounded">Chưa có nhà phân phối nào.</div>';
      return;
    }

    elSupplierRows.innerHTML = suppliers.map((s) => `
      <tr>
        <td class="fw-bold">${Ui.esc(s.name)}</td>
        <td>${Ui.esc(s.phone || '-')}</td>
        <td>${Ui.esc(s.address || '-')}</td>
        <td class="small text-muted">${Ui.esc(s.note || '-')}</td>
        <td class="text-end text-nowrap">
          <button type="button" class="btn btn-outline-primary btn-sm me-1" data-sup-edit="${s.id}">Sửa</button>
          <button type="button" class="btn btn-outline-danger btn-sm" data-sup-del="${s.id}">Ẩn</button>
        </td>
      </tr>`).join('');

    elSupplierCards.innerHTML = suppliers.map((s) => `
      <div class="mobile-card">
        <div class="fw-bold mb-1">${Ui.esc(s.name)}</div>
        ${s.phone ? `<div class="small">SĐT: <strong>${Ui.esc(s.phone)}</strong></div>` : ''}
        ${s.address ? `<div class="small text-muted">Địa chỉ: ${Ui.esc(s.address)}</div>` : ''}
        ${s.note ? `<div class="small text-muted">Ghi chú: ${Ui.esc(s.note)}</div>` : ''}
        <div class="d-flex gap-2 mt-2 pt-2 border-top">
          <button type="button" class="btn btn-outline-primary btn-sm flex-fill" data-sup-edit="${s.id}">Sửa</button>
          <button type="button" class="btn btn-outline-danger btn-sm flex-fill" data-sup-del="${s.id}">Ẩn NPP</button>
        </div>
      </div>`).join('');
  }

  /** Mở modal thêm hoặc sửa nhà phân phối. */
  function openSupplierModal(sup = null) {
    Ui.clearFieldErrors(elSupplierForm);
    elSupId.value = sup ? String(sup.id) : '';
    elSupName.value = sup ? sup.name : '';
    elSupPhone.value = sup ? (sup.phone || '') : '';
    elSupAddress.value = sup ? (sup.address || '') : '';
    elSupNote.value = sup ? (sup.note || '') : '';
    document.getElementById('supplierModalTitle').textContent = sup ? 'Sửa nhà phân phối' : 'Thêm nhà phân phối';
    supplierModal.show();
    setTimeout(() => elSupName.focus(), 200);
  }

  /** Lưu nhà phân phối (POST hoặc PUT /api/suppliers). */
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
      if (err.code === 'VALIDATION_ERROR') {
        Ui.applyValidationErrors(elSupplierForm, err.details);
      }
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  /** Ẩn nhà phân phối sau khi hỏi xác nhận. */
  async function deleteSupplier(id) {
    const sup = suppliers.find((s) => s.id === id);
    if (!sup) return;
    const ok = await Ui.confirmModal({
      title: 'Ẩn nhà phân phối?',
      message: `Bạn chắc chắn muốn ẩn nhà phân phối "${sup.name}"?`,
      confirmText: 'Ẩn nhà phân phối',
      confirmClass: 'btn-danger',
    });
    if (!ok) return;
    try {
      await Api.del(`/api/suppliers/${id}`);
      Ui.toast(`Đã ẩn "${sup.name}".`, 'success');
      await loadSuppliers();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== 3. SẢN PHẨM ====================

  /** Tìm và tải danh sách sản phẩm theo từ khoá & nhóm (GET /api/products). */
  async function searchProducts() {
    const params = new URLSearchParams();
    const q = elQ.value.trim();
    const categoryId = elFilterCat.value;
    if (q) params.set('q', q);
    if (categoryId) params.set('categoryId', categoryId);

    try {
      products = await Api.get('/api/products' + (params.toString() ? '?' + params : ''));
      elBadgeProduct.textContent = String(products.length);
      renderProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /**
   * Vẽ danh sách sản phẩm:
   * - Trên PC (>= 768px): bảng đầy đủ cột, bấm vào dòng để mở hộp Sửa.
   * - Trên điện thoại (< 768px): thẻ (card) dễ chạm, ẩn cột phụ (giá nhập, NPP) để không cuộn ngang.
   */
  function renderProducts() {
    if (products.length === 0) {
      elProductRows.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">Không tìm thấy sản phẩm nào.</td></tr>';
      elProductCards.innerHTML = '<div class="text-center py-4 text-muted bg-white border rounded">Không tìm thấy sản phẩm nào.</div>';
      return;
    }

    elProductRows.innerHTML = products.map((p) => `
      <tr class="clickable-row" data-prod-edit="${p.id}">
        <td>
          <div class="fw-bold">${Ui.esc(p.name)}</div>
          <div class="small text-muted">
            ${p.code ? Ui.esc(p.code) : 'Chưa có mã'}${p.supplierName ? ' · ' + Ui.esc(p.supplierName) : ''}
          </div>
        </td>
        <td>${Ui.esc(p.categoryName)}</td>
        <td>${Ui.esc(p.unit)}</td>
        <td class="money fw-bold text-primary">${Api.money(p.salePrice)}</td>
        <td class="money text-muted owner-only-col">${Api.money(p.costPrice)}</td>
        <td class="money fw-bold">${Api.qty(p.stockQty)}</td>
        <td>${Ui.stockBadge(p.stockStatus)}</td>
      </tr>`).join('');

    elProductCards.innerHTML = products.map((p) => {
      const cardCls = p.stockStatus === 'OUT' ? 'row-out' : (p.stockStatus === 'LOW' ? 'row-low' : '');
      return `
        <div class="mobile-card clickable-row ${cardCls}" data-prod-edit="${p.id}">
          <div class="d-flex justify-content-between align-items-start gap-2">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(p.name)}</div>
              <div class="small text-muted">${Ui.esc(p.categoryName)} · ĐVT: ${Ui.esc(p.unit)}</div>
            </div>
            <div class="text-end flex-shrink-0">
              <div class="fw-bold text-primary money">${Api.money(p.salePrice)}</div>
              ${Ui.stockBadge(p.stockStatus)}
            </div>
          </div>
          <div class="d-flex justify-content-between align-items-center mt-2 pt-2 border-top small">
            <span>Tồn kho: <strong>${Api.qty(p.stockQty)}</strong> ${Ui.esc(p.unit)}</span>
            <span class="text-primary fw-semibold">Bấm để sửa ›</span>
          </div>
        </div>`;
    }).join('');
  }

  /** Cập nhật dòng hiển thị giá có dấu chấm nghìn dưới ô nhập Giá bán / Giá nhập. */
  function updatePricePreviews() {
    elProdSalePreview.textContent = Api.money(Ui.parseMoney(elProdSalePrice.value, 0));
    elProdCostPreview.textContent = Api.money(Ui.parseMoney(elProdCostPrice.value, 0));
  }

  /**
   * Mở modal Thêm mới (prod = null) hoặc Sửa sản phẩm (prod != null).
   * Lưu ý mục 4.5: khi sửa sẽ ẩn ô "Tồn đầu kỳ" vì tồn kho chỉ chỉnh ở mục Kho.
   */
  function openProductModal(prod = null) {
    Ui.clearFieldErrors(elProductForm);
    const isEdit = Boolean(prod);

    document.getElementById('productModalTitle').textContent = isEdit ? 'Sửa thông tin sản phẩm' : 'Thêm sản phẩm mới';
    elProdId.value = isEdit ? String(prod.id) : '';
    elProdName.value = isEdit ? prod.name : '';
    elProdCode.value = isEdit ? (prod.code || '') : '';
    elProdCategory.value = isEdit ? String(prod.categoryId) : (categories[0] ? String(categories[0].id) : '');
    elProdSupplier.value = isEdit && prod.supplierId ? String(prod.supplierId) : '';
    elProdUnit.value = isEdit ? prod.unit : '';
    elProdSalePrice.value = isEdit ? String(prod.salePrice) : '';
    elProdCostPrice.value = isEdit ? String(prod.costPrice) : '';
    elProdThreshold.value = isEdit ? String(prod.lowStockThreshold ?? 0) : '0';
    elProdInitialStock.value = '0';

    // Chuyển đổi hiển thị giữa Tồn đầu kỳ (thêm mới) và Tồn hiện tại (sửa)
    elProdInitialWrap.classList.toggle('d-none', isEdit);
    elProdCurrentWrap.classList.toggle('d-none', !isEdit);
    elBtnDeleteProduct.classList.toggle('d-none', !isEdit);
    if (isEdit) {
      elProdCurrentText.textContent = `${Api.qty(prod.stockQty)} ${prod.unit}`;
    }

    updatePricePreviews();
    productModal.show();
    setTimeout(() => elProdName.focus(), 200);
  }

  /** Lưu sản phẩm mới (POST /api/products) hoặc cập nhật sản phẩm (PUT /api/products/{id}). */
  async function saveProduct(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elProductForm);

    const id = elProdId.value;
    const isEdit = Boolean(id);

    // Bước 1: Kiểm tra dữ liệu bắt buộc cơ bản phía giao diện
    const errors = {};
    const name = elProdName.value.trim();
    const categoryId = elProdCategory.value ? Number(elProdCategory.value) : null;
    const unit = elProdUnit.value.trim();
    const salePriceRaw = elProdSalePrice.value.trim();
    const costPriceRaw = elProdCostPrice.value.trim();

    if (!name) errors.name = 'Vui lòng nhập tên sản phẩm.';
    if (!categoryId) errors.categoryId = 'Vui lòng chọn nhóm hàng.';
    if (!unit) errors.unit = 'Vui lòng nhập đơn vị tính.';
    if (salePriceRaw === '') errors.salePrice = 'Vui lòng nhập giá bán.';
    if (costPriceRaw === '') errors.costPrice = 'Vui lòng nhập giá nhập.';

    if (Object.keys(errors).length > 0) {
      Ui.applyValidationErrors(elProductForm, errors);
      Ui.toast('Vui lòng điền đầy đủ các ô có dấu *.', 'warning');
      return;
    }

    // Bước 2: Đóng gói JSON đúng chuẩn mục 4.5
    const body = {
      code: elProdCode.value.trim() || null,
      name,
      categoryId,
      supplierId: elProdSupplier.value ? Number(elProdSupplier.value) : null,
      unit,
      salePrice: Ui.parseMoney(salePriceRaw, 0),
      costPrice: Ui.parseMoney(costPriceRaw, 0),
      lowStockThreshold: Math.max(0, Ui.parseQty(elProdThreshold.value, 0)),
    };
    if (!isEdit) {
      body.initialStock = Math.max(0, Ui.parseQty(elProdInitialStock.value, 0));
    }

    // Bước 3: Gửi lên backend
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
      if (err.code === 'VALIDATION_ERROR') {
        Ui.applyValidationErrors(elProductForm, err.details);
      }
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  /** Ngừng kinh doanh (ẩn) sản phẩm hiện đang mở trong modal sau khi hỏi xác nhận. */
  async function deleteCurrentProduct() {
    const id = Number(elProdId.value);
    const prod = products.find((p) => p.id === id);
    if (!prod) return;

    const ok = await Ui.confirmModal({
      title: 'Ngừng kinh doanh sản phẩm?',
      message: `Bạn chắc chắn muốn ngừng kinh doanh "${prod.name}"?\nSản phẩm sẽ bị ẩn khỏi màn hình bán hàng nhưng các đơn hàng cũ vẫn được giữ nguyên.`,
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

  // Tìm kiếm & lọc sản phẩm
  elQ.addEventListener('input', () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(searchProducts, 250);
  });
  elFilterCat.addEventListener('change', searchProducts);
  document.getElementById('btn-add-product').addEventListener('click', () => openProductModal(null));

  // Bấm vào dòng bảng hoặc thẻ sản phẩm -> mở hộp Sửa
  [elProductRows, elProductCards].forEach((container) => {
    container.addEventListener('click', (e) => {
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

  // Nhóm hàng
  document.getElementById('btn-add-category').addEventListener('click', () => openCategoryModal(null));
  elCategoryForm.addEventListener('submit', saveCategory);
  elCategoryList.addEventListener('click', (e) => {
    const editBtn = e.target.closest('[data-cat-edit]');
    if (editBtn) {
      const cat = categories.find((c) => c.id === Number(editBtn.dataset.catEdit));
      if (cat) openCategoryModal(cat);
      return;
    }
    const delBtn = e.target.closest('[data-cat-del]');
    if (delBtn) deleteCategory(Number(delBtn.dataset.catDel));
  });

  // Nhà phân phối
  document.getElementById('btn-add-supplier').addEventListener('click', () => openSupplierModal(null));
  elSupplierForm.addEventListener('submit', saveSupplier);
  [elSupplierRows, elSupplierCards].forEach((container) => {
    container.addEventListener('click', (e) => {
      const editBtn = e.target.closest('[data-sup-edit]');
      if (editBtn) {
        const sup = suppliers.find((s) => s.id === Number(editBtn.dataset.supEdit));
        if (sup) openSupplierModal(sup);
        return;
      }
      const delBtn = e.target.closest('[data-sup-del]');
      if (delBtn) deleteSupplier(Number(delBtn.dataset.supDel));
    });
  });

  // ==================== KHỞI CHẠY TRANG ====================
  async function init() {
    try {
      await Promise.all([loadCategories(), loadSuppliers()]);
      await searchProducts();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
