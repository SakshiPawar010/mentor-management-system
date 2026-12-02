const API_BASE = 'http://localhost:8090';

const SERVICE_URLS = {
  users:    'http://localhost:8081',
  students: 'http://localhost:8082',
  mentors:  'http://localhost:8084',
  sessions: 'http://localhost:8083',
  feedback: 'http://localhost:8085',
  ratings:  'http://localhost:8086',
  notes:    'http://localhost:8087',
  admin:    'http://localhost:8088',
  reports:  'http://localhost:8089',
  notifications: 'http://localhost:8091'
};

function getServiceUrl(path) {
  if (path.startsWith('/api/users'))         return SERVICE_URLS.users    + path;
  if (path.startsWith('/api/notifications')) return SERVICE_URLS.users    + path; // in-app notifs stored in user-service
  if (path.startsWith('/api/students'))      return SERVICE_URLS.students + path;
  if (path.startsWith('/api/mentors'))       return SERVICE_URLS.mentors  + path;
  if (path.startsWith('/api/sessions'))      return SERVICE_URLS.sessions + path;
  if (path.startsWith('/api/feedback'))      return SERVICE_URLS.feedback + path;
  if (path.startsWith('/api/ratings'))       return SERVICE_URLS.ratings  + path;
  if (path.startsWith('/api/notes'))         return SERVICE_URLS.notes    + path;
  if (path.startsWith('/api/session-notes')) return SERVICE_URLS.notes    + path;
  if (path.startsWith('/api/admin'))         return SERVICE_URLS.admin    + path;
  if (path.startsWith('/api/reports'))       return SERVICE_URLS.reports  + path;
  return API_BASE + path;
}

// Admin credentials are validated server-side via /api/users/login

// ===== SESSION HELPERS =====
function saveSession(data) {
  localStorage.setItem('mm_token',    data.token    || '');
  localStorage.setItem('mm_userId',   data.userId   || '');
  localStorage.setItem('mm_role',     data.role     || '');
  localStorage.setItem('mm_fullName', data.fullName || '');
  localStorage.setItem('mm_username', data.username || '');
}

function getSession() {
  return {
    token:    localStorage.getItem('mm_token'),
    userId:   localStorage.getItem('mm_userId'),
    role:     localStorage.getItem('mm_role'),
    fullName: localStorage.getItem('mm_fullName'),
    username: localStorage.getItem('mm_username')
  };
}

function clearSession() {
  ['mm_token','mm_userId','mm_role','mm_fullName','mm_username'].forEach(k => localStorage.removeItem(k));
}

function isLoggedIn()  { return !!localStorage.getItem('mm_token'); }

function requireAuth(expectedRole) {
  if (!isLoggedIn()) { window.location.href = 'index.html'; return; }
  const role = localStorage.getItem('mm_role');
  if (expectedRole && role !== expectedRole) window.location.href = 'index.html';
}

function logout() { clearSession(); window.location.href = 'index.html'; }

// ===== API HELPERS =====
async function apiCall(method, path, body = null, auth = true) {
  const headers = { 'Content-Type': 'application/json' };
  if (auth) {
    const token = localStorage.getItem('mm_token');
    if (token) headers['Authorization'] = `Bearer ${token}`;
  }
  const opts = { method, headers };
  if (body) opts.body = JSON.stringify(body);
  try {
    const res  = await fetch(getServiceUrl(path), opts);
    const text = await res.text();
    try { return { ok: res.ok, status: res.status, data: JSON.parse(text) }; }
    catch { return { ok: res.ok, status: res.status, data: text }; }
  } catch (e) {
    return { ok: false, status: 0, data: { message: e.message } };
  }
}

const api = {
  get:    (path, auth)       => apiCall('GET',    path, null, auth),
  post:   (path, body, auth) => apiCall('POST',   path, body, auth),
  put:    (path, body, auth) => apiCall('PUT',    path, body, auth),
  delete: (path, auth)       => apiCall('DELETE', path, null, auth),
};

// ===== ERROR MESSAGES =====
const ERROR_MESSAGES = {
  network:     '🌐 Cannot connect to server. Please check if all services are running.',
  auth:        '🔒 Your session has expired. Please sign in again.',
  forbidden:   '⛔ You do not have permission to perform this action.',
  notFound:    '🔍 The requested resource was not found.',
  server:      '⚙️ Server error. Please try again in a moment.',
  duplicate:   '⚠️ This record already exists.',
  validation:  '📝 Please check your input and try again.',
  default:     '❌ Something went wrong. Please try again.'
};

