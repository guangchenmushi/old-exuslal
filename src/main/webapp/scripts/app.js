/**
 * 学生管理系统 - 通用工具库
 * Common utilities shared across all pages.
 */

// ========== 上下文路径 ==========
const CTX = (() => {
  const p = window.location.pathname;
  const i = p.indexOf('/', 1);
  return i === -1 ? '' : p.substring(0, i);
})();

// ========== XSS 防护：HTML 转义 ==========
function escHtml(str) {
  if (str == null) return '';
  const map = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };
  return String(str).replace(/[&<>"']/g, ch => map[ch]);
}

// ========== Toast 提示 ==========
let toastTimer = null;
function showToast(title, msg, duration = 3000) {
  let t = document.getElementById('globalToast');
  if (!t) {
    t = document.createElement('div');
    t.id = 'globalToast';
    t.className = 'toast-global';
    t.innerHTML = '<div class="toast-card"><h3 id="globalToastTitle"></h3><p id="globalToastMsg"></p></div>';
    document.body.appendChild(t);
    // 点击任意处关闭
    t.addEventListener('click', () => { t.classList.remove('show'); });
  }
  t.querySelector('#globalToastTitle').textContent = title;
  t.querySelector('#globalToastMsg').textContent = msg;
  t.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.remove('show'), duration);
}

// ========== 加载覆盖层 ==========
function showLoading(msg = '加载中...') {
  let o = document.getElementById('globalLoading');
  if (!o) {
    o = document.createElement('div');
    o.id = 'globalLoading';
    o.className = 'loading-overlay';
    o.innerHTML = `<div class="loading-spinner"><div class="spinner"></div><p id="loadingText">${escHtml(msg)}</p></div>`;
    document.body.appendChild(o);
  } else {
    document.getElementById('loadingText').textContent = msg;
  }
  o.style.display = 'flex';
}
function hideLoading() {
  const o = document.getElementById('globalLoading');
  if (o) o.style.display = 'none';
}

// ========== 通用 fetch 包装 ==========
async function apiGet(url) {
  showLoading();
  try {
    const res = await fetch(CTX + url, { credentials: 'same-origin' });
    return await res.json();
  } catch (e) {
    showToast('网络错误', '请求失败，请检查网络连接');
    return null;
  } finally {
    hideLoading();
  }
}

async function apiPost(url, data) {
  showLoading();
  try {
    const body = data instanceof FormData ? data : new URLSearchParams(data);
    const res = await fetch(CTX + url, {
      method: 'POST',
      headers: data instanceof FormData ? {} : { 'Content-Type': 'application/x-www-form-urlencoded' },
      credentials: 'same-origin',
      body
    });
    return await res.json();
  } catch (e) {
    showToast('网络错误', '请求失败，请检查网络连接');
    return null;
  } finally {
    hideLoading();
  }
}

// ========== 密码强度检测 ==========
function checkPwdStrength(pwd) {
  let score = 0;
  if (!pwd) return { level: 0, text: '请输入密码', color: '#9ca3af' };
  if (pwd.length >= 6) score += 1;
  if (pwd.length >= 10) score += 1;
  if (/[a-z]/.test(pwd) && /[A-Z]/.test(pwd)) score += 1;
  if (/\d/.test(pwd)) score += 1;
  if (/[^a-zA-Z0-9]/.test(pwd)) score += 1;
  const levels = [
    { level: 0, text: '太短', color: '#ef4444' },
    { level: 1, text: '弱', color: '#ef4444' },
    { level: 2, text: '较弱', color: '#f59e0b' },
    { level: 3, text: '中等', color: '#3b82f6' },
    { level: 4, text: '强', color: '#22c55e' },
    { level: 5, text: '非常强', color: '#16a34a' }
  ];
  return levels[score];
}

// ========== 简单数学验证码 ==========
function generateCaptcha() {
  const a = Math.floor(Math.random() * 20) + 1;
  const b = Math.floor(Math.random() * 20) + 1;
  const ops = ['+', '×'];
  const op = ops[Math.floor(Math.random() * ops.length)];
  const result = op === '+' ? a + b : a * b;
  return { question: `${a} ${op} ${b} = ?`, answer: String(result) };
}

// ========== 设置随机背景 ==========
function setRandomBg() {
  const imgs = ['12.jpg', '14.jpg', '15.jpg', '16.jpg', '17.jpg', '18.jpg', '19.jpg', '20.jpg'];
  const picked = imgs[Math.floor(Math.random() * imgs.length)];
  document.body.style.backgroundImage = `url('${CTX}/img/${picked}')`;
}

// ========== 前端路由守卫 ==========
// 调用方式：routeGuard({ roles: ['admin','teacher'], redirect: '/login.jsp' })
function routeGuard(options) {
  const opts = options || {};
  const allowedRoles = opts.roles || [];
  const redirectUrl = opts.redirect || CTX + '/login.jsp';
  const denyUrl = opts.deny || CTX + '/index.jsp';

  fetch(CTX + '/checkLogin', { credentials: 'same-origin' })
    .then(r => r.json())
    .then(d => {
      if (!d.loggedIn) {
        window.location.href = redirectUrl;
        return;
      }
      const role = (d.role || '').toLowerCase();
      if (opts.roles && opts.roles.length > 0) {
        const allowed = opts.roles.map(r => r.toLowerCase());
        if (!allowed.includes(role)) {
          showToast('权限不足', '你没有访问此页面的权限');
          setTimeout(() => { window.location.href = denyUrl; }, 1500);
        }
      }
      // 如果定义了回调
      if (opts.callback) opts.callback(d);
    })
    .catch(() => {
      window.location.href = redirectUrl;
    });
}

// ========== 页面角色权限控制 ==========
// 用法：在导航链接上添加 data-role="admin" 等属性
function applyRoleVisibility(role) {
  const lower = (role || '').toLowerCase();
  document.querySelectorAll('[data-role]').forEach(el => {
    const roles = el.getAttribute('data-role').split(' ');
    const visible = roles.some(r => r.toLowerCase() === lower);
    el.style.display = visible ? '' : 'none';
  });
}
