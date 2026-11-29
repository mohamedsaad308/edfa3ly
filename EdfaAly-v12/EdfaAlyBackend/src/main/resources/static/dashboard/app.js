const API = '';
const TOKEN_KEY = 'edfaaly_admin_token';

const loginSection = document.getElementById('login-section');
const dashboardSection = document.getElementById('dashboard-section');
const loginForm = document.getElementById('login-form');
const loginError = document.getElementById('login-error');
const dashboardError = document.getElementById('dashboard-error');

function showLogin() {
  loginSection.hidden = false;
  dashboardSection.hidden = true;
}

function showDashboard() {
  loginSection.hidden = true;
  dashboardSection.hidden = false;
}

function fmtDate(v) {
  if (!v) return '-';
  return String(v).replace('T', ' ').substring(0, 16);
}

function fmtNum(v) {
  if (v === null || v === undefined) return '-';
  return Number(v).toLocaleString('en-EG', { maximumFractionDigits: 2 });
}

async function apiFetch(path) {
  const res = await fetch(API + path, {
    headers: { 'Authorization': 'Bearer ' + localStorage.getItem(TOKEN_KEY) }
  });
  if (res.status === 401 || res.status === 403) {
    localStorage.removeItem(TOKEN_KEY);
    showLogin();
    throw new Error('unauthorized');
  }
  if (!res.ok) throw new Error('HTTP ' + res.status);
  return res.json();
}

async function loadDashboard() {
  try {
    const stats = await apiFetch('/api/admin/stats');
    document.getElementById('stat-riders').textContent = fmtNum(stats.totalRiders);
    document.getElementById('stat-drivers').textContent = fmtNum(stats.totalDrivers);
    document.getElementById('stat-trips').textContent = fmtNum(stats.totalTrips);
    document.getElementById('stat-active-trips').textContent = fmtNum(stats.activeTrips);
    document.getElementById('stat-revenue').textContent = fmtNum(stats.totalRevenue);
    document.getElementById('stat-success').textContent = fmtNum(stats.successfulTransactions);
    document.getElementById('stat-failed').textContent = fmtNum(stats.failedTransactions);
    document.getElementById('stat-avg-rating').textContent = stats.averageRating ? stats.averageRating.toFixed(2) : '-';

    const tables = await apiFetch('/api/admin/tables');
    fillTable('table-trips', tables.trips.map(t => [
      t.id, t.driverName, t.licensePlate || '-', t.fromLocation || '-', t.toLocation || '-',
      t.status, fmtNum(t.totalCollected), t.ridersCount, fmtDate(t.startedAt), fmtDate(t.endedAt)
    ]));
    fillTable('table-transactions', tables.transactions.map(t => [
      t.id, t.riderName, t.driverName, fmtNum(t.amount), t.paymentMethod, t.inputType,
      t.status, t.seatNumber || '-', fmtDate(t.createdAt)
    ]));
    fillTable('table-drivers', tables.drivers.map(d => [
      d.id, d.fullName, d.phoneNumber, d.licensePlate || '-',
      d.ratingAvg ? d.ratingAvg.toFixed(2) : '-', d.ratingCount, d.tripsCount, fmtNum(d.totalCollected)
    ]));
    fillTable('table-feedback', tables.feedback.map(f => [
      f.id, f.riderName, f.driverName, f.rating, f.comment || '-', fmtDate(f.createdAt)
    ]));
    dashboardError.hidden = true;
  } catch (e) {
    if (e.message !== 'unauthorized') {
      dashboardError.textContent = 'حصل خطأ في تحميل البيانات: ' + e.message;
      dashboardError.hidden = false;
    }
  }
}

function fillTable(tableId, rows) {
  const tbody = document.querySelector('#' + tableId + ' tbody');
  tbody.innerHTML = '';
  for (const row of rows) {
    const tr = document.createElement('tr');
    for (const cell of row) {
      const td = document.createElement('td');
      td.textContent = cell === null || cell === undefined ? '-' : cell;
      tr.appendChild(td);
    }
    tbody.appendChild(tr);
  }
}

loginForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  loginError.hidden = true;
  try {
    const res = await fetch(API + '/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        phoneNumber: document.getElementById('phone').value.trim(),
        password: document.getElementById('password').value
      })
    });
    if (!res.ok) {
      const body = await res.json().catch(() => ({}));
      loginError.textContent = body.error || 'بيانات الدخول غير صحيحة';
      loginError.hidden = false;
      return;
    }
    const data = await res.json();
    if (data.userType !== 'ADMIN') {
      loginError.textContent = 'الحساب ده مش حساب إدارة';
      loginError.hidden = false;
      return;
    }
    localStorage.setItem(TOKEN_KEY, data.token);
    showDashboard();
    loadDashboard();
  } catch (err) {
    loginError.textContent = 'مش قادر يوصل للسيرفر';
    loginError.hidden = false;
  }
});

document.getElementById('logout-btn').addEventListener('click', () => {
  localStorage.removeItem(TOKEN_KEY);
  showLogin();
});

document.querySelectorAll('.tab-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    document.querySelectorAll('.tab-panel').forEach(p => p.hidden = true);
    document.getElementById('tab-' + btn.dataset.tab).hidden = false;
  });
});

if (localStorage.getItem(TOKEN_KEY)) {
  showDashboard();
  loadDashboard();
} else {
  showLogin();
}