function getFriendlyError(res, fallback) {
  if (!res || res.status === 0)   return ERROR_MESSAGES.network;
  if (res.status === 401)         return ERROR_MESSAGES.auth;
  if (res.status === 403)         return ERROR_MESSAGES.forbidden;
  if (res.status === 404)         return ERROR_MESSAGES.notFound;
  if (res.status >= 500)         return ERROR_MESSAGES.server;
  const msg = res.data?.message || res.data || fallback || ERROR_MESSAGES.default;
  if (typeof msg === 'string') {
    if (msg.includes('already exists') || msg.includes('Duplicate')) return ERROR_MESSAGES.duplicate;
    if (msg.includes('not found') || msg.includes('Not Found'))       return '🔍 ' + msg;
    if (msg.includes('not available') || msg.includes('already booked')) return '⚠️ ' + msg;
    if (msg.includes('Invalid credentials'))  return '🔒 Invalid username or password. Please try again.';
    if (msg.includes('Username already'))     return '⚠️ This username is already taken. Please choose another.';
    return '❌ ' + msg;
  }
  return ERROR_MESSAGES.default;
}
function showToast(message, type = 'info', duration = 4000) {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    document.body.appendChild(container);
  }
  const icons = { success: '✅', error: '❌', info: '🔔', warning: '⚠️' };
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.style.cssText = 'transition:opacity 0.3s,transform 0.3s;cursor:pointer';
  toast.innerHTML = `<span style="margin-right:6px;font-size:1rem">${icons[type]||'🔔'}</span>${message}`;
  toast.onclick = () => toast.remove();
  container.appendChild(toast);
  setTimeout(() => { toast.style.opacity='0'; toast.style.transform='translateX(110%)'; setTimeout(()=>toast.remove(),300); }, duration);
}

// ===== UTILS =====
function getInitials(name) {
  if (!name) return '?';
  return name.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2);
}

function formatDate(dt) {
  if (!dt) return '—';
  return new Date(dt).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' });
}

function renderStars(rating) {
  const r = Math.round(rating || 0);
  return '★'.repeat(r) + '☆'.repeat(5 - r);
}

function statusBadge(status, startTime) {
  if (status === 'OPEN' && startTime && new Date(startTime) < new Date()) {
    return `<span class="badge badge-grey">EXPIRED</span>`;
  }
  const map = {
    OPEN:      'badge-green',
    CLOSED:    'badge-grey',
    COMPLETED: 'badge-grey',
    CANCELLED: 'badge-red',
    MISSED:    'badge-orange',
    // legacy
    AVAILABLE: 'badge-green', BOOKED: 'badge-blue',
    SCHEDULED: 'badge-blue'
  };
  return `<span class="badge ${map[status] || 'badge-grey'}">${status}</span>`;
}

// ===== TABS =====
function initTabs(containerSelector) {
  const container = document.querySelector(containerSelector);
  if (!container) return;
  container.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      container.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
      container.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
      btn.classList.add('active');
      const target = document.getElementById(btn.dataset.tab);
      if (target) target.classList.add('active');
    });
  });
}

// ===== MODAL =====
function openModal(id)  { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }
document.addEventListener('click', e => {
  if (e.target.classList.contains('modal-overlay')) e.target.classList.remove('open');
});

