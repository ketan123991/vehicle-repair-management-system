const API = 'https://vehicle-repair-management-system-production.up.railway.app/api/v1';
let ACTIVE_TAB = 'login';
let pwdVisible = false;

const ROLE_MAP = {
  ROLE_CUSTOMER: { file: 'customer.html',           key: 'cT', label: 'Customer Dashboard' },
  ROLE_ADMIN:    { file: 'admin.html',              key: 'aT', label: 'Admin Panel' },
};

function showTab(tab) {
  ACTIVE_TAB = tab;
  document.querySelectorAll('.tab').forEach((t, i) => t.classList.toggle('on', tab === 'login' ? i === 0 : i === 1));
  document.getElementById('loginSection').style.display    = tab === 'login'    ? 'block' : 'none';
  document.getElementById('registerSection').style.display = tab === 'register' ? 'block' : 'none';
  document.getElementById('redirScreen').style.display = 'none';
}

function togglePwd() {
  pwdVisible = !pwdVisible;
  const inp = document.getElementById('rPass');
  inp.type = pwdVisible ? 'text' : 'password';
  document.getElementById('eyeBtn').textContent = pwdVisible ? '🙈' : '👁️';
}

async function callApi(path, body) {
  const response = await fetch(API + path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });

  const text = await response.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch (_) { /* non-JSON response */ }

  if (!response.ok || !data || data.success === false) {
    const msg = (data && (data.message || data.error)) || 'Request failed';
    throw new Error(msg);
  }
  return data;
}

async function doLogin() {
  const email = document.getElementById('lEmail').value.trim();
  const pass  = document.getElementById('lPass').value;
  if (!email) return toast('Enter your email', 'e');
  if (!pass)  return toast('Enter your password', 'e');

  const btn = document.getElementById('loginBtn');
  btn.innerHTML = '<span class="spinner"></span> Logging in...';
  btn.disabled = true;

  try {
    const res = await callApi('/auth/login', { email, password: pass });
    const { accessToken, role, fullName } = res.data;

    const mapped = ROLE_MAP[role];
    if (!mapped) throw new Error(`Unknown role returned: ${role}`);

    localStorage.setItem(mapped.key, accessToken);
    localStorage.setItem('lastRole', role);

    toast(`Welcome, ${fullName.split(' ')[0]}!`, 's');
    showRedir(fullName, mapped);
  } catch (e) {
    toast(e.message || 'Login failed', 'e');
    btn.textContent = 'Login';
    btn.disabled = false;
  }
}

async function doRegister() {
  const name    = document.getElementById('rName').value.trim();
  const email   = document.getElementById('rEmail').value.trim();
  const password = document.getElementById('rPass').value;
  const phone   = document.getElementById('rPhone').value.trim();
  const address = document.getElementById('rAddress').value.trim();

  if (!name)  return toast('Enter your name', 'e');
  if (!email) return toast('Enter your email', 'e');
  if (!password) return toast('Enter password', 'e');
  if (password.length < 8) return toast('Password must be at least 8 characters', 'e');
  if (!/[A-Z]/.test(password)) return toast('Password needs one uppercase letter', 'e');
  if (!/[a-z]/.test(password)) return toast('Password needs one lowercase letter', 'e');
  if (!/[0-9]/.test(password)) return toast('Password needs one number', 'e');
  if (!/^\d{10}$/.test(phone)) return toast('Phone must be 10 digits', 'e');

  const btn = document.getElementById('registerBtn');
  btn.disabled = true;
  btn.innerHTML = '<span class="spinner"></span> Registering...';

  try {
    const res = await callApi('/auth/register', {
      fullName: name, email, password, phone, address
    });

    const { accessToken, role, fullName } = res.data;
    const mapped = ROLE_MAP[role];
    if (!mapped) throw new Error(`Unknown role returned: ${role}`);

    localStorage.setItem(mapped.key, accessToken);
    localStorage.setItem('lastRole', role);

    toast('Registration successful', 's');
    showRedir(fullName, mapped);
  } catch (e) {
    toast(e.message || 'Registration failed', 'e');
  } finally {
    btn.disabled = false;
    btn.innerHTML = 'Register';
  }
}

function showRedir(name, mapped) {
  document.getElementById('loginSection').style.display    = 'none';
  document.getElementById('registerSection').style.display = 'none';
  document.querySelectorAll('.tabs,.auth-logo').forEach(el => el.style.display = 'none');

  const rs = document.getElementById('redirScreen');
  rs.style.display = 'block';
  document.getElementById('rdTitle').textContent = `Hey ${name.split(' ')[0]}!`;
  document.getElementById('rdDest').textContent  = mapped.label;
  setTimeout(() => { window.location.href = mapped.file; }, 1800);
}

function toast(msg, type = 'i') {
  const el = document.createElement('div');
  el.className = `toast ${type}`;
  el.innerHTML = `<span>${type === 's' ? '✅' : type === 'e' ? '❌' : 'ℹ️'}</span><span></span>`;
  el.querySelector('span:last-child').textContent = msg;
  document.getElementById('toastBox').appendChild(el);
  setTimeout(() => el.remove(), 4500);
}

function logout() {
  ['cT', 'aT', 'lastRole'].forEach(k => localStorage.removeItem(k));
}

// Auto-redirect if already logged in
window.addEventListener('load', () => {
  const role = localStorage.getItem('lastRole');
  const mapped = role && ROLE_MAP[role];
  if (mapped && localStorage.getItem(mapped.key)) {
    showRedir('You', mapped);
  }
});

// Enter key support
document.addEventListener('keydown', e => {
  if (e.key !== 'Enter') return;
  if (ACTIVE_TAB === 'login')    doLogin();
  if (ACTIVE_TAB === 'register') doRegister();
});