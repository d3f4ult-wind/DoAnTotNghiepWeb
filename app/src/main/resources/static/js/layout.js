/**
 * FILE: static/js/layout.js
 * THUỘC MODULE: Thanh điều hướng & Phiên làm việc dùng chung (D15).
 * AI GỌI NÓ: Mọi trang sau đăng nhập (có thẻ <nav id="app-nav" data-active="..."></nav>).
 *
 * CÔNG DỤNG (mục 4.1, 4.2 & mục 7 trong docs/frontendInstruction.md):
 * 1. Tải thông tin người đang dùng (GET /api/me) -> gắn class role-owner / role-staff / role-admin lên <body>.
 * 2. Điều hướng bảo vệ theo vai trò:
 *    - ADMIN vào trang nghiệp vụ -> tự chuyển sang /admin.html.
 *    - Không phải ADMIN vào /admin.html -> tự chuyển về /.
 *    - STAFF vào /reports.html -> tự chuyển về /.
 * 3. Vẽ thanh menu trên cùng (PC) + thanh tab dưới đáy (điện thoại) theo đúng vai trò.
 * 4. Hiện "Đang bán: <tên>" + nút [Đổi người] (GET /api/session/users + POST /api/session/switch).
 * 5. Hiện hộp thoại tự đổi mật khẩu (POST /api/me/password) và tự đổi PIN (POST /api/me/pin).
 */
