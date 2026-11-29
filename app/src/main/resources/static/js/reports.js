/**
 * FILE: static/js/reports.js
 * THUỘC MODULE: Báo cáo doanh thu (màn hình reports.html).
 * AI GỌI NÓ: static/reports.html.
 *
 * CÔNG DỤNG:
 * - Chọn kỳ nhanh (Hôm nay / Tuần này / Tháng này / Tuỳ chọn) + gộp theo Ngày / Tuần / Tháng.
 * - Gọi GET /api/reports/revenue thông qua Ui.runWithOwnerPin (bọc Api.withOwnerPin).
 * - Vẽ biểu đồ cột bằng Chart.js và hiển thị bảng số liệu + dòng tổng.
 * - Cho phép chủ quán bấm "Khoá báo cáo" (POST /api/owner/lock) khi rời máy.
 */
(() => {
  // Giữ đối tượng biểu đồ Chart.js hiện tại để huỷ (destroy) trước khi vẽ lại, tránh chồng hình
  let chartInstance = null;

  // Tham chiếu DOM
  const elFrom = document.getElementById('rep-from');
  const elTo = document.getElementById('rep-to');
  const elGroup = document.getElementById('rep-group');
  const elFilterForm = document.getElementById('report-filter-form');
  const elBtnLock = document.getElementById('btn-lock-owner');
  const elLockedBox = document.getElementById('rep-locked-box');
  const elLockedMsg = document.getElementById('rep-locked-msg');
  const elContent = document.getElementById('rep-content');
  const elTotalRevenue = document.getElementById('rep-total-revenue');
  const elTotalOrders = document.getElementById('rep-total-orders');
  const elChartCard = document.getElementById('rep-chart-card');
  const elRows = document.getElementById('rep-rows');
  const elFoot = document.getElementById('rep-foot');
  const presetBtns = document.querySelectorAll('[data-preset]');

  /**
   * Tính ngày đầu tuần (Thứ Hai) của ngày truyền vào – khớp quy ước tuần của backend (mục 4.9).
   * Ví dụ: Chủ nhật 29/11/2026 -> Thứ Hai 23/11/2026.
   */
  function startOfWeek(d = new Date()) {
    const copy = new Date(d.getFullYear(), d.getMonth(), d.getDate());
    // getDay(): 0 = Chủ nhật, 1 = Thứ Hai ... 6 = Thứ Bảy
    const diff = (copy.getDay() + 6) % 7;
    copy.setDate(copy.getDate() - diff);
    return copy;
  }

  /** Áp dụng một bộ chọn kỳ nhanh (today / week / month / custom). */
  function applyPreset(preset) {
    const now = new Date();
    const todayIso = Ui.toIsoDate(now);

    presetBtns.forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.preset === preset);
    });

    if (preset === 'today') {
      elFrom.value = todayIso;
      elTo.value = todayIso;
      elGroup.value = 'DAY';
    } else if (preset === 'week') {
      elFrom.value = Ui.toIsoDate(startOfWeek(now));
      elTo.value = todayIso;
      elGroup.value = 'DAY';
    } else if (preset === 'month') {
      const firstOfMonth = new Date(now.getFullYear(), now.getMonth(), 1);
      elFrom.value = Ui.toIsoDate(firstOfMonth);
      elTo.value = todayIso;
      elGroup.value = 'DAY';
    } else {
      // Tuỳ chọn: giữ nguyên ngày đang chọn và đưa con trỏ vào ô "Từ ngày"
      elFrom.focus();
    }
  }

  /**
   * Tải báo cáo doanh thu từ GET /api/reports/revenue.
   * Bọc trong Ui.runWithOwnerPin (gọi Api.withOwnerPin) để tự hỏi PIN khi phiên chưa mở khoá.
   */
  async function loadRevenueReport() {
    // Bước 1: Kiểm tra ngày hợp lệ
    if (!elFrom.value || !elTo.value) {
      Ui.toast('Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.', 'warning');
      return;
    }
    if (elTo.value < elFrom.value) {
      Ui.toast('Ngày kết thúc không được trước ngày bắt đầu.', 'warning');
      return;
    }

    const params = new URLSearchParams({
      from: elFrom.value,
      to: elTo.value,
      groupBy: elGroup.value,
    });

    const btnView = document.getElementById('btn-view-report');
    btnView.disabled = true;

    try {
      // Bước 2: Gọi API báo cáo (nếu backend trả 403 PIN_REQUIRED -> Api.withOwnerPin tự hỏi PIN & thử lại)
      const data = await Ui.runWithOwnerPin(() => Api.get('/api/reports/revenue?' + params.toString()));

      // Bước 3: Mở thành công -> hiện nút khoá, ẩn khung khoá, vẽ số liệu + biểu đồ
      elLockedBox.classList.add('d-none');
      elContent.classList.remove('d-none');
      elBtnLock.classList.remove('d-none');
      renderReport(data);
    } catch (err) {
      if (err.code === 'PIN_REQUIRED' || err.code === 'PIN_INVALID' || err.code === 'PIN_BLOCKED') {
        elContent.classList.add('d-none');
        elLockedBox.classList.remove('d-none');
        elLockedMsg.textContent = Ui.errorMessage(err);
      }
      Ui.toast(Ui.errorMessage(err), 'danger');
    } finally {
      btnView.disabled = false;
    }
  }

  /** Vẽ thẻ tổng, bảng chi tiết + dòng tổng, và biểu đồ cột Chart.js. */
  function renderReport(data) {
    const rows = Array.isArray(data.rows) ? data.rows : [];
    elTotalRevenue.textContent = Api.money(data.totalRevenue);
    elTotalOrders.textContent = `${data.totalOrders} đơn`;

    // Vẽ bảng số liệu
    if (rows.length === 0) {
      elRows.innerHTML = '<tr><td colspan="3" class="text-center py-4 text-muted">Không có đơn hoàn thành nào trong khoảng thời gian này.</td></tr>';
      elFoot.innerHTML = '';
    } else {
      elRows.innerHTML = rows.map((r) => `
        <tr>
          <td class="fw-semibold">${Ui.esc(r.label)}</td>
          <td class="money">${r.orderCount}</td>
          <td class="money fw-bold text-primary">${Api.money(r.revenue)}</td>
        </tr>`).join('');

      elFoot.innerHTML = `
        <tr>
          <td>TỔNG CỘNG</td>
          <td class="money">${data.totalOrders}</td>
          <td class="money text-primary fs-5">${Api.money(data.totalRevenue)}</td>
        </tr>`;
    }

    // Vẽ biểu đồ cột bằng Chart.js (nếu tải được thư viện từ CDN và có ít nhất 1 dòng dữ liệu)
    renderChart(rows);
  }

  /** Vẽ biểu đồ cột doanh thu bằng Chart.js, tự co giãn theo màn hình điện thoại. */
  function renderChart(rows) {
    if (chartInstance) {
      chartInstance.destroy();
      chartInstance = null;
    }

    // Nếu không có dữ liệu hoặc mạng ngoại tuyến không tải được Chart.js -> ẩn khung biểu đồ
    if (typeof window.Chart === 'undefined' || rows.length === 0) {
      elChartCard.classList.add('d-none');
      return;
    }

    elChartCard.classList.remove('d-none');
    const ctx = document.getElementById('revenueChart').getContext('2d');
    chartInstance = new window.Chart(ctx, {
      type: 'bar',
      data: {
        labels: rows.map((r) => r.label),
        datasets: [
          {
            label: 'Doanh thu (đ)',
            data: rows.map((r) => Number(r.revenue || 0)),
            backgroundColor: 'rgba(13, 110, 253, 0.78)',
            borderColor: '#0d6efd',
            borderWidth: 1,
            borderRadius: 6,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              // Hiển thị số tiền có dấu chấm nghìn + chữ "đ" và số đơn trong chú thích khi chạm vào cột
              label: (context) => {
                const row = rows[context.dataIndex];
                return `Doanh thu: ${Api.money(row.revenue)} (${row.orderCount} đơn)`;
              },
            },
          },
        },
        scales: {
          y: {
            beginAtZero: true,
            ticks: {
              // Rút gọn trục tung cho gọn trên màn hình điện thoại (ví dụ 2.000.000 -> "2 tr")
              callback: (value) => {
                const v = Number(value);
                if (v >= 1_000_000) return (v / 1_000_000).toLocaleString('vi-VN') + ' tr';
                if (v >= 1_000) return (v / 1_000).toLocaleString('vi-VN') + 'k';
                return String(v);
              },
            },
          },
        },
      },
    });
  }

  /** Khoá lại quyền xem báo cáo ngay lập tức (POST /api/owner/lock – mục 4.2). */
  async function lockOwnerPin() {
    try {
      await Api.post('/api/owner/lock');
      elContent.classList.add('d-none');
      elBtnLock.classList.add('d-none');
      elLockedBox.classList.remove('d-none');
      elLockedMsg.textContent = 'Đã khoá báo cáo. Bấm nút bên dưới để nhập lại PIN khi cần xem.';
      Ui.toast('Đã khoá báo cáo.', 'info');
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  // ==================== GẮN SỰ KIỆN ====================

  presetBtns.forEach((btn) => {
    btn.addEventListener('click', () => {
      const preset = btn.dataset.preset;
      applyPreset(preset);
      if (preset !== 'custom') {
        loadRevenueReport();
      }
    });
  });

  // Khi người dùng tự chỉnh ô ngày -> tự đánh dấu nút "Tuỳ chọn"
  [elFrom, elTo].forEach((el) => {
    el.addEventListener('change', () => {
      presetBtns.forEach((btn) => btn.classList.toggle('active', btn.dataset.preset === 'custom'));
    });
  });

  elFilterForm.addEventListener('submit', (e) => {
    e.preventDefault();
    loadRevenueReport();
  });

  document.getElementById('btn-unlock-retry').addEventListener('click', loadRevenueReport);
  elBtnLock.addEventListener('click', lockOwnerPin);

  // ==================== KHỞI CHẠY TRANG ====================
  async function init() {
    // Mặc định chọn "Tháng này" để ngay khi mở báo cáo demo sẽ có số liệu ngay
    applyPreset('month');
    try {
      // Kiểm tra trạng thái mở khoá PIN trước (GET /api/me) để không bất ngờ bật hộp prompt nếu chưa mở
      const me = await Api.get('/api/me');
      if (me && me.ownerUnlocked) {
        await loadRevenueReport();
      } else {
        elLockedBox.classList.remove('d-none');
      }
    } catch (err) {
      Ui.toast(Ui.errorMessage(err), 'danger');
    }
  }

  init();
})();
