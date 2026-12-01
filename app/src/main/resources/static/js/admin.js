/**
 * FILE: static/js/admin.js
 * THUỘC MODULE: Quản trị tài khoản (CHỈ ADMIN – mục 4.10 trong docs/frontendInstruction.md).
 * AI GỌI NÓ: static/admin.html.
 *
 * CÔNG DỤNG:
 * - Tải danh sách tài khoản (GET /api/admin/users).
 * - Tạo tài khoản mới (POST /api/admin/users) kèm kiểm tra định dạng username / password / PIN trước khi gửi.
 * - Sửa tên hiển thị, đổi vai trò giữa OWNER <-> STAFF, khoá / mở khoá tài khoản (PUT /api/admin/users/{id}).
 * - Đặt lại mật khẩu (POST .../reset-password) và đặt lại PIN (POST .../reset-pin).
 */
(() => {
  let currentMe = null;
  let users = [];

  const elRows = document.getElementById('admin-user-rows');
  const elCards = document.getElementById('admin-user-cards');

  // Modals
  const createModal = new bootstrap.Modal(document.getElementById('createUserModal'));
  const elCreateForm = document.getElementById('create-user-form');
  const elCuRole = document.getElementById('cu-role');
  const elCuPinWrap = document.getElementById('cu-pin-wrap');

  const editModal = new bootstrap.Modal(document.getElementById('editUserModal'));
  const elEditForm = document.getElementById('edit-user-form');

  const resetPassModal = new bootstrap.Modal(document.getElementById('resetPassModal'));
  const elResetPassForm = document.getElementById('reset-pass-form');

  const resetPinModal = new bootstrap.Modal(document.getElementById('resetPinModal'));
  const elResetPinForm = document.getElementById('reset-pin-form');

  /** Tải toàn bộ danh sách tài khoản từ backend (GET /api/admin/users). */
  async function loadUsers() {
    try {
      users = await Api.get('/api/admin/users');
      renderUsers();
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  /** Vẽ bảng tài khoản (PC) và thẻ tài khoản (điện thoại) + cập nhật 4 thẻ KPI. */
  function renderUsers() {
    document.getElementById('kpi-total').textContent = String(users.length);
    document.getElementById('kpi-owner').textContent = String(users.filter((u) => u.role === 'OWNER').length);
    document.getElementById('kpi-staff').textContent = String(users.filter((u) => u.role === 'STAFF').length);
    document.getElementById('kpi-locked').textContent = String(users.filter((u) => !u.active).length);

    if (users.length === 0) {
      elRows.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-muted">Chưa có tài khoản nào.</td></tr>';
      elCards.innerHTML = '<div class="text-center py-4 text-muted bg-white border rounded">Chưa có tài khoản nào.</div>';
      return;
    }

    elRows.innerHTML = users.map((u) => {
      const isSelf = currentMe && u.id === currentMe.userId;
      const isAdmin = u.role === 'ADMIN';
      const statusBadge = u.active
        ? '<span class="badge bg-success-subtle text-success border border-success-subtle">Đang hoạt động</span>'
        : '<span class="badge bg-danger-subtle text-danger border border-danger-subtle">Đã khoá</span>';
      const pinText = isAdmin
        ? '<span class="text-muted small">Không dùng</span>'
        : (u.hasPin
          ? '<span class="badge bg-info-subtle text-info-emphasis border">Đã đặt PIN</span>'
          : '<span class="badge bg-warning-subtle text-warning-emphasis border">Chưa đặt</span>');

      return `
        <tr class="${u.active ? '' : 'opacity-75 bg-light'}">
          <td>
            <div class="fw-bold">${Ui.esc(u.displayName)} ${isSelf ? '<span class="badge bg-primary-subtle text-primary ms-1">Bạn</span>' : ''}</div>
          </td>
          <td><code>${Ui.esc(u.username)}</code></td>
          <td>${Ui.roleBadge(u.role)}</td>
          <td>${pinText}</td>
          <td>${statusBadge}</td>
          <td class="text-end text-nowrap">
            <button type="button" class="btn btn-outline-primary btn-sm me-1" data-edit-user="${u.id}">Sửa</button>
            <button type="button" class="btn btn-outline-secondary btn-sm me-1" data-reset-pass="${u.id}">Đổi MK</button>
            ${!isAdmin ? `<button type="button" class="btn btn-outline-warning btn-sm" data-reset-pin="${u.id}">Đổi PIN</button>` : ''}
          </td>
        </tr>`;
    }).join('');

    elCards.innerHTML = users.map((u) => {
      const isSelf = currentMe && u.id === currentMe.userId;
      const isAdmin = u.role === 'ADMIN';
      return `
        <div class="mobile-card ${u.active ? '' : 'opacity-75'}">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
            <div>
              <div class="fw-bold">${Ui.esc(u.displayName)} ${isSelf ? '<span class="badge bg-primary-subtle text-primary">Bạn</span>' : ''}</div>
              <div class="small text-muted">@${Ui.esc(u.username)}</div>
            </div>
            <div class="text-end">
              ${Ui.roleBadge(u.role)}
              <div class="mt-1">
                ${u.active
                  ? '<span class="badge bg-success-subtle text-success border">Hoạt động</span>'
                  : '<span class="badge bg-danger-subtle text-danger border">Đã khoá</span>'}
              </div>
            </div>
          </div>
          <div class="d-flex flex-wrap gap-2 pt-2 border-top">
            <button type="button" class="btn btn-outline-primary btn-sm flex-fill" data-edit-user="${u.id}">Sửa</button>
            <button type="button" class="btn btn-outline-secondary btn-sm flex-fill" data-reset-pass="${u.id}">Đổi MK</button>
            ${!isAdmin ? `<button type="button" class="btn btn-outline-warning btn-sm flex-fill" data-reset-pin="${u.id}">Đổi PIN</button>` : ''}
          </div>
        </div>`;
    }).join('');
  }

  /** Ẩn ô PIN khi ADMIN chọn tạo tài khoản vai trò ADMIN (ADMIN không có PIN – mục 4.10). */
  function toggleCreatePinField() {
    elCuPinWrap.classList.toggle('d-none', elCuRole.value === 'ADMIN');
  }

  /** Mở hộp tạo tài khoản mới. */
  function openCreateModal() {
    elCreateForm.reset();
    Ui.clearFieldErrors(elCreateForm);
    elCuRole.value = 'STAFF';
    toggleCreatePinField();
    createModal.show();
    setTimeout(() => document.getElementById('cu-display').focus(), 180);
  }

  /** Gửi POST /api/admin/users để tạo tài khoản. */
  async function handleCreateUser(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elCreateForm);

    const displayName = document.getElementById('cu-display').value.trim();
    const username = document.getElementById('cu-username').value.trim();
    const role = elCuRole.value;
    const password = document.getElementById('cu-password').value;
    const pin = document.getElementById('cu-pin').value.trim();

    // Kiểm tra trước phía giao diện theo đúng quy tắc mục 4.10
    const errs = {};
    if (!displayName) errs.displayName = 'Vui lòng nhập tên hiển thị.';
    if (!/^[a-z0-9._]{3,50}$/.test(username)) {
      errs.username = 'Tên đăng nhập gồm 3–50 ký tự chữ thường không dấu, số, dấu chấm hoặc gạch dưới.';
    }
    if (password.length < 6) errs.password = 'Mật khẩu tối thiểu 6 ký tự.';
    if (role !== 'ADMIN' && !/^\d{4,6}$/.test(pin)) {
      errs.pin = 'Chủ cửa hàng và Nhân viên bắt buộc có mã PIN gồm 4–6 chữ số.';
    }

    if (Object.keys(errs).length > 0) {
      Ui.applyValidationErrors(elCreateForm, errs);
      Ui.toast('Vui lòng kiểm tra lại các ô báo đỏ.', 'warning');
      return;
    }

    const body = { username, displayName, role, password };
    if (role !== 'ADMIN') body.pin = pin;

    const btn = document.getElementById('btn-submit-create-user');
    btn.disabled = true;
    try {
      await Api.post('/api/admin/users', body);
      createModal.hide();
      Ui.toast(`Đã tạo tài khoản "${displayName}" (@${username}).`, 'success');
      await loadUsers();
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elCreateForm, err.details);
      else if (err.code === 'USERNAME_TAKEN') Ui.applyValidationErrors(elCreateForm, { username: Ui.errorMessage(err) });
      else if (err.code === 'SELLER_NAME_TAKEN') Ui.applyValidationErrors(elCreateForm, { displayName: Ui.errorMessage(err) });
      else if (err.code === 'PIN_REQUIRED') Ui.applyValidationErrors(elCreateForm, { pin: Ui.errorMessage(err) });
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  /** Mở hộp sửa tài khoản (PUT /api/admin/users/{id}). */
  function openEditModal(user) {
    Ui.clearFieldErrors(elEditForm);
    const isAdmin = user.role === 'ADMIN';
    const isSelf = currentMe && user.id === currentMe.userId;

    document.getElementById('eu-id').value = String(user.id);
    document.getElementById('eu-username').textContent = '@' + user.username;
    document.getElementById('eu-display').value = user.displayName;

    // Quy tắc mục 4.10: chỉ đổi vai trò giữa OWNER <-> STAFF; không đổi từ/sang ADMIN
    const roleWrap = document.getElementById('eu-role-wrap');
    roleWrap.classList.toggle('d-none', isAdmin);
    if (!isAdmin) {
      document.getElementById('eu-role').value = user.role;
    }

    const activeCheck = document.getElementById('eu-active');
    activeCheck.checked = Boolean(user.active);
    activeCheck.disabled = isSelf;
    document.getElementById('eu-active-label').textContent = isSelf
      ? 'Đang hoạt động (không thể tự khoá chính mình)'
      : (user.active ? 'Đang hoạt động (gạt tắt để khoá tài khoản)' : 'Đang bị khoá (gạt bật để mở khoá)');

    editModal.show();
  }

  /** Gửi PUT /api/admin/users/{id}. */
  async function handleEditUser(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elEditForm);

    const id = Number(document.getElementById('eu-id').value);
    const target = users.find((u) => u.id === id);
    if (!target) return;

    const displayName = document.getElementById('eu-display').value.trim();
    if (!displayName) {
      Ui.applyValidationErrors(elEditForm, { displayName: 'Vui lòng nhập tên hiển thị.' });
      return;
    }

    const body = {
      displayName,
      active: document.getElementById('eu-active').checked,
    };
    if (target.role !== 'ADMIN') {
      body.role = document.getElementById('eu-role').value;
    }

    const btn = document.getElementById('btn-submit-edit-user');
    btn.disabled = true;
    try {
      await Api.put(`/api/admin/users/${id}`, body);
      editModal.hide();
      Ui.toast(`Đã cập nhật tài khoản "${displayName}".`, 'success');
      await loadUsers();
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elEditForm, err.details);
      else if (err.code === 'SELLER_NAME_TAKEN') Ui.applyValidationErrors(elEditForm, { displayName: Ui.errorMessage(err) });
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  /** Mở hộp đặt lại mật khẩu. */
  function openResetPassModal(user) {
    elResetPassForm.reset();
    Ui.clearFieldErrors(elResetPassForm);
    document.getElementById('rp-id').value = String(user.id);
    document.getElementById('rp-name').textContent = `${user.displayName} (@${user.username})`;
    resetPassModal.show();
    setTimeout(() => document.getElementById('rp-pass').focus(), 180);
  }

  /** Gửi POST /api/admin/users/{id}/reset-password. */
  async function handleResetPass(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elResetPassForm);
    const id = Number(document.getElementById('rp-id').value);
    const newPassword = document.getElementById('rp-pass').value;

    if (newPassword.length < 6) {
      Ui.applyValidationErrors(elResetPassForm, { newPassword: 'Mật khẩu mới tối thiểu 6 ký tự.' });
      return;
    }

    const btn = document.getElementById('btn-submit-reset-pass');
    btn.disabled = true;
    try {
      await Api.post(`/api/admin/users/${id}/reset-password`, { newPassword });
      resetPassModal.hide();
      Ui.toast('Đã đặt lại mật khẩu thành công.', 'success');
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elResetPassForm, err.details);
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  /** Mở hộp đặt lại PIN. */
  function openResetPinModal(user) {
    elResetPinForm.reset();
    Ui.clearFieldErrors(elResetPinForm);
    document.getElementById('rpin-id').value = String(user.id);
    document.getElementById('rpin-name').textContent = `${user.displayName} (@${user.username})`;
    resetPinModal.show();
    setTimeout(() => document.getElementById('rpin-val').focus(), 180);
  }

  /** Gửi POST /api/admin/users/{id}/reset-pin. */
  async function handleResetPin(e) {
    e.preventDefault();
    Ui.clearFieldErrors(elResetPinForm);
    const id = Number(document.getElementById('rpin-id').value);
    const newPin = document.getElementById('rpin-val').value.trim();

    if (!/^\d{4,6}$/.test(newPin)) {
      Ui.applyValidationErrors(elResetPinForm, { newPin: 'Mã PIN phải gồm đúng 4–6 chữ số.' });
      return;
    }

    const btn = document.getElementById('btn-submit-reset-pin');
    btn.disabled = true;
    try {
      await Api.post(`/api/admin/users/${id}/reset-pin`, { newPin });
      resetPinModal.hide();
      Ui.toast('Đã đặt lại mã PIN thành công.', 'success');
      await loadUsers();
    } catch (err) {
      if (err.code === 'VALIDATION_ERROR') Ui.applyValidationErrors(elResetPinForm, err.details);
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  // ==================== GẮN SỰ KIỆN ====================
  document.getElementById('btn-add-user').addEventListener('click', openCreateModal);
  elCuRole.addEventListener('change', toggleCreatePinField);
  elCreateForm.addEventListener('submit', handleCreateUser);
  elEditForm.addEventListener('submit', handleEditUser);
  elResetPassForm.addEventListener('submit', handleResetPass);
  elResetPinForm.addEventListener('submit', handleResetPin);

  document.getElementById('eu-active').addEventListener('change', (e) => {
    document.getElementById('eu-active-label').textContent = e.target.checked
      ? 'Đang hoạt động (gạt tắt để khoá tài khoản)'
      : 'Đang bị khoá (gạt bật để mở khoá)';
  });

  [elRows, elCards].forEach((container) => {
    container.addEventListener('click', (e) => {
      const editBtn = e.target.closest('[data-edit-user]');
      if (editBtn) {
        const u = users.find((x) => x.id === Number(editBtn.dataset.editUser));
        if (u) openEditModal(u);
        return;
      }
      const passBtn = e.target.closest('[data-reset-pass]');
      if (passBtn) {
        const u = users.find((x) => x.id === Number(passBtn.dataset.resetPass));
        if (u) openResetPassModal(u);
        return;
      }
      const pinBtn = e.target.closest('[data-reset-pin]');
      if (pinBtn) {
        const u = users.find((x) => x.id === Number(pinBtn.dataset.resetPin));
        if (u) openResetPinModal(u);
      }
    });
  });

  // ==================== KHỞI CHẠY ====================
  async function init() {
    currentMe = await Ui.ready();
    if (currentMe.role !== 'ADMIN') return;
    await loadUsers();
  }

  init();
})();