(() => {
  const nav = document.getElementById('app-nav');
  if (!nav) return;

  const activeKey = nav.dataset.active || '';

  // Danh sách các trang theo vai trò
  const BUSINESS_PAGES = [
    { key: 'sale', href: '/', label: 'Bán hàng', shortLabel: 'Bán hàng', icon: 'bi-cart-check-fill', ownerOnly: false },
    { key: 'products', href: '/products.html', label: 'Sản phẩm', shortLabel: 'Sản phẩm', icon: 'bi-box-seam-fill', ownerOnly: false },
    { key: 'inventory', href: '/inventory.html', label: 'Kho', shortLabel: 'Kho', icon: 'bi-boxes', ownerOnly: false },
    { key: 'orders', href: '/orders.html', label: 'Đơn hàng', shortLabel: 'Đơn hàng', icon: 'bi-receipt-cutoff', ownerOnly: false },
    { key: 'reports', href: '/reports.html', label: 'Báo cáo', shortLabel: 'Báo cáo', icon: 'bi-bar-chart-line-fill', ownerOnly: true },
  ];

  const ADMIN_PAGES = [
    { key: 'admin', href: '/admin.html', label: 'Quản lý tài khoản', shortLabel: 'Tài khoản', icon: 'bi-people-fill' },
  ];

  /** Lấy chữ cái đầu của tên hiển thị để vẽ avatar tròn (ví dụ "Mẹ" -> "M"). */
  function firstLetter(name) {
    const s = String(name || '?').trim();
    return s ? s.charAt(0).toUpperCase() : '?';
  }

  /**
   * Vẽ thanh điều hướng trên cùng + thanh tab dưới đáy cho điện thoại.
   *
   * @param me đối tượng trả về từ GET /api/me
   */
  function renderNavigation(me) {
    const isAdmin = me.role === 'ADMIN';
    const isOwner = me.role === 'OWNER';
    const visiblePages = isAdmin
      ? ADMIN_PAGES
      : BUSINESS_PAGES.filter((p) => !p.ownerOnly || isOwner);

    const rolePrefix = isAdmin ? 'Quản trị:' : 'Đang bán:';

    // Bước 1: Vẽ thanh trên cùng (Topbar)
    nav.className = 'navbar navbar-expand-md navbar-dark app-topbar';
    nav.innerHTML = `
      <div class="container-fluid gap-2">
        <a class="navbar-brand" href="${isAdmin ? '/admin.html' : '/'}">
          <span class="brand-mark"><i class="bi bi-shop"></i></span>
          <span>Cửa hàng VLXD</span>
        </a>

        <!-- Menu trang trên PC / máy tính bảng (>= 768px) -->
        <div class="collapse navbar-collapse" id="nav-menu">
          <ul class="navbar-nav me-auto gap-1 ms-md-2">
            ${visiblePages.map((p) => `
              <li class="nav-item">
                <a class="nav-link ${p.key === activeKey ? 'active' : ''}" href="${p.href}">
                  <i class="bi ${p.icon}"></i>
                  <span>${p.label}</span>
                </a>
              </li>`).join('')}
          </ul>
        </div>

        <!-- Cụm người đang dùng + Đổi người (PIN) + Tài khoản (luôn hiện rõ trên cả PC & điện thoại) -->
        <div class="user-pill-bar ms-auto">
          <div class="current-user-chip" title="${Ui.esc(me.displayName)} (${Ui.roleLabel(me.role)})">
            <i class="bi bi-person-circle"></i>
            <span class="d-none d-xl-inline opacity-75">${rolePrefix}</span>
            <span class="user-name">${Ui.esc(me.displayName)}</span>
          </div>

          <button type="button" class="btn btn-switch-user" id="btn-open-switch-user"
                  title="Đổi người bán nhanh bằng mã PIN">
            <i class="bi bi-arrow-left-right"></i>
            <span>Đổi người</span>
          </button>

          <div class="dropdown">
            <button type="button" class="btn btn-topbar-ghost dropdown-toggle" data-bs-toggle="dropdown"
                    aria-expanded="false" aria-label="Menu tài khoản">
              <i class="bi bi-gear-fill"></i>
              <span class="d-none d-lg-inline">Tài khoản</span>
            </button>
            <ul class="dropdown-menu dropdown-menu-end shadow">
              <li class="px-3 py-2 border-bottom">
                <div class="fw-bold">${Ui.esc(me.displayName)}</div>
                <div class="small text-muted">@${Ui.esc(me.username)} · ${Ui.roleLabel(me.role)}</div>
              </li>
              <li>
                <button type="button" class="dropdown-item py-2 d-flex align-items-center gap-2" id="btn-open-profile-modal">
                  <i class="bi bi-key-fill text-primary"></i>
                  <span>${isAdmin ? 'Đổi mật khẩu' : 'Đổi mật khẩu / PIN'}</span>
                </button>
              </li>
              <li><hr class="dropdown-divider"></li>
              <li>
                <button type="button" class="dropdown-item py-2 text-danger fw-semibold d-flex align-items-center gap-2" id="btn-logout">
                  <i class="bi bi-box-arrow-right"></i>
                  <span>Đăng xuất</span>
                </button>
              </li>
            </ul>
          </div>
        </div>
      </div>`;

    // Bước 2: Vẽ thanh tab dưới đáy trên điện thoại (< 768px) cho OWNER & STAFF
    if (!isAdmin) {
      document.body.classList.add('has-bottom-nav');
      let bottomNav = document.getElementById('mobile-bottom-nav');
      if (!bottomNav) {
        bottomNav = document.createElement('nav');
        bottomNav.id = 'mobile-bottom-nav';
        bottomNav.className = 'mobile-bottom-nav';
        bottomNav.setAttribute('aria-label', 'Menu điện thoại');
        document.body.appendChild(bottomNav);
      }
      bottomNav.innerHTML = visiblePages.map((p) => `
        <a href="${p.href}" class="${p.key === activeKey ? 'active' : ''}">
          <i class="bi ${p.icon}"></i>
          <span>${p.shortLabel}</span>
        </a>`).join('');
    }

    // Bước 3: Gắn sự kiện Đăng xuất, Đổi người, Đổi mật khẩu / PIN
    document.getElementById('btn-logout').addEventListener('click', () => Api.logout());
    document.getElementById('btn-open-switch-user').addEventListener('click', () => openSwitchUserModal(me));
    document.getElementById('btn-open-profile-modal').addEventListener('click', () => openProfileModal(me));
  }

  // ==================== MODAL 1: ĐỔI NGƯỜI NHANH BẰNG PIN (MỤC 4.2 & 7) ====================

  let switchUsersCache = [];
  let selectedSwitchUser = null;

  /** Tạo modal Đổi người nếu chưa có trong DOM. */
  function ensureSwitchUserModal() {
    let el = document.getElementById('appSwitchUserModal');
    if (el) return el;

    el = document.createElement('div');
    el.id = 'appSwitchUserModal';
    el.className = 'modal fade';
    el.tabIndex = -1;
    el.innerHTML = `
      <div class="modal-dialog modal-dialog-centered modal-fullscreen-sm-down">
        <div class="modal-content">
          <div class="modal-header bg-primary text-white">
            <h5 class="modal-title fw-bold">
              <i class="bi bi-arrow-left-right me-2"></i>Đổi người dùng bằng PIN
            </h5>
            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
          </div>
          <div class="modal-body">
            <p class="small text-muted mb-3">
              Bấm chọn tên người bán, sau đó nhập mã PIN cá nhân (không cần đăng xuất).
            </p>
            <div id="switch-user-list" class="switch-user-grid mb-3"></div>

            <!-- Vùng nhập PIN sau khi đã chọn 1 người -->
            <form id="switch-pin-form" class="border-top pt-3 d-none" novalidate>
              <div class="fw-bold mb-2" id="switch-pin-label">Nhập mã PIN:</div>
              <div class="input-group input-group-lg mb-2">
                <input type="password" inputmode="numeric" pattern="[0-9]*" maxlength="6"
                       class="form-control text-center fw-bold fs-4" style="letter-spacing: .4rem;"
                       id="switch-pin-input" placeholder="••••" autocomplete="off" required>
                <button type="submit" class="btn btn-success fw-bold px-4" id="btn-submit-switch">
                  Xác nhận
                </button>
              </div>
              <div class="text-danger small fw-semibold d-none" id="switch-pin-error"></div>
            </form>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-outline-secondary w-100" data-bs-dismiss="modal">Đóng</button>
          </div>
        </div>
      </div>`;
    document.body.appendChild(el);

    // Chọn 1 người -> đánh dấu thẻ đang chọn và hiện ô nhập PIN
    document.getElementById('switch-user-list').addEventListener('click', (e) => {
      const card = e.target.closest('[data-switch-uid]');
      if (!card) return;
      const uid = Number(card.dataset.switchUid);
      selectedSwitchUser = switchUsersCache.find((u) => u.userId === uid) || null;
      if (!selectedSwitchUser) return;

      el.querySelectorAll('.switch-user-card').forEach((c) => {
        c.classList.toggle('selected', Number(c.dataset.switchUid) === uid);
      });

      const form = document.getElementById('switch-pin-form');
      const input = document.getElementById('switch-pin-input');
      const errEl = document.getElementById('switch-pin-error');
      document.getElementById('switch-pin-label').innerHTML =
        `Nhập mã PIN của <span class="text-primary">${Ui.esc(selectedSwitchUser.displayName)}</span>:`;
      input.value = '';
      errEl.classList.add('d-none');
      form.classList.remove('d-none');
      setTimeout(() => input.focus(), 100);
    });

    // Gửi POST /api/session/switch
    document.getElementById('switch-pin-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      if (!selectedSwitchUser) return;
      const input = document.getElementById('switch-pin-input');
      const errEl = document.getElementById('switch-pin-error');
      const btn = document.getElementById('btn-submit-switch');
      const pin = input.value.trim();

      if (!pin) {
        errEl.textContent = 'Vui lòng nhập mã PIN.';
        errEl.classList.remove('d-none');
        input.focus();
        return;
      }

      btn.disabled = true;
      errEl.classList.add('d-none');
      try {
        const nextMe = await Api.post('/api/session/switch', {
          userId: selectedSwitchUser.userId,
          pin,
        });
        Ui.toast(`Đã đổi sang ${nextMe.displayName}`, 'success', 2000);
        // Nếu đang ở trang admin hoặc staff đang ở reports -> về trang chủ bán hàng
        if (activeKey === 'admin' || (activeKey === 'reports' && nextMe.role !== 'OWNER')) {
          location.href = '/';
        } else {
          location.reload();
        }
      } catch (err) {
        errEl.textContent = Ui.errorMessage(err);
        errEl.classList.remove('d-none');
        input.select();
      } finally {
        btn.disabled = false;
      }
    });

    return el;
  }

  /** Mở hộp thoại Đổi người và tải GET /api/session/users. */
  async function openSwitchUserModal(me) {
    const modalEl = ensureSwitchUserModal();
    const listEl = document.getElementById('switch-user-list');
    const pinForm = document.getElementById('switch-pin-form');
    const errEl = document.getElementById('switch-pin-error');

    selectedSwitchUser = null;
    pinForm.classList.add('d-none');
    errEl.classList.add('d-none');
    listEl.innerHTML = '<div class="text-muted text-center py-3 w-100">Đang tải danh sách…</div>';

    bootstrap.Modal.getOrCreateInstance(modalEl).show();

    try {
      switchUsersCache = await Api.get('/api/session/users');
      if (switchUsersCache.length === 0) {
        listEl.innerHTML = '<div class="text-muted text-center py-3">Chưa có tài khoản nào được đặt mã PIN.</div>';
        return;
      }
      listEl.innerHTML = switchUsersCache.map((u) => {
        const isCurrent = u.userId === me.userId;
        return `
          <button type="button" class="switch-user-card ${u.role === 'STAFF' ? 'is-staff' : ''}"
                  data-switch-uid="${u.userId}">
            <span class="switch-user-avatar">${Ui.esc(firstLetter(u.displayName))}</span>
            <span class="fw-bold text-dark">${Ui.esc(u.displayName)}</span>
            <span class="small ${isCurrent ? 'text-primary fw-bold' : 'text-muted'}">
              ${isCurrent ? 'Đang dùng' : Ui.roleLabel(u.role)}
            </span>
          </button>`;
      }).join('');
    } catch (err) {
      listEl.innerHTML = `<div class="alert alert-danger mb-0">${Ui.esc(Ui.errorMessage(err))}</div>`;
    }
  }

  // ==================== MODAL 2: TỰ ĐỔI MẬT KHẨU / ĐỔI PIN (MỤC 4.1 & 7) ====================

  function ensureProfileModal(me) {
    let el = document.getElementById('appProfileModal');
    if (el) return el;

    const canHavePin = me.role !== 'ADMIN';
    el = document.createElement('div');
    el.id = 'appProfileModal';
    el.className = 'modal fade';
    el.tabIndex = -1;
    el.innerHTML = `
      <div class="modal-dialog modal-dialog-centered modal-fullscreen-sm-down">
        <div class="modal-content">
          <div class="modal-header bg-primary text-white">
            <h5 class="modal-title fw-bold">
              <i class="bi bi-shield-lock-fill me-2"></i>Bảo mật tài khoản
            </h5>
            <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Đóng"></button>
          </div>
          <div class="modal-body">
            ${canHavePin ? `
              <ul class="nav nav-tabs nav-tabs-responsive mb-3" role="tablist">
                <li class="nav-item" role="presentation">
                  <button class="nav-link active" data-bs-toggle="tab" data-bs-target="#pane-self-pass" type="button">Đổi mật khẩu</button>
                </li>
                <li class="nav-item" role="presentation">
                  <button class="nav-link" data-bs-toggle="tab" data-bs-target="#pane-self-pin" type="button">Đổi mã PIN</button>
                </li>
              </ul>` : ''}

            <div class="tab-content">
              <!-- Form tự đổi mật khẩu: POST /api/me/password -->
              <div class="tab-pane fade show active" id="pane-self-pass">
                <form id="self-password-form" novalidate>
                  <div class="mb-3">
                    <label class="form-label fw-semibold" for="self-cur-pass">Mật khẩu hiện tại</label>
                    <input type="password" class="form-control" id="self-cur-pass" name="currentPassword"
                           autocomplete="current-password" required>
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-semibold" for="self-new-pass">Mật khẩu mới (ít nhất 6 ký tự)</label>
                    <input type="password" class="form-control" id="self-new-pass" name="newPassword"
                           minlength="6" autocomplete="new-password" required>
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-semibold" for="self-confirm-pass">Nhập lại mật khẩu mới</label>
                    <input type="password" class="form-control" id="self-confirm-pass" name="confirmPassword"
                           minlength="6" autocomplete="new-password" required>
                  </div>
                  <button type="submit" class="btn btn-success w-100 fw-bold" id="btn-save-self-pass">
                    Lưu mật khẩu mới
                  </button>
                </form>
              </div>

              ${canHavePin ? `
              <!-- Form tự đổi PIN: POST /api/me/pin -->
              <div class="tab-pane fade" id="pane-self-pin">
                <form id="self-pin-form" novalidate>
                  <div class="mb-3">
                    <label class="form-label fw-semibold" for="self-pin-cur-pass">Mật khẩu hiện tại (để xác nhận chính chủ)</label>
                    <input type="password" class="form-control" id="self-pin-cur-pass" name="currentPassword"
                           autocomplete="current-password" required>
                  </div>
                  <div class="mb-3">
                    <label class="form-label fw-semibold" for="self-new-pin">Mã PIN mới (4–6 chữ số)</label>
                    <input type="password" inputmode="numeric" pattern="[0-9]*" maxlength="6"
                           class="form-control text-center fw-bold fs-4" style="letter-spacing: .3rem;"
                           id="self-new-pin" name="newPin" placeholder="••••" required>
                  </div>
                  <button type="submit" class="btn btn-success w-100 fw-bold" id="btn-save-self-pin">
                    Lưu mã PIN mới
                  </button>
                </form>
              </div>` : ''}
            </div>
          </div>
        </div>
      </div>`;
    document.body.appendChild(el);

    // Gắn xử lý lưu mật khẩu mới
    const passForm = document.getElementById('self-password-form');
    passForm.addEventListener('submit', async (e) => {
      e.preventDefault();
      Ui.clearFieldErrors(passForm);
      const currentPassword = document.getElementById('self-cur-pass').value;
      const newPassword = document.getElementById('self-new-pass').value;
      const confirmPassword = document.getElementById('self-confirm-pass').value;

      if (!currentPassword) {
        Ui.applyValidationErrors(passForm, { currentPassword: 'Vui lòng nhập mật khẩu hiện tại.' });
        return;
      }
      if (newPassword.length < 6) {
        Ui.applyValidationErrors(passForm, { newPassword: 'Mật khẩu mới cần ít nhất 6 ký tự.' });
        return;
      }
      if (newPassword !== confirmPassword) {
        Ui.applyValidationErrors(passForm, { confirmPassword: 'Mật khẩu nhập lại không khớp.' });
        return;
      }

      const btn = document.getElementById('btn-save-self-pass');
      btn.disabled = true;
      try {
        await Api.post('/api/me/password', { currentPassword, newPassword });
        passForm.reset();
        bootstrap.Modal.getOrCreateInstance(el).hide();
        Ui.toast('Đã đổi mật khẩu thành công.', 'success');
      } catch (err) {
        if (err.code === 'WRONG_PASSWORD') {
          Ui.applyValidationErrors(passForm, { currentPassword: Ui.errorMessage(err) });
        } else if (err.code === 'VALIDATION_ERROR') {
          Ui.applyValidationErrors(passForm, err.details);
        }
        Ui.toast(Ui.errorMessage(err), 'danger');
      } finally {
        btn.disabled = false;
      }
    });

    // Gắn xử lý lưu PIN mới (chỉ OWNER / STAFF)
    const pinForm = document.getElementById('self-pin-form');
    if (pinForm) {
      pinForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        Ui.clearFieldErrors(pinForm);
        const currentPassword = document.getElementById('self-pin-cur-pass').value;
        const newPin = document.getElementById('self-new-pin').value.trim();

        if (!currentPassword) {
          Ui.applyValidationErrors(pinForm, { currentPassword: 'Vui lòng nhập mật khẩu hiện tại.' });
          return;
        }
        if (!/^\d{4,6}$/.test(newPin)) {
          Ui.applyValidationErrors(pinForm, { newPin: 'Mã PIN phải gồm đúng 4 đến 6 chữ số.' });
          return;
        }

        const btn = document.getElementById('btn-save-self-pin');
        btn.disabled = true;
        try {
          await Api.post('/api/me/pin', { currentPassword, newPin });
          pinForm.reset();
          bootstrap.Modal.getOrCreateInstance(el).hide();
          Ui.toast('Đã đổi mã PIN thành công.', 'success');
        } catch (err) {
          if (err.code === 'WRONG_PASSWORD') {
            Ui.applyValidationErrors(pinForm, { currentPassword: Ui.errorMessage(err) });
          } else if (err.code === 'VALIDATION_ERROR') {
            Ui.applyValidationErrors(pinForm, err.details);
          }
          Ui.toast(Ui.errorMessage(err), 'danger');
        } finally {
          btn.disabled = false;
        }
      });
    }

    return el;
  }

  function openProfileModal(me) {
    const el = ensureProfileModal(me);
    Ui.clearFieldErrors(el);
    bootstrap.Modal.getOrCreateInstance(el).show();
  }

  // ==================== KHỞI TẠO PHIÊN & PHÂN QUYỀN TRANG ====================

  // Xuất Promise toàn cục để script của từng trang chờ đọc `me` mà không cần gọi lặp GET /api/me
  window.AppSessionReady = (async () => {
    const me = await Api.get('/api/me');
    window.AppUser = me;

    // Gắn class vai trò lên <body> để CSS tự ẩn cột/nút nhạy cảm (giá nhập, huỷ đơn...)
    document.body.classList.add('role-' + String(me.role || '').toLowerCase());

    // Điều hướng đúng trang theo vai trò (mục 4.1 & mục 7)
    if (me.role === 'ADMIN' && activeKey !== 'admin') {
      location.replace('/admin.html');
      return me;
    }
    if (me.role !== 'ADMIN' && activeKey === 'admin') {
      location.replace('/');
      return me;
    }
    if (me.role !== 'OWNER' && activeKey === 'reports') {
      location.replace('/');
      return me;
    }

    renderNavigation(me);
    return me;
  })();
})();
