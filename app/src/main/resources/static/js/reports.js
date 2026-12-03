/**
 * FILE: static/js/reports.js
 * THUỘC MODULE: Báo cáo kinh doanh – CHỈ OWNER (mục 4.9, 5.4 & mục 7 #5).
 * AI GỌI NÓ: static/reports.html.
 *
 * CÔNG DỤNG:
 * - Không còn dùng Api.withOwnerPin hay /api/owner/* (bảo vệ bằng vai trò OWNER từ D15).
 * - Quản lý 4 tab báo cáo thật:
 *     1. Doanh thu      -> GET /api/reports/revenue
 *     2. Bán chạy       -> GET /api/reports/best-sellers
 *     3. Bán chậm       -> GET /api/reports/slow-moving
 *     4. Lợi nhuận gộp  -> GET /api/reports/gross-profit
 */
(() => {
  let revChart = null;
  let profitChart = null;
  // Ghi nhớ tab nào đã tải lần đầu để khi bấm chuyển tab sẽ tự nạp số liệu ngay
  const loadedTabs = { rev: false, best: false, slow: false, profit: false };

  /** Tính ngày Thứ Hai đầu tuần (khớp quy ước tuần của backend). */
  function startOfWeek(d = new Date()) {
    const copy = new Date(d.getFullYear(), d.getMonth(), d.getDate());
    copy.setDate(copy.getDate() - ((copy.getDay() + 6) % 7));
    return copy;
  }

  /** Tính ngày cách hôm nay N ngày về trước. */
  function daysAgo(n) {
    const d = new Date();
    d.setDate(d.getDate() - n);
    return d;
  }

  /** Rút gọn số tiền trục tung cho biểu đồ dễ nhìn trên điện thoại (2.000.000 -> "2 tr"). */
  function shortVndTick(value) {
    const v = Number(value);
    if (Math.abs(v) >= 1_000_000) return (v / 1_000_000).toLocaleString('vi-VN', { maximumFractionDigits: 1 }) + ' tr';
    if (Math.abs(v) >= 1_000) return (v / 1_000).toLocaleString('vi-VN') + 'k';
    return String(v);
  }

  // ==================== TAB 1: DOANH THU ====================
  const elRevFrom = document.getElementById('rev-from');
  const elRevTo = document.getElementById('rev-to');
  const elRevGroup = document.getElementById('rev-group');
  const revPresetBtns = document.querySelectorAll('[data-rev-preset]');

  function applyRevPreset(preset) {
    const now = new Date();
    const today = Ui.toIsoDate(now);
    revPresetBtns.forEach((b) => b.classList.toggle('active', b.dataset.revPreset === preset));

    if (preset === 'today') {
      elRevFrom.value = today; elRevTo.value = today; elRevGroup.value = 'DAY';
    } else if (preset === 'week') {
      elRevFrom.value = Ui.toIsoDate(startOfWeek(now)); elRevTo.value = today; elRevGroup.value = 'DAY';
    } else if (preset === 'month') {
      elRevFrom.value = Ui.toIsoDate(new Date(now.getFullYear(), now.getMonth(), 1));
      elRevTo.value = today; elRevGroup.value = 'DAY';
    } else {
      elRevFrom.focus();
    }
  }

  /**
   * F16: tải sổ doanh thu mẫu S1a-HKD (Excel) cho khoảng ngày đang chọn ở tab Doanh thu.
   * Dùng Api.download (không dùng location.href) để nếu lỗi thì hiện thông báo thay vì trang JSON.
   */
  async function exportRevenueExcel() {
    if (!elRevFrom.value || !elRevTo.value || elRevTo.value < elRevFrom.value) {
      Ui.toast('Chọn khoảng ngày hợp lệ trước khi tải sổ.', 'warning');
      return;
    }
    const btn = document.getElementById('rev-export-btn');
    btn.disabled = true;                                  // chống bấm 2 lần khi đang tải
    try {
      const params = new URLSearchParams({ from: elRevFrom.value, to: elRevTo.value });
      await Api.download('/api/reports/revenue/export?' + params,
        `so-doanh-thu_${elRevFrom.value}_${elRevTo.value}.xlsx`);
      Ui.toast('Đã tải sổ doanh thu.', 'success');
    } catch (e) {
      Ui.toast(e.message, 'danger');
    } finally {
      btn.disabled = false;
    }
  }

  async function loadRevenue() {
    if (elRevTo.value < elRevFrom.value) {
      Ui.toast('Ngày kết thúc không được trước ngày bắt đầu.', 'warning');
      return;
    }
    const params = new URLSearchParams({ from: elRevFrom.value, to: elRevTo.value, groupBy: elRevGroup.value });
    try {
      const data = await Api.get('/api/reports/revenue?' + params);
      loadedTabs.rev = true;
      const rows = data.rows || [];

      document.getElementById('rev-total-revenue').textContent = Api.money(data.totalRevenue);
      document.getElementById('rev-total-orders').textContent = `${data.totalOrders} đơn`;

      const tbody = document.getElementById('rev-rows');
      const tfoot = document.getElementById('rev-foot');
      if (rows.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3" class="text-center py-4 text-muted">Không có đơn hoàn thành nào trong kỳ này.</td></tr>';
        tfoot.innerHTML = '';
      } else {
        tbody.innerHTML = rows.map((r) => `
          <tr>
            <td class="fw-semibold">${Ui.esc(r.label)}</td>
            <td class="money">${r.orderCount}</td>
            <td class="money fw-bold text-primary">${Api.money(r.revenue)}</td>
          </tr>`).join('');
        tfoot.innerHTML = `
          <tr>
            <td>TỔNG CỘNG</td>
            <td class="money">${data.totalOrders}</td>
            <td class="money text-primary fs-5">${Api.money(data.totalRevenue)}</td>
          </tr>`;
      }

      if (revChart) { revChart.destroy(); revChart = null; }
      const chartCard = document.getElementById('rev-chart-card');
      if (typeof window.Chart === 'undefined' || rows.length === 0) {
        chartCard.classList.add('d-none');
      } else {
        chartCard.classList.remove('d-none');
        revChart = new window.Chart(document.getElementById('revenueChart').getContext('2d'), {
          type: 'bar',
          data: {
            labels: rows.map((r) => r.label),
            datasets: [{
              label: 'Doanh thu (đ)',
              data: rows.map((r) => Number(r.revenue || 0)),
              backgroundColor: 'rgba(15, 76, 129, 0.82)',
              borderColor: '#0f4c81',
              borderWidth: 1,
              borderRadius: 6,
            }],
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { display: false },
              tooltip: {
                callbacks: {
                  label: (ctx) => {
                    const r = rows[ctx.dataIndex];
                    return `Doanh thu: ${Api.money(r.revenue)} (${r.orderCount} đơn)`;
                  },
                },
              },
            },
            scales: { y: { beginAtZero: true, ticks: { callback: shortVndTick } } },
          },
        });
      }
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== TAB 2: HÀNG BÁN CHẠY ====================
  const elBestFrom = document.getElementById('best-from');
  const elBestTo = document.getElementById('best-to');
  const elBestLimit = document.getElementById('best-limit');
  const bestPresetBtns = document.querySelectorAll('[data-best-preset]');

  function applyBestPreset(preset) {
    const now = new Date();
    const today = Ui.toIsoDate(now);
    bestPresetBtns.forEach((b) => b.classList.toggle('active', b.dataset.bestPreset === preset));
    if (preset === 'week') elBestFrom.value = Ui.toIsoDate(startOfWeek(now));
    else if (preset === '60days') elBestFrom.value = Ui.toIsoDate(daysAgo(60));
    else elBestFrom.value = Ui.toIsoDate(new Date(now.getFullYear(), now.getMonth(), 1));
    elBestTo.value = today;
  }

  async function loadBestSellers() {
    if (elBestTo.value < elBestFrom.value) {
      Ui.toast('Ngày kết thúc không được trước ngày bắt đầu.', 'warning');
      return;
    }
    const rankBy = document.querySelector('input[name="bestRankBy"]:checked')?.value || 'QUANTITY';
    const params = new URLSearchParams({
      from: elBestFrom.value,
      to: elBestTo.value,
      limit: elBestLimit.value,
      rankBy,
    });
    try {
      const data = await Api.get('/api/reports/best-sellers?' + params);
      loadedTabs.best = true;
      const rows = data.rows || [];
      const tbody = document.getElementById('best-rows');
      const cards = document.getElementById('best-cards');

      if (rows.length === 0) {
        const empty = '<div class="text-center py-4 text-muted">Không có dữ liệu bán hàng trong kỳ này.</div>';
        tbody.innerHTML = `<tr><td colspan="5">${empty}</td></tr>`;
        cards.innerHTML = `<div class="card">${empty}</div>`;
        return;
      }

      const rankBadge = (rank) => {
        const cls = rank <= 3 ? `rank-${rank}` : 'rank-other';
        return `<span class="rank-badge ${cls}">#${rank}</span>`;
      };

      tbody.innerHTML = rows.map((r) => `
        <tr>
          <td>${rankBadge(r.rank)}</td>
          <td class="fw-bold">${Ui.esc(r.productName)} <span class="small fw-normal text-muted">(${Ui.esc(r.unit)})</span></td>
          <td class="money ${rankBy === 'QUANTITY' ? 'fw-bold text-success fs-5' : ''}">${Api.qty(r.quantitySold)} ${Ui.esc(r.unit)}</td>
          <td class="money">${r.orderCount} đơn</td>
          <td class="money ${rankBy === 'REVENUE' ? 'fw-bold text-primary fs-5' : 'fw-semibold'}">${Api.money(r.revenue)}</td>
        </tr>`).join('');

      cards.innerHTML = rows.map((r) => `
        <div class="mobile-card">
          <div class="d-flex align-items-start gap-2 mb-2">
            ${rankBadge(r.rank)}
            <div class="min-w-0 flex-fill">
              <div class="fw-bold lh-sm">${Ui.esc(r.productName)}</div>
              <div class="small text-muted">${r.orderCount} đơn hàng</div>
            </div>
          </div>
          <div class="d-flex justify-content-between align-items-center pt-2 border-top small">
            <span>Đã bán: <strong class="text-success">${Api.qty(r.quantitySold)} ${Ui.esc(r.unit)}</strong></span>
            <span>Doanh thu: <strong class="text-primary">${Api.money(r.revenue)}</strong></span>
          </div>
        </div>`).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== TAB 3: HÀNG BÁN CHẬM ====================
  const elSlowDays = document.getElementById('slow-days');
  const slowPresetBtns = document.querySelectorAll('[data-slow-days]');

  async function loadSlowMoving() {
    const days = Ui.parseMoney(elSlowDays.value, 30);
    if (days < 1 || days > 3650) {
      Ui.toast('Số ngày phải từ 1 trở lên.', 'warning');
      return;
    }
    try {
      const data = await Api.get(`/api/reports/slow-moving?days=${days}`);
      loadedTabs.slow = true;
      const rows = data.rows || [];

      document.getElementById('slow-total-value').textContent = Api.money(data.totalStockValue);
      document.getElementById('slow-total-count').textContent = `${rows.length} mặt hàng`;

      const tbody = document.getElementById('slow-rows');
      const cards = document.getElementById('slow-cards');

      if (rows.length === 0) {
        const empty = `<div class="text-center py-4 text-success fw-semibold"><i class="bi bi-check-circle-fill me-2"></i>Không có mặt hàng nào tồn đọng quá ${days} ngày.</div>`;
        tbody.innerHTML = `<tr><td colspan="6">${empty}</td></tr>`;
        cards.innerHTML = `<div class="card">${empty}</div>`;
        return;
      }

      const staleBadge = (r) => {
        if (r.daysSinceLastSale === null || r.daysSinceLastSale === undefined) {
          return '<span class="badge bg-danger">Chưa bán lần nào</span>';
        }
        return `<span class="badge bg-warning-subtle text-warning-emphasis border border-warning-subtle">${r.daysSinceLastSale} ngày chưa bán</span>
                <div class="small text-muted mt-1">${Ui.formatDateTime(r.lastSoldAt)}</div>`;
      };

      tbody.innerHTML = rows.map((r) => `
        <tr>
          <td>
            <div class="fw-bold">${Ui.esc(r.name)}</div>
            <div class="small text-muted">${Ui.esc(r.code || '')}</div>
          </td>
          <td>${Ui.esc(r.categoryName)}</td>
          <td class="money fw-bold">${Api.qty(r.stockQty)} ${Ui.esc(r.unit)}</td>
          <td class="money text-muted">${Api.money(r.costPrice)}</td>
          <td class="money fw-bold text-danger">${Api.money(r.stockValue)}</td>
          <td>${staleBadge(r)}</td>
        </tr>`).join('');

      cards.innerHTML = rows.map((r) => `
        <div class="mobile-card ${r.daysSinceLastSale === null ? 'row-out' : 'row-low'}">
          <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
            <div class="min-w-0">
              <div class="fw-bold">${Ui.esc(r.name)}</div>
              <div class="small text-muted">${Ui.esc(r.categoryName)} · Tồn: <strong>${Api.qty(r.stockQty)} ${Ui.esc(r.unit)}</strong></div>
            </div>
            <div class="text-end flex-shrink-0">
              <div class="small text-muted">Vốn đọng</div>
              <div class="fw-bold text-danger money">${Api.money(r.stockValue)}</div>
            </div>
          </div>
          <div class="pt-2 mt-1 border-top">${staleBadge(r)}</div>
        </div>`).join('');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== TAB 4: LỢI NHUẬN GỘP ====================
  const elProfitFrom = document.getElementById('profit-from');
  const elProfitTo = document.getElementById('profit-to');
  const elProfitGroup = document.getElementById('profit-group');
  const profitPresetBtns = document.querySelectorAll('[data-profit-preset]');

  function applyProfitPreset(preset) {
    const now = new Date();
    const today = Ui.toIsoDate(now);
    profitPresetBtns.forEach((b) => b.classList.toggle('active', b.dataset.profitPreset === preset));
    if (preset === 'week') {
      elProfitFrom.value = Ui.toIsoDate(startOfWeek(now)); elProfitTo.value = today; elProfitGroup.value = 'DAY';
    } else if (preset === 'month') {
      elProfitFrom.value = Ui.toIsoDate(new Date(now.getFullYear(), now.getMonth(), 1));
      elProfitTo.value = today; elProfitGroup.value = 'DAY';
    } else if (preset === '60days') {
      elProfitFrom.value = Ui.toIsoDate(daysAgo(60)); elProfitTo.value = today; elProfitGroup.value = 'MONTH';
    } else {
      elProfitFrom.focus();
    }
  }

  async function loadGrossProfit() {
    if (elProfitTo.value < elProfitFrom.value) {
      Ui.toast('Ngày kết thúc không được trước ngày bắt đầu.', 'warning');
      return;
    }
    const params = new URLSearchParams({
      from: elProfitFrom.value,
      to: elProfitTo.value,
      groupBy: elProfitGroup.value,
    });
    try {
      const data = await Api.get('/api/reports/gross-profit?' + params);
      loadedTabs.profit = true;
      const rows = data.rows || [];

      document.getElementById('profit-total-rev').textContent = Api.money(data.totalRevenue);
      document.getElementById('profit-total-cost').textContent = Api.money(data.totalCost);
      document.getElementById('profit-total-gross').textContent = Api.money(data.totalGrossProfit);
      document.getElementById('profit-total-margin').textContent = `${Number(data.marginPercent || 0).toLocaleString('vi-VN', { maximumFractionDigits: 1 })}%`;

      const tbody = document.getElementById('profit-rows');
      const tfoot = document.getElementById('profit-foot');
      if (rows.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="text-center py-4 text-muted">Không có đơn hoàn thành nào trong kỳ này.</td></tr>';
        tfoot.innerHTML = '';
      } else {
        tbody.innerHTML = rows.map((r) => `
          <tr>
            <td class="fw-semibold">${Ui.esc(r.label)}</td>
            <td class="money">${Api.money(r.revenue)}</td>
            <td class="money text-muted">${Api.money(r.cost)}</td>
            <td class="money fw-bold text-success">${Api.money(r.grossProfit)}</td>
            <td class="money fw-semibold">${Number(r.marginPercent || 0).toLocaleString('vi-VN', { maximumFractionDigits: 1 })}%</td>
          </tr>`).join('');
        tfoot.innerHTML = `
          <tr>
            <td>TỔNG CỘNG</td>
            <td class="money">${Api.money(data.totalRevenue)}</td>
            <td class="money">${Api.money(data.totalCost)}</td>
            <td class="money text-success fs-5">${Api.money(data.totalGrossProfit)}</td>
            <td class="money text-success">${Number(data.marginPercent || 0).toLocaleString('vi-VN', { maximumFractionDigits: 1 })}%</td>
          </tr>`;
      }

      if (profitChart) { profitChart.destroy(); profitChart = null; }
      const chartCard = document.getElementById('profit-chart-card');
      if (typeof window.Chart === 'undefined' || rows.length === 0) {
        chartCard.classList.add('d-none');
      } else {
        chartCard.classList.remove('d-none');
        profitChart = new window.Chart(document.getElementById('profitChart').getContext('2d'), {
          type: 'bar',
          data: {
            labels: rows.map((r) => r.label),
            datasets: [
              {
                label: 'Doanh thu (đ)',
                data: rows.map((r) => Number(r.revenue || 0)),
                backgroundColor: 'rgba(15, 76, 129, 0.78)',
                borderRadius: 6,
              },
              {
                label: 'Lãi gộp (đ)',
                data: rows.map((r) => Number(r.grossProfit || 0)),
                backgroundColor: 'rgba(13, 122, 95, 0.85)',
                borderRadius: 6,
              },
            ],
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              tooltip: {
                callbacks: {
                  label: (ctx) => `${ctx.dataset.label}: ${Api.money(ctx.raw)}`,
                },
              },
            },
            scales: { y: { beginAtZero: true, ticks: { callback: shortVndTick } } },
          },
        });
      }
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== GẮN SỰ KIỆN ====================
  // Tab 1: Doanh thu
  revPresetBtns.forEach((b) => b.addEventListener('click', () => {
    applyRevPreset(b.dataset.revPreset);
    if (b.dataset.revPreset !== 'custom') loadRevenue();
  }));
  [elRevFrom, elRevTo].forEach((el) => el.addEventListener('change', () => {
    revPresetBtns.forEach((b) => b.classList.toggle('active', b.dataset.revPreset === 'custom'));
  }));
  document.getElementById('rev-form').addEventListener('submit', (e) => { e.preventDefault(); loadRevenue(); });
  document.getElementById('rev-export-btn').addEventListener('click', exportRevenueExcel);

  // Tab 2: Bán chạy
  bestPresetBtns.forEach((b) => b.addEventListener('click', () => {
    applyBestPreset(b.dataset.bestPreset);
    loadBestSellers();
  }));
  document.querySelectorAll('input[name="bestRankBy"]').forEach((r) => r.addEventListener('change', loadBestSellers));
  elBestLimit.addEventListener('change', loadBestSellers);
  document.getElementById('best-form').addEventListener('submit', (e) => { e.preventDefault(); loadBestSellers(); });

  // Tab 3: Bán chậm
  slowPresetBtns.forEach((b) => b.addEventListener('click', () => {
    slowPresetBtns.forEach((x) => x.classList.toggle('active', x === b));
    elSlowDays.value = b.dataset.slowDays;
    loadSlowMoving();
  }));
  document.getElementById('slow-form').addEventListener('submit', (e) => { e.preventDefault(); loadSlowMoving(); });

  // Tab 4: Lợi nhuận gộp
  profitPresetBtns.forEach((b) => b.addEventListener('click', () => {
    applyProfitPreset(b.dataset.profitPreset);
    if (b.dataset.profitPreset !== 'custom') loadGrossProfit();
  }));
  [elProfitFrom, elProfitTo].forEach((el) => el.addEventListener('change', () => {
    profitPresetBtns.forEach((b) => b.classList.toggle('active', b.dataset.profitPreset === 'custom'));
  }));
  document.getElementById('profit-form').addEventListener('submit', (e) => { e.preventDefault(); loadGrossProfit(); });

  // Nạp dữ liệu ngay lần đầu người dùng mở từng tab
  document.getElementById('tab-best-btn').addEventListener('shown.bs.tab', () => { if (!loadedTabs.best) loadBestSellers(); });
  document.getElementById('tab-slow-btn').addEventListener('shown.bs.tab', () => { if (!loadedTabs.slow) loadSlowMoving(); });
  document.getElementById('tab-profit-btn').addEventListener('shown.bs.tab', () => { if (!loadedTabs.profit) loadGrossProfit(); });

  // ==================== KHỞI CHẠY ====================
  async function init() {
    const me = await Ui.ready();
    if (me.role !== 'OWNER') return; // layout.js tự chuyển người không phải OWNER về /

    applyRevPreset('month');
    applyBestPreset('month');
    applyProfitPreset('60days');

    await loadRevenue();
  }

  init();
})();
