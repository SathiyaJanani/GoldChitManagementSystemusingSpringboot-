// ============================================
// GOLD CHIT MANAGEMENT SYSTEM - API UTILITY
// ============================================



const API_BASE = 'http://localhost:8080/api';

// ===== API HELPER =====
const api = {
  async get(endpoint) {
    const res = await fetch(`${API_BASE}${endpoint}`);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
  },
  async post(endpoint, body) {
    const res = await fetch(`${API_BASE}${endpoint}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
    return data;
  },
  async put(endpoint, body) {
    const res = await fetch(`${API_BASE}${endpoint}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
    return data;
  },
  async delete(endpoint) {
    const res = await fetch(`${API_BASE}${endpoint}`, { method: 'DELETE' });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    return res.json();
  }
};

// ===== SESSION MANAGEMENT =====
const session = {
  set(user, role) {
    localStorage.setItem('goldchit_user', JSON.stringify(user));
    localStorage.setItem('goldchit_role', role);
  },
  getUser() {
    try { return JSON.parse(localStorage.getItem('goldchit_user')); }
    catch { return null; }
  },
  getRole() { return localStorage.getItem('goldchit_role'); },
  clear() {
    localStorage.removeItem('goldchit_user');
    localStorage.removeItem('goldchit_role');
  },
  isLoggedIn() { return !!localStorage.getItem('goldchit_role'); }
};

// ===== TOAST NOTIFICATIONS =====
const toast = {
  container: null,
  init() {
    if (!this.container) {
      this.container = document.createElement('div');
      this.container.className = 'toast-container';
      document.body.appendChild(this.container);
    }
  },
  show(title, message, type = 'info', duration = 3500) {
    this.init();
    const icons = { success: '✅', error: '❌', warning: '⚠️', info: '💡' };
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    el.innerHTML = `
      <div class="toast-icon">${icons[type] || icons.info}</div>
      <div>
        <div class="toast-title">${title}</div>
        <div class="toast-msg">${message}</div>
      </div>
    `;
    this.container.appendChild(el);
    setTimeout(() => {
      el.style.opacity = '0';
      el.style.transform = 'translateX(24px)';
      el.style.transition = 'all 0.3s ease';
      setTimeout(() => el.remove(), 300);
    }, duration);
  },
  success(msg) { this.show('Success', msg, 'success'); },
  error(msg) { this.show('Error', msg, 'error'); },
  info(msg) { this.show('Info', msg, 'info'); },
  warning(msg) { this.show('Warning', msg, 'warning'); }
};

// ===== MODAL MANAGER =====
const modal = {
  show(id) {
    const el = document.getElementById(id);
    if (el) { el.style.display = 'flex'; el.classList.add('active'); }
  },
  hide(id) {
    const el = document.getElementById(id);
    if (el) { el.style.display = 'none'; el.classList.remove('active'); }
  },
  hideAll() {
    document.querySelectorAll('.modal-overlay').forEach(m => {
      m.style.display = 'none';
      m.classList.remove('active');
    });
  }
};

// ===== FORMATTERS =====
const fmt = {
  currency(val) {
    if (val === null || val === undefined) return '₹0.00';
    return '₹' + parseFloat(val).toLocaleString('en-IN', { minimumFractionDigits: 2 });
  },
  date(str) {
    if (!str) return '-';
    return str;
  },
  number(val) {
    if (!val) return '0';
    return parseFloat(val).toLocaleString('en-IN');
  },
  goldWeight(val) {
    if (!val) return '0.0000g';
    return parseFloat(val).toFixed(4) + 'g';
  },
  creditRating(score) {
    if (score >= 800) return { stars: '⭐⭐⭐⭐⭐', label: 'Excellent', color: '#4CAF8A' };
    if (score >= 700) return { stars: '⭐⭐⭐⭐', label: 'Very Good', color: '#C9A84C' };
    if (score >= 600) return { stars: '⭐⭐⭐', label: 'Good', color: '#C9A84C' };
    if (score >= 500) return { stars: '⭐⭐', label: 'Fair', color: '#E07070' };
    return { stars: '⭐', label: 'Poor', color: '#C94C4C' };
  }
};

// ===== GOLD CALCULATOR =====
function calculateGold(totalPaid, goldRate, makingCharge, meltingLoss) {
  const grossGold = totalPaid / goldRate;
  const makingDeduction = (grossGold * makingCharge) / 100;
  const meltingDeduction = (grossGold * meltingLoss) / 100;
  const finalGold = grossGold - makingDeduction - meltingDeduction;
  return { grossGold, makingDeduction, meltingDeduction, finalGold };
}

// ===== TABLE SEARCH =====
function filterTable(tableId, searchTerm) {
  const rows = document.querySelectorAll(`#${tableId} tbody tr`);
  const term = searchTerm.toLowerCase();
  rows.forEach(row => {
    const text = row.textContent.toLowerCase();
    row.style.display = text.includes(term) ? '' : 'none';
  });
}

// ===== DATE HELPER =====
function todayStr() {
  const d = new Date();
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const yyyy = d.getFullYear();
  return `${dd}-${mm}-${yyyy}`;
}

// ===== CREDIT POINTS CALCULATION =====
function getCreditPoints(paymentDate) {
  try {
    const parts = paymentDate.split('-');
    const day = parseInt(parts[0]);
    if (day <= 5) return { points: 50, label: '🏆 +50 pts (Excellent!)', color: '#4CAF8A' };
    if (day <= 10) return { points: 25, label: '🌟 +25 pts (Very Good!)', color: '#4CAF8A' };
    if (day <= 15) return { points: 10, label: '✅ +10 pts (Good)', color: '#C9A84C' };
    if (day <= 20) return { points: 5, label: '⚠️ +5 pts (Late)', color: '#C9A84C' };
    if (day <= 25) return { points: 0, label: '⚠️ 0 pts (Very Late)', color: '#E07070' };
    return { points: -10, label: '❌ -10 pts (Too Late)', color: '#C94C4C' };
  } catch { return { points: 0, label: '', color: '' }; }
}

// ===== PAGE LOADER =====
function showLoading(containerId, msg = 'Loading...') {
  const el = document.getElementById(containerId);
  if (el) el.innerHTML = `
    <div class="loading">
      <div class="spinner"></div>
      <div class="loading-text">${msg}</div>
    </div>`;
}

function showEmpty(containerId, icon, title, msg) {
  const el = document.getElementById(containerId);
  if (el) el.innerHTML = `
    <div class="empty-state">
      <div class="empty-icon">${icon}</div>
      <h3>${title}</h3>
      <p>${msg}</p>
    </div>`;
}

// ===== CONFIRM DIALOG =====
function confirmAction(message) {
  return confirm(message);
}

// ===== NAVIGATION =====
function navigate(page) {
  window.location.href = page;
}

// Close modal on overlay click
document.addEventListener('click', (e) => {
  if (e.target.classList.contains('modal-overlay')) {
    modal.hideAll();
  }
});

// Escape key closes modals
document.addEventListener('keydown', (e) => {
  if (e.key === 'Escape') modal.hideAll();
});


// ===== CHECK BACKEND STATUS =====
async function checkBackendStatus() {
  try {
    await api.get('/health');
    return true;
  } catch {
    return false;
  }
}


// ===== THEME TOGGLE - Works on all pages =====
(function initTheme() {
  const saved = localStorage.getItem('gc_theme') || 'dark';
  document.documentElement.setAttribute('data-theme', saved);
})();

function toggleTheme() {
  const current = document.documentElement.getAttribute('data-theme') || 'dark';
  const next = current === 'dark' ? 'light' : 'dark';
  document.documentElement.setAttribute('data-theme', next);
  localStorage.setItem('gc_theme', next);
  updateThemeButtons();
}

function updateThemeButtons() {
  const theme = document.documentElement.getAttribute('data-theme') || 'dark';
  document.querySelectorAll('.theme-icon-sun').forEach(el => {
    el.textContent = theme === 'dark' ? '☀️' : '🌙';
  });
  document.querySelectorAll('.theme-label-text').forEach(el => {
    el.textContent = theme === 'dark' ? 'Light' : 'Dark';
  });
}

document.addEventListener('DOMContentLoaded', updateThemeButtons);