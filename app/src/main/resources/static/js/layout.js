/** Thanh menu dùng chung. Mỗi trang có <nav id="app-nav" data-active="..."></nav>. */
(function () {
  const pages = [
    { key: 'sale', href: '/', label: 'Bán hàng' },
    { key: 'products', href: '/products.html', label: 'Sản phẩm' },
    { key: 'inventory', href: '/inventory.html', label: 'Kho' },
    { key: 'orders', href: '/orders.html', label: 'Đơn hàng' },
    { key: 'reports', href: '/reports.html', label: 'Báo cáo' },
  ];
  const nav = document.getElementById('app-nav');
  if (!nav) return;
  const active = nav.dataset.active;
  nav.className = 'navbar navbar-expand-md navbar-dark bg-primary';
  nav.innerHTML = `
    <div class="container-fluid">
      <a class="navbar-brand" href="/">Cửa hàng</a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#nav-menu"
              aria-label="Mở menu"><span class="navbar-toggler-icon"></span></button>
      <div class="collapse navbar-collapse" id="nav-menu">
        <ul class="navbar-nav me-auto">
          ${pages.map(p => `<li class="nav-item">
              <a class="nav-link ${p.key === active ? 'active fw-bold' : ''}" href="${p.href}">${p.label}</a>
            </li>`).join('')}
        </ul>
        <button class="btn btn-outline-light" id="btn-logout">Đăng xuất</button>
      </div>
    </div>`;
  document.getElementById('btn-logout').addEventListener('click', () => Api.logout());
})();
