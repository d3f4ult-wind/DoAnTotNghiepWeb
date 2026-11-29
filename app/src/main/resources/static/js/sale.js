/**
 * FILE: static/js/sale.js
 * THUỘC MODULE: Bán hàng (màn hình index.html).
 * AI GỌI NÓ: static/index.html.
 *
 * CÔNG DỤNG:
 * - Tìm kiếm sản phẩm nhanh theo tên hoặc mã (GET /api/products?q=&categoryId=), hiện tồn kho & badge ngay lập tức.
 * - Quản lý giỏ hàng (đơn nháp) trên trình duyệt, lưu tạm vào localStorage để tải lại trang không mất đơn.
 * - Tính tổng tiền, giảm giá, kiểm tra trạng thái thanh toán (Trả đủ / Đặt cọc – còn nợ / Nợ toàn bộ).
 * - Gửi POST /api/orders khi bấm xác nhận; xử lý 409 INSUFFICIENT_STOCK để cho phép "Quay lại sửa đơn" hoặc "Vẫn bán".
 */
(() => {
  // Khóa lưu giỏ hàng nháp trên trình duyệt (chỉ nằm ở máy người bán, chưa gửi lên server)
  const DRAFT_KEY = 'qlbh_sale_draft_v1';

  // Trạng thái trong bộ nhớ của trang bán hàng
  let searchResults = [];     // Danh sách sản phẩm trả về từ API tìm kiếm gần nhất
  let cart = [];              // Mảng các món trong giỏ: { productId, code, name, unit, listPrice, unitPrice, quantity, stockQty, stockStatus }
  let pendingOrderPayload = null; // Lưu tạm body đơn hàng nếu gặp 409 INSUFFICIENT_STOCK để gửi lại với allowNegativeStock: true
  let searchTimer = null;     // Bộ đếm debounce 250ms khi gõ ô tìm kiếm

  // Tham chiếu các phần tử HTML dùng nhiều lần
  const elSearchQ = document.getElementById('sale-search-q');
  const elSearchCat = document.getElementById('sale-search-cat');
  const elSearchStatus = document.getElementById('sale-search-status');
  const elSearchResults = document.getElementById('sale-search-results');

  const elCartItems = document.getElementById('cart-items');
  const elCartCountBadge = document.getElementById('cart-count-badge');
  const elSeller = document.getElementById('sale-seller');
  const elDiscount = document.getElementById('sale-discount');
  const elDiscountPreview = document.getElementById('sale-discount-preview');
  const elCustomerName = document.getElementById('sale-customer-name');
  const elCustomerPhone = document.getElementById('sale-customer-phone');
  const elNote = document.getElementById('sale-note');

  const elSubtotal = document.getElementById('summary-subtotal');
  const elSummaryDiscount = document.getElementById('summary-discount');
  const elTotal = document.getElementById('summary-total');
  const elMobileBarTotal = document.getElementById('mobile-bar-total');
  const elSuccessBanner = document.getElementById('order-success-banner');

  const paymentModalEl = document.getElementById('paymentModal');
  const paymentModal = new bootstrap.Modal(paymentModalEl);
  const elPayTotal = document.getElementById('pay-modal-total');
  const elPayMeta = document.getElementById('pay-modal-meta');
  const elPayPaid = document.getElementById('pay-paid-amount');
  const elPayPaidPreview = document.getElementById('pay-paid-preview');
  const elPayPaidError = document.getElementById('pay-paid-error');
  const elPayStatusBox = document.getElementById('pay-status-box');
  const elBtnSubmitOrder = document.getElementById('btn-submit-order');

  const shortageModalEl = document.getElementById('shortageModal');
  const shortageModal = new bootstrap.Modal(shortageModalEl);
  const elShortageRows = document.getElementById('shortage-rows');
  const elBtnForceSell = document.getElementById('btn-force-sell');

  /**
   * Tính tiền của một dòng hàng (làm tròn đến đồng giống backend).
   * Ví dụ: giá 45.000 đ × 2,5 m² = 112.500 đ.
   *
   * @param item món trong giỏ
   * @return số nguyên VND
   */
  function calcLineTotal(item) {
    return Math.round(Number(item.unitPrice || 0) * Number(item.quantity || 0));
  }

  /**
   * Tính tổng tiền hàng, giảm giá và tổng thanh toán hiện tại của giỏ.
   * Kết quả chỉ để hiển thị tức thì; khi lưu đơn backend sẽ tự tính lại làm chuẩn.
   */
  function calcTotals() {
    // reduce(): cộng dồn thành tiền của từng món trong mảng cart bắt đầu từ 0
    const subtotal = cart.reduce((sum, item) => sum + calcLineTotal(item), 0);
    const discount = Ui.parseMoney(elDiscount.value, 0);
    const total = Math.max(0, subtotal - discount);
    return { subtotal, discount, total };
  }

  /**
   * Lưu giỏ hàng và ghi chú tạm vào localStorage để lỡ F5 trang không bị mất đơn đang làm dở.
   */
  function saveDraft() {
    try {
      const data = {
        cart,
        discount: Ui.parseMoney(elDiscount.value, 0),
        customerName: elCustomerName.value,
        customerPhone: elCustomerPhone.value,
        note: elNote.value,
      };
      localStorage.setItem(DRAFT_KEY, JSON.stringify(data));
    } catch (_) {
      // Bỏ qua nếu trình duyệt chặn localStorage (chế độ ẩn danh hạn chế)
    }
  }

  /**
   * Khôi phục giỏ hàng nháp từ localStorage khi vừa mở lại trang.
   */
  function restoreDraft() {
    try {
      const raw = localStorage.getItem(DRAFT_KEY);
      if (!raw) return;
      const data = JSON.parse(raw);
      if (Array.isArray(data.cart)) cart = data.cart;
      elDiscount.value = data.discount ? String(data.discount) : '0';
      elCustomerName.value = data.customerName || '';
      elCustomerPhone.value = data.customerPhone || '';
      elNote.value = data.note || '';
    } catch (_) {
      localStorage.removeItem(DRAFT_KEY);
    }
  }

  /**
   * Xoá sạch giỏ hàng nháp sau khi lưu đơn thành công hoặc khi người bán bấm Huỷ đơn.
   */
  function resetDraft() {
    cart = [];
    elDiscount.value = '0';
    elCustomerName.value = '';
    elCustomerPhone.value = '';
    elNote.value = '';
    elDiscount.classList.remove('is-invalid');
    localStorage.removeItem(DRAFT_KEY);
    renderCart();
  }

  /**
   * Tải danh sách nhóm hàng để đổ vào ô lọc nhóm trên màn hình tìm kiếm.
   */
  async function loadCategories() {
    const cats = await Api.get('/api/categories');
    elSearchCat.innerHTML = '<option value="">Tất cả nhóm hàng</option>' +
      cats.map((c) => `<option value="${c.id}">${Ui.esc(c.name)}</option>`).join('');
  }

  /**
   * Tìm kiếm sản phẩm theo từ khoá và nhóm hàng (GET /api/products).
   */
  async function searchProducts() {
    // Bước 1: Tạo tham số truy vấn URLSearchParams
    const params = new URLSearchParams();
    const q = elSearchQ.value.trim();
    const categoryId = elSearchCat.value;
    if (q) params.set('q', q);
    if (categoryId) params.set('categoryId', categoryId);

    elSearchStatus.textContent = 'Đang tìm sản phẩm…';
    try {
      // Bước 2: Gọi API và lưu lại kết quả để khi bấm vào 1 thẻ sẽ lấy đủ thông tin sản phẩm
      searchResults = await Api.get('/api/products' + (params.toString() ? '?' + params : ''));
      renderSearchResults();
    } catch (err) {
      elSearchStatus.textContent = 'Không tải được danh sách sản phẩm.';
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /**
   * Vẽ danh sách kết quả tìm kiếm sản phẩm.
   * Mỗi thẻ hiện rõ: Tên, mã, giá bán, tồn kho và badge Còn / Sắp hết / Hết hàng.
   * Sản phẩm hết hàng vẫn bấm được nhưng có viền/nền đỏ để người bán nhìn rõ (mục 5.1).
   */
  function renderSearchResults() {
    if (searchResults.length === 0) {
      elSearchStatus.textContent = 'Không tìm thấy sản phẩm phù hợp.';
      elSearchResults.innerHTML = '<div class="text-center text-muted py-3">Thử gõ từ khoá ngắn hơn hoặc đổi nhóm hàng.</div>';
      return;
    }

    elSearchStatus.textContent = `Tìm thấy ${searchResults.length} sản phẩm. Bấm vào sản phẩm để thêm vào giỏ:`;
    elSearchResults.innerHTML = searchResults.map((p) => {
      const statusCls = p.stockStatus === 'OUT' ? 'stock-out' : (p.stockStatus === 'LOW' ? 'stock-low' : '');
      const stockTextCls = p.stockStatus === 'OUT' ? 'text-danger fw-bold' : 'text-muted';
      return `
        <div class="search-result-item ${statusCls}" role="button" tabindex="0" data-product-id="${p.id}">
          <div class="d-flex justify-content-between align-items-start gap-2">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(p.name)}</div>
              <div class="small text-muted">
                ${p.code ? Ui.esc(p.code) + ' · ' : ''}${Ui.esc(p.categoryName)} · ĐVT: ${Ui.esc(p.unit)}
              </div>
            </div>
            <div class="text-end flex-shrink-0">
              <div class="fw-bold text-primary money">${Api.money(p.salePrice)}</div>
              <div>${Ui.stockBadge(p.stockStatus)}</div>
            </div>
          </div>
          <div class="d-flex justify-content-between align-items-center mt-1 pt-1 border-top">
            <span class="small ${stockTextCls}">
              Tồn kho: <strong>${Api.qty(p.stockQty)}</strong> ${Ui.esc(p.unit)}
            </span>
            <span class="badge bg-primary-subtle text-primary">+ Thêm vào giỏ</span>
          </div>
        </div>`;
    }).join('');
  }

  /**
   * Thêm một sản phẩm vào giỏ hàng. Nếu sản phẩm đã có trong giỏ thì tăng số lượng thêm 1.
   *
   * @param productId ID của sản phẩm vừa bấm
   */
  function addToCart(productId) {
    const product = searchResults.find((p) => p.id === productId);
    if (!product) return;

    // Ẩn thông báo lưu đơn cũ ngay khi người bán bắt đầu lên đơn mới
    elSuccessBanner.classList.add('d-none');

    const existing = cart.find((item) => item.productId === product.id);
    if (existing) {
      // Tăng số lượng thêm 1 và cập nhật tồn kho mới nhất vừa tra được
      existing.quantity = Math.round((Number(existing.quantity) + 1) * 100) / 100;
      existing.stockQty = Number(product.stockQty);
      existing.stockStatus = product.stockStatus;
    } else {
      cart.push({
        productId: product.id,
        code: product.code || '',
        name: product.name,
        unit: product.unit,
        listPrice: Number(product.salePrice),
        unitPrice: Number(product.salePrice),
        quantity: 1,
        stockQty: Number(product.stockQty),
        stockStatus: product.stockStatus,
      });
    }

    renderCart();
    saveDraft();
    Ui.toast(`Đã thêm "${product.name}" vào giỏ`, 'info', 1600);
  }

  /**
   * Vẽ lại toàn bộ danh sách giỏ hàng và cập nhật vùng tổng tiền + thanh cố định dưới đáy điện thoại.
   */
  function renderCart() {
    elCartCountBadge.textContent = `${cart.length} món`;

    if (cart.length === 0) {
      elCartItems.innerHTML = `
        <div class="text-center text-muted py-4 border rounded bg-light">
          Chưa có món nào trong giỏ. Hãy bấm vào sản phẩm để thêm.
        </div>`;
    } else {
      elCartItems.innerHTML = cart.map((item, idx) => {
        const lineTotal = calcLineTotal(item);
        const overStock = item.stockQty !== undefined && Number(item.quantity) > Number(item.stockQty);
        const priceChanged = Number(item.unitPrice) !== Number(item.listPrice);
        return `
          <div class="border rounded p-2 bg-white ${overStock ? 'border-danger bg-danger-subtle bg-opacity-10' : ''}"
               data-cart-index="${idx}">
            <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
              <div class="min-w-0">
                <div class="fw-bold">${Ui.esc(item.name)}</div>
                <div class="small text-muted">
                  ĐVT: ${Ui.esc(item.unit)} · Tồn hiện tại: <strong>${Api.qty(item.stockQty)}</strong>
                  ${overStock ? ' <span class="text-danger fw-bold">(vượt tồn!)</span>' : ''}
                </div>
              </div>
              <button type="button" class="btn btn-outline-danger btn-sm flex-shrink-0"
                      data-action="remove" data-index="${idx}">Xoá</button>
            </div>

            <div class="row g-2 align-items-center">
              <!-- Sửa số lượng: có nút - / + to cho người lớn tuổi và ô nhập số thập phân (m², mét...) -->
              <div class="col-12 col-sm-6">
                <label class="small text-muted d-block mb-1">Số lượng (${Ui.esc(item.unit)})</label>
                <div class="qty-control">
                  <button type="button" class="btn btn-outline-secondary fw-bold"
                          data-action="dec" data-index="${idx}">−</button>
                  <input type="text" inputmode="decimal" class="form-control fw-bold"
                         data-action="qty" data-index="${idx}" value="${item.quantity}">
                  <button type="button" class="btn btn-outline-secondary fw-bold"
                          data-action="inc" data-index="${idx}">+</button>
                </div>
              </div>

              <!-- Sửa đơn giá cho khách (mặc định là giá niêm yết) -->
              <div class="col-12 col-sm-6">
                <label class="small text-muted d-block mb-1">
                  Đơn giá (đ)
                  ${priceChanged ? `<span class="text-decoration-line-through ms-1">${Api.money(item.listPrice)}</span>` : ''}
                </label>
                <input type="text" inputmode="numeric" class="form-control text-end"
                       data-action="price" data-index="${idx}" value="${item.unitPrice}">
              </div>
            </div>

            <div class="d-flex justify-content-between align-items-center mt-2 pt-2 border-top">
              <span class="small text-muted">Thành tiền:</span>
              <strong class="fs-5 text-primary money" data-line-total="${idx}">${Api.money(lineTotal)}</strong>
            </div>
          </div>`;
      }).join('');
    }

    updateSummaryDisplay();
  }

  /**
   * Cập nhật nhanh các con số tổng tiền (Tiền hàng, Giảm giá, Tổng thanh toán) mà không cần vẽ lại toàn bộ giỏ.
   */
  function updateSummaryDisplay() {
    const { subtotal, discount, total } = calcTotals();
    elDiscountPreview.textContent = Api.money(discount);
    elSubtotal.textContent = Api.money(subtotal);
    elSummaryDiscount.textContent = discount > 0 ? '− ' + Api.money(discount) : '0 đ';
    elTotal.textContent = Api.money(total);
    elMobileBarTotal.textContent = Api.money(total);

    if (discount > subtotal && subtotal > 0) {
      elDiscount.classList.add('is-invalid');
    } else {
      elDiscount.classList.remove('is-invalid');
    }
  }

  /**
   * Mở hộp thoại THANH TOÁN sau khi kiểm tra giỏ hàng hợp lệ.
   */
  function openPaymentModal() {
    // Bước 1: Kiểm tra giỏ không rỗng và số lượng từng món > 0
    if (cart.length === 0) {
      Ui.toast('Giỏ hàng đang trống. Vui lòng chọn ít nhất 1 sản phẩm.', 'warning');
      return;
    }
    for (const item of cart) {
      if (!Number.isFinite(item.quantity) || item.quantity <= 0) {
        Ui.toast(`Số lượng của "${item.name}" phải lớn hơn 0.`, 'warning');
        return;
      }
      if (!Number.isFinite(item.unitPrice) || item.unitPrice < 0) {
        Ui.toast(`Đơn giá của "${item.name}" không hợp lệ.`, 'warning');
        return;
      }
    }

    // Bước 2: Kiểm tra giảm giá và người bán
    const { subtotal, discount, total } = calcTotals();
    if (discount > subtotal) {
      elDiscount.classList.add('is-invalid');
      Ui.toast('Giảm giá không được lớn hơn tổng tiền hàng.', 'danger');
      elDiscount.focus();
      return;
    }
    if (!elSeller.value) {
      Ui.toast('Vui lòng chọn người bán trước khi xác nhận đơn.', 'warning');
      return;
    }

    // Bước 3: Điền số liệu vào hộp thanh toán (mặc định: Tiền mặt, Khách trả = Tổng đơn)
    elPayTotal.textContent = Api.money(total);
    const sellerName = elSeller.options[elSeller.selectedIndex]?.text || '';
    const cust = elCustomerName.value.trim();
    elPayMeta.textContent = `${cart.length} món · Người bán: ${sellerName}${cust ? ' · Khách: ' + cust : ''}`;

    document.getElementById('pay-method-cash').checked = true;
    elPayPaid.value = String(total);
    elPayPaid.classList.remove('is-invalid');
    elPayPaidError.textContent = '';

    updatePaymentStatusPreview();
    paymentModal.show();
  }

  /**
   * Cập nhật dòng trạng thái thanh toán trong hộp Thanh toán khi người bán thay đổi số tiền khách trả.
   * Quy ước mục 5.1:
   *   - trả = tổng (hoặc để trống) -> "Trả đủ"
   *   - 0 < trả < tổng             -> "Đặt cọc, còn nợ X"
   *   - trả = 0                    -> "Nợ toàn bộ"
   */
  function updatePaymentStatusPreview() {
    const { total } = calcTotals();
    const raw = elPayPaid.value.trim();
    // Để trống = trả đủ (backend quy định paidAmount = null -> trả đủ)
    const paid = raw === '' ? total : Ui.parseMoney(raw, 0);

    elPayPaidPreview.textContent = raw === ''
      ? `Để trống = Trả đủ (${Api.money(total)})`
      : Api.money(paid);

    elPayPaid.classList.remove('is-invalid');
    elPayPaidError.textContent = '';

    if (paid > total) {
      elPayPaid.classList.add('is-invalid');
      elPayPaidError.textContent = 'Số tiền khách trả không được lớn hơn tổng đơn.';
      elPayStatusBox.className = 'alert alert-danger fw-bold mb-0';
      elPayStatusBox.textContent = `Tiền khách trả (${Api.money(paid)}) vượt tổng đơn (${Api.money(total)}).`;
      return;
    }

    if (paid === total) {
      elPayStatusBox.className = 'alert alert-success fw-bold mb-0';
      elPayStatusBox.textContent = 'Trạng thái: Trả đủ';
    } else if (paid === 0) {
      elPayStatusBox.className = 'alert alert-danger fw-bold mb-0';
      elPayStatusBox.textContent = `Trạng thái: Nợ toàn bộ (${Api.money(total)})`;
    } else {
      const remaining = total - paid;
      elPayStatusBox.className = 'alert alert-warning fw-bold mb-0';
      elPayStatusBox.textContent = `Trạng thái: Đặt cọc ${Api.money(paid)}, còn nợ ${Api.money(remaining)}`;
    }
  }

  /**
   * Gom dữ liệu đơn hàng thành đúng JSON theo mục 4.7 để gửi lên POST /api/orders.
   *
   * @param allowNegativeStock false ở lần gửi đầu; true nếu người bán bấm "Vẫn bán" khi gặp 409
   */
  function buildOrderPayload(allowNegativeStock = false) {
    const { total } = calcTotals();
    const methodEl = document.querySelector('input[name="paymentMethod"]:checked');
    const rawPaid = elPayPaid.value.trim();
    // Theo mục 4.7: bỏ trống (null) = trả đủ; có số -> gửi số nguyên đó (kể cả 0 = nợ toàn bộ)
    const paidAmount = rawPaid === '' ? null : Ui.parseMoney(rawPaid, total);

    return {
      sellerId: Number(elSeller.value),
      customerName: elCustomerName.value.trim() || null,
      customerPhone: elCustomerPhone.value.trim() || null,
      paymentMethod: methodEl ? methodEl.value : 'CASH',
      discountAmount: Ui.parseMoney(elDiscount.value, 0),
      paidAmount,
      note: elNote.value.trim() || null,
      allowNegativeStock,
      items: cart.map((item) => {
        // Nếu không sửa giá thì chỉ gửi { productId, quantity } để backend lấy giá niêm yết (mục 4.7)
        const obj = {
          productId: item.productId,
          quantity: Number(item.quantity),
        };
        if (Number(item.unitPrice) !== Number(item.listPrice)) {
          obj.unitPrice = Number(item.unitPrice);
        }
        return obj;
      }),
    };
  }

  /**
   * Gửi yêu cầu lưu đơn lên backend (POST /api/orders).
   *
   * @param payload dữ liệu đơn hàng JSON
   */
  async function submitOrder(payload) {
    // Bước 1: Kiểm tra nhanh phía giao diện trước khi gọi mạng
    const { total } = calcTotals();
    if (payload.paidAmount !== null && payload.paidAmount > total) {
      updatePaymentStatusPreview();
      return;
    }

    // Bước 2: Khoá nút bấm tránh bố mẹ bấm đúp 2 lần tạo 2 đơn giống nhau
    elBtnSubmitOrder.disabled = true;
    elBtnForceSell.disabled = true;

    try {
      const order = await Api.post('/api/orders', payload);

      // Bước 3: Lưu thành công (201) -> đóng modal, hiện thông báo rõ mã đơn & công nợ, xoá giỏ
      paymentModal.hide();
      shortageModal.hide();
      pendingOrderPayload = null;

      const debtText = Number(order.remainingAmount) > 0
        ? ` — Còn nợ: <strong>${Api.money(order.remainingAmount)}</strong>`
        : ' — Đã trả đủ';
      elSuccessBanner.innerHTML = `
        <div class="d-flex justify-content-between align-items-start gap-2">
          <div>
            <div class="fw-bold fs-5">Đã lưu đơn ${Ui.esc(order.code)}</div>
            <div>Tổng: <strong>${Api.money(order.totalAmount)}</strong>${debtText}</div>
          </div>
          <button type="button" class="btn-close" aria-label="Đóng"
                  onclick="document.getElementById('order-success-banner').classList.add('d-none')"></button>
        </div>`;
      elSuccessBanner.classList.remove('d-none');

      Ui.toast(`Đã lưu đơn ${order.code}`, 'success', 4500);
      resetDraft();
      // Tải lại danh sách tìm kiếm để số tồn kho hiển thị cập nhật ngay sau khi trừ kho
      searchProducts();
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      // Bước 4: Xử lý lỗi nghiệp vụ theo bảng mục 3.2 & luồng 5.1
      if (err.code === 'INSUFFICIENT_STOCK' && Array.isArray(err.details)) {
        pendingOrderPayload = payload;
        paymentModal.hide();
        elShortageRows.innerHTML = err.details.map((s) => `
          <tr>
            <td class="fw-semibold">${Ui.esc(s.productName)}</td>
            <td class="money fw-bold">${Api.qty(s.requested)}</td>
            <td class="money text-danger fw-bold">${Api.qty(s.available)}</td>
          </tr>`).join('');
        shortageModal.show();
      } else if (err.code === 'INVALID_PAYMENT') {
        elPayPaid.classList.add('is-invalid');
        elPayPaidError.textContent = Ui.errorMessage(err);
      } else if (err.code === 'INVALID_DISCOUNT') {
        paymentModal.hide();
        elDiscount.classList.add('is-invalid');
        Ui.toast(Ui.errorMessage(err), 'danger');
      } else if (err.code === 'VALIDATION_ERROR') {
        Ui.applyValidationErrors(document.getElementById('payment-form-body'), err.details);
        Ui.toast(Ui.errorMessage(err), 'danger');
      } else {
        Ui.toast(Ui.errorMessage(err), 'danger');
      }
    } finally {
      elBtnSubmitOrder.disabled = false;
      elBtnForceSell.disabled = false;
    }
  }

  /**
   * Hỏi xác nhận rồi huỷ đơn nháp hiện tại (KHÔNG gọi API – mục 5.1).
   */
  async function handleCancelDraft() {
    if (cart.length === 0) {
      Ui.toast('Giỏ hàng đang trống.', 'info', 2000);
      return;
    }
    const ok = await Ui.confirmModal({
      title: 'Huỷ đơn nháp?',
      message: `Bạn chắc chắn muốn xoá toàn bộ ${cart.length} món trong giỏ hiện tại?`,
      confirmText: 'Xoá giỏ hàng',
      cancelText: 'Giữ lại',
      confirmClass: 'btn-danger',
    });
    if (ok) {
      resetDraft();
      Ui.toast('Đã huỷ đơn nháp.', 'info', 2500);
    }
  }

  // ==================== GẮN CÁC SỰ KIỆN GIAO DIỆN ====================

  // Tìm sản phẩm sau khi ngừng gõ 250ms (debounce giúp không gọi API liên tục từng phím)
  elSearchQ.addEventListener('input', () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(searchProducts, 250);
  });
  elSearchCat.addEventListener('change', searchProducts);

  // Bấm hoặc nhấn Enter vào 1 sản phẩm trong kết quả tìm kiếm -> thêm vào giỏ
  elSearchResults.addEventListener('click', (e) => {
    const itemEl = e.target.closest('[data-product-id]');
    if (!itemEl) return;
    addToCart(Number(itemEl.dataset.productId));
  });
  elSearchResults.addEventListener('keydown', (e) => {
    if (e.key !== 'Enter' && e.key !== ' ') return;
    const itemEl = e.target.closest('[data-product-id]');
    if (!itemEl) return;
    e.preventDefault();
    addToCart(Number(itemEl.dataset.productId));
  });

  // Các thao tác bên trong giỏ hàng: tăng/giảm số lượng, xoá món
  elCartItems.addEventListener('click', (e) => {
    const btn = e.target.closest('button[data-action]');
    if (!btn) return;
    const idx = Number(btn.dataset.index);
    const item = cart[idx];
    if (!item) return;

    const action = btn.dataset.action;
    if (action === 'remove') {
      cart.splice(idx, 1);
      renderCart();
      saveDraft();
    } else if (action === 'inc') {
      item.quantity = Math.round((Number(item.quantity) + 1) * 100) / 100;
      renderCart();
      saveDraft();
    } else if (action === 'dec') {
      if (Number(item.quantity) <= 1) {
        cart.splice(idx, 1);
      } else {
        item.quantity = Math.round((Number(item.quantity) - 1) * 100) / 100;
      }
      renderCart();
      saveDraft();
    }
  });

  // Gõ trực tiếp vào ô số lượng hoặc đơn giá trong giỏ -> tự tính lại thành tiền & tổng ngay
  elCartItems.addEventListener('input', (e) => {
    const input = e.target.closest('input[data-action]');
    if (!input) return;
    const idx = Number(input.dataset.index);
    const item = cart[idx];
    if (!item) return;

    if (input.dataset.action === 'qty') {
      item.quantity = Ui.parseQty(input.value, 0);
    } else if (input.dataset.action === 'price') {
      item.unitPrice = Ui.parseMoney(input.value, 0);
    }
    const lineEl = elCartItems.querySelector(`[data-line-total="${idx}"]`);
    if (lineEl) lineEl.textContent = Api.money(calcLineTotal(item));
    updateSummaryDisplay();
    saveDraft();
  });

  // Khi rời khỏi ô số lượng/giá -> vẽ lại để cập nhật cảnh báo vượt tồn hoặc giá niêm yết
  elCartItems.addEventListener('change', (e) => {
    if (e.target.closest('input[data-action]')) {
      renderCart();
      saveDraft();
    }
  });

  // Giảm giá, thông tin khách, ghi chú
  elDiscount.addEventListener('input', () => {
    updateSummaryDisplay();
    saveDraft();
  });
  [elCustomerName, elCustomerPhone, elNote].forEach((el) => {
    el.addEventListener('input', saveDraft);
  });

  // Nút Huỷ đơn & Xác nhận đơn (cả bản điện thoại và PC)
  document.getElementById('btn-cancel-draft').addEventListener('click', handleCancelDraft);
  document.getElementById('btn-cancel-draft-desktop').addEventListener('click', handleCancelDraft);
  document.getElementById('btn-open-payment-desktop').addEventListener('click', openPaymentModal);
  document.getElementById('btn-open-payment-mobile').addEventListener('click', openPaymentModal);

  // Trong hộp thanh toán
  elPayPaid.addEventListener('input', updatePaymentStatusPreview);
  document.getElementById('btn-pay-full').addEventListener('click', () => {
    const { total } = calcTotals();
    elPayPaid.value = String(total);
    updatePaymentStatusPreview();
  });
  elBtnSubmitOrder.addEventListener('click', () => {
    submitOrder(buildOrderPayload(false));
  });

  // Trong hộp cảnh báo thiếu hàng -> bấm "Vẫn bán" gửi lại y nguyên với allowNegativeStock: true
  elBtnForceSell.addEventListener('click', () => {
    if (!pendingOrderPayload) return;
    submitOrder({ ...pendingOrderPayload, allowNegativeStock: true });
  });

  // ==================== KHỞI CHẠY TRANG ====================
  async function init() {
    restoreDraft();
    renderCart();
    try {
      // Promise.all: tải song song nhóm hàng, người bán và danh sách sản phẩm ban đầu cho nhanh
      await Promise.all([
        loadCategories(),
        Ui.initSellerSelect(elSeller, { includeAllOption: false, rememberLast: true }),
        searchProducts(),
      ]);
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