// ===== IN-APP NOTIFICATIONS =====
async function loadNotificationBell() {
  const s = getSession();
  if (!s.userId) return;
  const badge = document.getElementById('notif-badge');
  const list  = document.getElementById('notif-list');
  if (!badge || !list) return;

  const res = await api.get(`/api/notifications/user/${s.userId}`);
  if (!res.ok) return;

  const notifications = res.data.notifications || [];
  const unreadCount   = res.data.unreadCount   || 0;

  badge.textContent    = unreadCount > 9 ? '9+' : unreadCount;
  badge.style.display  = unreadCount > 0 ? 'flex' : 'none';

  if (!notifications.length) {
    list.innerHTML = '<div style="padding:24px;text-align:center;color:var(--text-muted);font-size:0.875rem">🔔 No notifications yet</div>';
    return;
  }

  list.innerHTML = notifications.slice(0, 15).map(n => `
    <div data-id="${n.id}" data-type="${n.type}" data-title="${(n.title||'').replace(/"/g,'&quot;')}" onclick="handleNotifClick(this)" style="padding:12px 16px;border-bottom:1px solid var(--border);cursor:pointer;background:${n.read ? 'white' : '#f0f7ff'}" onmouseover="this.style.background='var(--bg)'" onmouseout="this.style.background='${n.read ? 'white' : '#f0f7ff'}'">
      <div style="display:flex;align-items:center;gap:8px;margin-bottom:3px">
        <span>${notifIcon(n.type)}</span>
        <span style="font-weight:${n.read ? '500' : '700'};font-size:0.85rem;color:var(--text);flex:1">${n.title}</span>
        ${!n.read ? '<span style="width:7px;height:7px;background:var(--primary);border-radius:50%;flex-shrink:0"></span>' : ''}
      </div>
      <div style="font-size:0.78rem;color:var(--text-muted);margin-left:22px">${n.message}</div>
      <div style="font-size:0.72rem;color:#9aa0a6;margin-left:22px;margin-top:3px">${formatDate(n.createdAt)}</div>
    </div>`).join('');
}

function notifIcon(type) {
  return { SUCCESS: '✅', ERROR: '❌', WARNING: '⚠️', INFO: '🔔' }[type] || '🔔';
}

async function markNotifRead(id) {
  await api.put(`/api/notifications/${id}/read`);
  loadNotificationBell();
}

async function handleNotifClick(el) {
  const id    = el.dataset.id;
  const title = (el.dataset.title || '').toLowerCase();
  await api.put(`/api/notifications/${id}/read`);
  const wrapper = document.getElementById('notif-wrapper');
  if (wrapper) wrapper.classList.remove('open');
  loadNotificationBell();
  if (typeof showSection === 'function') {
    if (title.includes('booking') || title.includes('confirmed') ||
        title.includes('cancelled') || title.includes('missed') || title.includes('session')) {
      showSection('my-sessions', null);
    }
  }
}

async function markAllNotifsRead() {
  const s = getSession();
  await api.put(`/api/notifications/user/${s.userId}/read-all`);
  loadNotificationBell();
}

function toggleNotifDropdown(event) {
  if (event) event.stopPropagation();
  const wrapper = document.getElementById('notif-wrapper');
  if (!wrapper) return;
  wrapper.classList.toggle('open');
  if (wrapper.classList.contains('open')) loadNotificationBell();
}

// ===== PROFILE DROPDOWN =====
function initProfileDropdown() {
  const trigger  = document.getElementById('profile-trigger');
  const dropdown = document.getElementById('profile-dropdown');
  if (!trigger || !dropdown) return;
  trigger.addEventListener('click', e => {
    e.stopPropagation();
    dropdown.classList.toggle('open');
  });
  const wrapper = document.getElementById('notif-wrapper');
  if (wrapper) wrapper.addEventListener('click', e => e.stopPropagation());
  document.addEventListener('click', () => {
    if (dropdown) dropdown.classList.remove('open');
    if (wrapper)  wrapper.classList.remove('open');
  });
  dropdown.addEventListener('click', e => e.stopPropagation());
}

function openProfileModal() {
  const s       = getSession();
  const overlay = document.getElementById('profile-modal-overlay');
  if (!overlay) return;
  const set = (id, val) => { const el = document.getElementById(id); if (el) el.textContent = val; };
  set('pm-avatar',    getInitials(s.fullName));
  set('pm-name',      s.fullName);
  set('pm-username',  '@' + s.username);
  set('pm-info-name', s.fullName);
  set('pm-info-role', s.role);
  set('pm-info-user', '#' + s.userId);
  set('pm-info-email', 'Loading...');
  api.get(`/api/users/${s.userId}/email`).then(res => {
    set('pm-info-email', res.ok ? (res.data.email || '—') : '—');
  });
  overlay.classList.add('open');
  document.getElementById('profile-dropdown').classList.remove('open');
}

function closeProfileModal() {
  const overlay = document.getElementById('profile-modal-overlay');
  if (overlay) overlay.classList.remove('open');
}

document.addEventListener('click', e => {
  if (e.target.id === 'profile-modal-overlay') closeProfileModal();
});

// ===== MODAL =====
function openModal(id)  { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }
