const B = 'https://vehicle-repair-management-system-production.up.railway.app/api/v1';
let T = localStorage.getItem('cT'), ME = null, ABK = [], STAR = 0, SID = null, SD = {};

async function init() {
  try {
    const r = await api('/customer/profile');
    ME = r.data;
    g('sbAv').textContent = ME.fullName[0].toUpperCase();
    g('sbN').textContent = ME.fullName;
    g('sbE').textContent = ME.email;
    loadDash();
    loadNC();
  } catch (e) {
    location.href = '../frontend/login.html';
  }
}
if (T) init(); else location.href = '../frontend/login.html';

function logout() {
  localStorage.removeItem('cT');
  location.href = '../frontend/login.html';
}

async function api(p, m = 'GET', b = null, a = true) {
  const h = { 'Content-Type': 'application/json' };
  if (a && T) h['Authorization'] = 'Bearer ' + T;
  const r = await fetch(B + p, { method: m, headers: h, body: b ? JSON.stringify(b) : null });
  const d = await r.json();
  if (!r.ok || !d.success) throw new Error(d.error || d.message || 'Failed');
  return d;
}

const TITLES = {
  dashboard: 'Dashboard',
  vehicles: 'My Vehicles',
  booking: 'Book a Service',
  bookings: 'My Bookings',
  tracking: 'Live Tracking',
  history: 'Service History',
  payments: 'Payments',
  feedback: 'Feedback & Ratings',
  complaints: 'Complaints',
  notifs: 'Notifications',
  profile: 'Profile'
};

function go(pg) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('on'));
  document.querySelectorAll('.nl').forEach(n => n.classList.remove('on'));
  g('page-' + pg).classList.add('on');
  document.querySelectorAll('.nl').forEach(n => {
    if (n.textContent.trim().toLowerCase().startsWith(TITLES[pg]?.split(' ')[0]?.toLowerCase() || pg)) n.classList.add('on');
  });
  g('ptitle').textContent = TITLES[pg] || pg;
  ({
    dashboard: loadDash,
    vehicles: loadVehs,
    booking: loadBkPage,
    bookings: loadBks,
    tracking: loadTrack,
    history: loadHist,
    payments: loadPays,
    feedback: loadFBPg,
    complaints: loadCmps,
    notifs: loadNotifs,
    profile: loadProf
  })[pg]?.();
}

async function loadDash() {
  try {
    const [vr, br, nr] = await Promise.all([
      api('/customer/vehicles'),
      api('/customer/bookings?page=0&size=100'),
      api('/customer/notifications/unread-count')
    ]);
    const vs = vr.data?.content || vr.data || [], bks = br.data?.content || br.data || [];
    ABK = bks;
    g('dV').textContent = vs.length;
    g('dA').textContent = bks.filter(b => ['PENDING', 'CONFIRMED', 'IN_PROGRESS'].includes(b.status)).length;
    g('dC').textContent = bks.filter(b => b.status === 'COMPLETED').length;
    g('dN').textContent = nr.data ?? 0;
    const rec = bks.slice(0, 5);
    g('dRec').innerHTML = rec.length ? rec.map(b => `<div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border)"><div><div style="font-size:13px;font-weight:600">${b.bookingNumber}</div><div style="font-size:11px;color:var(--sub)">${b.serviceName} · ${b.bookingDate}</div></div>${bdg(b.status)}</div>`).join('') : '<div class="emp"><div class="eico">📋</div><h3>No bookings yet</h3></div>';
  } catch (e) {
    toast('Failed to load', 'e');
  }
}

/* VEHICLES */
async function loadVehs() {
  try {
    const r = await api('/customer/vehicles');
    renderVehs(r.data?.content || r.data || []);
  } catch (e) {
    toast('Failed', 'e');
  }
}

function renderVehs(vs) {
  const ico = { CAR: '🚗', BIKE: '🏍️', SCOOTER: '🛵', SUV: '🚙', TRUCK: '🚛' };
  g('vGrid').innerHTML = vs.length ? vs.map(v => `<div class="vc"><div class="vc-ico">${ico[v.vehicleType] || '🚗'}</div><div class="vc-name">${v.make} ${v.model} (${v.year})</div><div class="vc-reg">${v.registrationNumber}</div><div class="vc-meta">🎨 ${v.color || '–'} ⛽ ${v.fuelType || '–'}</div><div class="vc-meta">📐 ${v.vehicleType} 🛣 ${(v.currentMileage || 0).toLocaleString()} km</div><div class="vc-acts"><button class="btn btn-o btn-sm" onclick='editV(${JSON.stringify(v).replace(/"/g, "&quot;")})'>Edit</button><button class="btn btn-d btn-sm" onclick="delV(${v.id})">Delete</button></div></div>`).join('') : '<div class="emp"><div class="eico">🚗</div><h3>No vehicles yet</h3><p>Add your car or bike</p></div>';
}

function openVM() {
  g('vMT').textContent = 'Add Vehicle';
  g('vId').value = '';
  ['vMk', 'vMo', 'vYr', 'vRg', 'vCo', 'vMi'].forEach(i => g(i).value = '');
  oOv('vOv');
}

function editV(v) {
  g('vMT').textContent = 'Edit Vehicle';
  g('vId').value = v.id;
  g('vMk').value = v.make;
  g('vMo').value = v.model;
  g('vYr').value = v.year;
  g('vRg').value = v.registrationNumber;
  g('vCo').value = v.color || '';
  g('vFu').value = v.fuelType || 'Petrol';
  g('vMi').value = v.currentMileage || '';
  g('vTy').value = v.vehicleType;
  oOv('vOv');
}

async function saveVeh() {
  const id = v('vId'), body = {
    make: v('vMk'),
    model: v('vMo'),
    year: +v('vYr'),
    registrationNumber: v('vRg'),
    vehicleType: v('vTy'),
    color: v('vCo'),
    fuelType: v('vFu'),
    currentMileage: +v('vMi') || 0
  };
  try {
    id ? await api('/customer/vehicles/' + id, 'PUT', body) : await api('/customer/vehicles', 'POST', body);
    toast(id ? 'Vehicle updated!' : 'Vehicle added!', 's');
    cOv('vOv');
    loadVehs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function delV(id) {
  if (!confirm('Remove this vehicle?')) return;
  try {
    await api('/customer/vehicles/' + id, 'DELETE');
    toast('Removed', 's');
    loadVehs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* BOOK SERVICE */
async function loadBkPage() {
  try {
    const r = await api('/customer/vehicles');
    const vs = r.data?.content || r.data || [];
    g('bkV').innerHTML = '<option value="">-- Choose a vehicle --</option>' + vs.map(v => `<option value="${v.id}" data-type="${v.vehicleType}">${v.make} ${v.model} (${v.registrationNumber})</option>`).join('');
    const tom = new Date();
    tom.setDate(tom.getDate() + 1);
    g('bkD').min = tom.toISOString().split('T')[0];
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function loadSvcs() {
  const sel = g('bkV'), opt = sel.options[sel.selectedIndex];
  SID = null;
  SD = {};
  updSum();
  if (!sel.value) {
    g('svcG').innerHTML = '<p style="color:var(--sub);font-size:13px">Select a vehicle first</p>';
    return;
  }
  try {
    const vt = opt?.dataset?.type, r = await api('/customer/bookings/estimate' + (vt ? '?vehicleType=' + vt : ''));
    const ss = r.data || [];
    g('svcG').innerHTML = ss.length ? ss.map(s => `<div class="sc" id="sc-${s.id}" onclick='pickS(${s.id},${JSON.stringify(s).replace(/"/g, "&quot;")})'><div class="sc-price">₹${(s.estimatedCost || 0).toLocaleString()}</div><div class="sc-name">${s.name}</div><div class="sc-dur">⏱ ~${s.estimatedDurationMinutes} min</div>${s.averageRating ? `<div style="font-size:10px;color:#f59e0b;margin-top:3px">⭐ ${s.averageRating.toFixed(1)}</div>` : ''}</div>`).join('') : '<p style="color:var(--sub);font-size:13px">No services available</p>';
  } catch (e) {
    toast('Failed to load services', 'e');
  }
}

function pickS(id, data) {
  SID = id;
  SD = data;
  document.querySelectorAll('.sc').forEach(c => c.classList.remove('sel'));
  g('sc-' + id)?.classList.add('sel');
  updSum();
}

function updSum() {
  const vSel = g('bkV');
  if (vSel.value && SID) {
    g('sumBox').innerHTML = `<div class="sum-row"><span class="lbl">Vehicle</span><span class="val">${vSel.options[vSel.selectedIndex]?.text}</span></div><div class="sum-row"><span class="lbl">Service</span><span class="val">${SD.name}</span></div><div class="sum-row"><span class="lbl">Duration</span><span class="val">~${SD.estimatedDurationMinutes} min</span></div><div class="sum-row"><span class="lbl">Est. Cost</span><span class="val" style="color:var(--blue)">₹${(SD.estimatedCost || 0).toLocaleString()}</span></div>`;
  } else {
    g('sumBox').innerHTML = '<p style="color:var(--muted);font-size:12px;text-align:center;padding:14px 0">Select vehicle and service to see summary</p>';
  }
}

async function confirmBk() {
  if (!v('bkV'))    return toast('Please select a vehicle', 'e');
  if (!SID)         return toast('Please select a service', 'e');
  if (!v('bkD'))    return toast('Please pick a date', 'e');
  if (!v('bkT'))    return toast('Please pick a time', 'e');
  if (!v('bkAddr')) return toast('Please enter pickup address', 'e');
  try {
    await api('/customer/bookings', 'POST', {
      vehicleId: +v('bkV'),
      serviceTypeId: SID,
      bookingDate: v('bkD'),
      bookingTime: v('bkT') + ':00',
      pickupAddress: v('bkAddr'),
      customerNotes: v('bkNt')
    });
    toast('Booking confirmed! 🎉', 's');
    go('bookings');
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* MY BOOKINGS */
async function loadBks() {
  try {
    const r = await api('/customer/bookings?page=0&size=100');
    ABK = r.data?.content || r.data || [];
    popDrops();
    renderBkT(ABK);
  } catch (e) {
    toast('Failed', 'e');
  }
}

function popDrops() {
  g('trkSel').innerHTML = '<option value="">-- Select --</option>' + ABK.filter(b => !['CANCELLED', 'COMPLETED'].includes(b.status)).map(b => `<option value='${JSON.stringify(b).replace(/'/g, "&#39;")}'>${b.bookingNumber} – ${b.serviceName}</option>`).join('');
  g('cBk').innerHTML = '<option value="">-- None --</option>' + ABK.map(b => `<option value="${b.id}">${b.bookingNumber}</option>`).join('');
  g('fbBk').innerHTML = '<option value="">-- Select --</option>' + ABK.filter(b => b.status === 'COMPLETED').map(b => `<option value="${b.id}">${b.bookingNumber} – ${b.serviceName}</option>`).join('');
}

function filterBk() {
  const f = v('bkF');
  renderBkT(f ? ABK.filter(b => b.status === f) : ABK);
}

function renderBkT(bks) {
  g('bkTbl').innerHTML = bks.length ? bks.map(b => `<tr>
    <td>${b.bookingNumber}<span class="ts">${b.createdAt?.split('T')[0] || ''}</span></td>
    <td>${b.serviceName}</td>
    <td>${b.vehicleMake} ${b.vehicleModel}<span class="ts">${b.registrationNumber}</span></td>
    <td>${b.bookingDate}<span class="ts">${b.bookingTime || ''}</span></td>
    <td>${b.mechanicName || '<span style="color:var(--muted)">Not assigned</span>'}</td>
    <td>${bdg(b.status)}</td>
    <td style="font-weight:700">₹${(b.finalCost || b.estimatedCost || 0).toLocaleString()}</td>
    <td style="font-weight:700">₹${(b.finalCost || b.estimatedCost || 0).toLocaleString()}</td>
    <td><div class="tda">
      ${['PENDING', 'CONFIRMED'].includes(b.status) ? `<button class="btn btn-d btn-sm" onclick="cancelBk(${b.id})">Cancel</button>` : ''}
      ${b.status === 'COMPLETED' && !b.payment ? `<button class="btn btn-g btn-sm" onclick="openPay(${b.id},'${b.bookingNumber}',${b.finalCost || b.estimatedCost || 0})">Pay</button>` : ''}
      ${b.status === 'COMPLETED' ? `<button class="btn btn-o btn-sm" onclick="dlInv(${b.id})">📄</button>` : ''}
    </div></td>
  </tr>`).join('') : '<tr><td colspan="8" style="text-align:center;padding:40px;color:var(--muted)">No bookings found</td></tr>';
}

async function cancelBk(id) {
  if (!confirm('Cancel this booking?')) return;
  try {
    await api(`/customer/bookings/${id}/cancel`, 'PATCH');
    toast('Cancelled', 's');
    loadBks();
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* TRACKING */
async function loadTrack() {
  if (!ABK.length) await loadBks();
}

function renderTrack() {
  const sel = g('trkSel');
  if (!sel.value) {
    g('trkPanel').style.display = 'none';
    return;
  }
  const b = JSON.parse(sel.value);
  g('trkPanel').style.display = 'block';
  const steps = [
    { l: 'Booking Received', ico: '📋', d: 'Your booking has been placed' },
    { l: 'Confirmed', ico: '✅', d: 'Admin confirmed your booking' },
    { l: 'In Progress', ico: '🔧', d: 'Mechanic is working on your vehicle' },
    { l: 'Completed', ico: '🎉', d: 'Your vehicle is ready' }
  ];
  const ord = ['PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED'], cur = ord.indexOf(b.status);
  g('trkSteps').innerHTML = steps.map((s, i) => {
    const done = i < cur, active = i === cur;
    return `<div class="ts2"><div class="tsl"><div class="tdot ${done ? 'done' : active ? 'active' : 'wait'}">${done ? '✓' : s.ico}</div>${i < 3 ? `<div class="tline ${done ? 'done' : 'wait'}"></div>` : ''}</div><div class="ti"><h4 style="color:${done ? 'var(--green)' : active ? 'var(--blue)' : 'var(--muted)'}">${s.l}</h4><p>${s.d}</p>${active && b.mechanicName ? `<p style="color:var(--blue);font-weight:600;margin-top:3px">👨‍🔧 ${b.mechanicName}</p>` : ''}</div></div>`;
  }).join('');
  g('trkInfo').innerHTML = `<div class="sum"><div class="sum-row"><span class="lbl">Booking #</span><span class="val">${b.bookingNumber}</span></div><div class="sum-row"><span class="lbl">Service</span><span class="val">${b.serviceName}</span></div><div class="sum-row"><span class="lbl">Vehicle</span><span class="val">${b.vehicleMake} ${b.vehicleModel}</span></div><div class="sum-row"><span class="lbl">Mechanic</span><span class="val">${b.mechanicName || 'Not yet assigned'}</span></div><div class="sum-row"><span class="lbl">Est. Cost</span><span class="val" style="color:var(--blue)">₹${(b.estimatedCost || 0).toLocaleString()}</span></div></div>${b.status === 'COMPLETED' && !b.payment ? `<button class="btn btn-g" style="width:100%;margin-top:12px" onclick="openPay(${b.id},'${b.bookingNumber}',${b.finalCost || b.estimatedCost || 0})">💳 Pay Now</button>` : ''}`;
}

/* HISTORY */
async function loadHist() {
  try {
    const r = await api('/customer/bookings/history?page=0&size=100');
    const hs = r.data?.content || r.data || [];
    g('hisTbl').innerHTML = hs.length ? hs.map(b => `<tr><td>${b.bookingNumber}</td><td>${b.serviceName}</td><td>${b.vehicleMake} ${b.vehicleModel}</td><td>${b.serviceCompletedAt?.split('T')[0] || b.bookingDate}</td><td>${b.mechanicName || '–'}</td><td style="color:var(--green);font-weight:700">₹${(b.finalCost || b.estimatedCost || 0).toLocaleString()}</td><td><button class="btn btn-o btn-sm" onclick="dlInv(${b.id})">📄 Invoice</button></td><td><button class="btn btn-p btn-sm" onclick="go('feedback')">⭐ Rate</button></td></tr>`).join('') : '<tr><td colspan="8" style="text-align:center;padding:40px;color:var(--muted)">No completed services yet</td></tr>';
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function dlInv(id) {
  try {
    const r = await fetch(`${B}/customer/invoices/${id}/download`, { headers: { Authorization: 'Bearer ' + T } });
    if (!r.ok) {
      toast('Not ready yet', 'e');
      return;
    }
    const blob = await r.blob(), url = URL.createObjectURL(blob), a = document.createElement('a');
    a.href = url;
    a.download = `invoice-${id}.pdf`;
    a.click();
    URL.revokeObjectURL(url);
    toast('Downloaded!', 's');
  } catch (e) {
    toast('Failed', 'e');
  }
}

/* PAYMENTS */
async function loadPays() {
  try {
    const r = await api('/customer/payments');
    const ps = r.data || [];
    g('payTbl').innerHTML = ps.length ? ps.map(p => `<tr><td style="font-family:monospace;font-size:11px">${p.transactionId}</td><td>${p.bookingNumber}</td><td style="color:var(--green);font-weight:700">₹${p.amount?.toLocaleString()}</td><td>${p.paymentMethod || '–'}</td><td>${bdg(p.status)}</td><td>${p.paidAt?.split('T')[0] || p.createdAt?.split('T')[0]}</td></tr>`).join('') : '<tr><td colspan="6" style="text-align:center;padding:40px;color:var(--muted)">No payments yet</td></tr>';
  } catch (e) {
    toast('Failed', 'e');
  }
}

function openPay(id, num, amt) {
  g('pyId').value = id;
  g('pyNum').textContent = num;
  g('pyAmt').textContent = '₹' + Number(amt).toLocaleString();
  oOv('payOv');
}

async function doPay() {
  try {
    await api('/customer/payments', 'POST', { bookingId: +v('pyId'), paymentMethod: v('pyM'), paymentGatewayRef: v('pyR') });
    toast('Payment successful! 🎉', 's');
    cOv('payOv');
    loadBks();
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* FEEDBACK */
async function loadFBPg() {
  if (!ABK.length) await loadBks();
  try {
    const r = await api('/customer/feedback');
    const fs = r.data?.content || r.data || [];
    g('myFBs').innerHTML = fs.length ? fs.map(f => `<div style="padding:11px 0;border-bottom:1px solid var(--border)"><div style="display:flex;justify-content:space-between;margin-bottom:3px"><span style="font-size:13px;font-weight:600">${f.bookingNumber || f.serviceName}</span><span style="color:var(--orange)">${'★'.repeat(f.rating)}</span></div><div style="font-size:12px;color:var(--sub)">${f.review || 'No review'}</div></div>`).join('') : '<div class="emp"><div class="eico">⭐</div><h3>No reviews yet</h3></div>';
  } catch (e) {}
}

function rate(n) {
  STAR = n;
  document.querySelectorAll('.star').forEach((s, i) => s.classList.toggle('lit', i < n));
}

async function submitFB() {
  if (!v('fbBk')) return toast('Select a booking', 'e');
  if (!STAR) return toast('Please give a rating', 'e');
  try {
    await api('/customer/feedback', 'POST', { bookingId: +v('fbBk'), rating: STAR, review: v('fbRev') });
    toast('Feedback submitted! ⭐', 's');
    STAR = 0;
    document.querySelectorAll('.star').forEach(s => s.classList.remove('lit'));
    g('fbRev').value = '';
    loadFBPg();
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* COMPLAINTS */
async function loadCmps() {
  if (!ABK.length) await loadBks();
  try {
    const r = await api('/customer/complaints');
    const cs = r.data || [];
    g('myCmps').innerHTML = cs.length ? cs.map(c => `<div style="background:#f8fafc;border:1px solid var(--border);border-radius:10px;padding:13px;margin-bottom:9px"><div style="display:flex;justify-content:space-between;margin-bottom:6px"><span style="font-size:13px;font-weight:700">${c.subject}</span>${bdg(c.status)}</div><div style="font-size:12px;color:var(--sub);margin-bottom:5px">${c.description}</div>${c.adminResponse ? `<div style="padding:8px;background:var(--gDim);border-radius:7px;font-size:12px;color:var(--green);font-weight:600">💬 Admin: ${c.adminResponse}</div>` : ''}</div>`).join('') : '<div class="emp"><div class="eico">📢</div><h3>No complaints</h3></div>';
  } catch (e) {}
}

async function submitCmp() {
  if (!v('cSub') || !v('cDesc')) return toast('Fill all fields', 'e');
  try {
    await api('/customer/complaints', 'POST', { bookingId: v('cBk') ? +v('cBk') : null, subject: v('cSub'), description: v('cDesc') });
    toast('Submitted', 's');
    g('cSub').value = '';
    g('cDesc').value = '';
    loadCmps();
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* NOTIFICATIONS */
async function loadNC() {
  try {
    const r = await api('/customer/notifications/unread-count');
    const n = r.data ?? 0;
    g('nb').style.display = n > 0 ? 'block' : 'none';
    g('nb').textContent = n;
  } catch (e) {}
}

async function loadNotifs() {
  try {
    const r = await api('/customer/notifications?page=0&size=30');
    const ns = r.data?.content || r.data || [];
    g('notifList').innerHTML = ns.length ? ns.map(n => `<div class="ni2" onclick="markR(${n.id})"><div class="ndot ${n.isRead ? 'r' : 'u'}"></div><div><h5>${n.title}</h5><p>${n.message}</p><time>${n.createdAt?.split('T')[0]}</time></div></div>`).join('') : '<div class="emp"><div class="eico">🔔</div><h3>No notifications</h3></div>';
    loadNC();
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function markR(id) {
  try {
    await api(`/customer/notifications/${id}/read`, 'PATCH');
    loadNotifs();
  } catch (e) {}
}

async function markAll() {
  try {
    await api('/customer/notifications/read-all', 'PATCH');
    toast('All read', 's');
    loadNotifs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* PROFILE */
async function loadProf() {
  try {
    const r = await api('/customer/profile');
    const u = r.data;
    g('pN').value = u.fullName;
    g('pE').value = u.email;
    g('pPh').value = u.phone || '';
    g('pA').value = u.address || '';
  } catch (e) {}
}

async function saveProf() {
  try {
    await api('/customer/profile', 'PUT', { fullName: v('pN'), phone: v('pPh'), address: v('pA') });
    toast('Saved!', 's');
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function chPass() {
  if (v('pNw') !== v('pCn')) return toast('Passwords do not match', 'e');
  try {
    await api('/customer/profile/password', 'PUT', { currentPassword: v('pC'), newPassword: v('pNw'), confirmPassword: v('pCn') });
    toast('Updated!', 's');
    ['pC', 'pNw', 'pCn'].forEach(i => g(i).value = '');
  } catch (e) {
    toast(e.message, 'e');
  }
}

/* HELPERS */
function bdg(s) {
  const m = { PENDING: 'b-or', CONFIRMED: 'b-bl', IN_PROGRESS: 'b-pu', COMPLETED: 'b-gr', CANCELLED: 'b-rd', PAID: 'b-gr', FAILED: 'b-rd', OPEN: 'b-or', IN_REVIEW: 'b-cy', RESOLVED: 'b-gr', CLOSED: 'b-gy' };
  return `<span class="bdg ${m[s] || 'b-gy'}">${s?.replace(/_/g, ' ')}</span>`;
}

function toast(msg, type = 'i') {
  const el = document.createElement('div');
  el.className = `toast ${type}`;
  el.innerHTML = `<span>${type === 's' ? '✅' : type === 'e' ? '❌' : 'ℹ️'}</span>${msg}`;
  g('tc').appendChild(el);
  setTimeout(() => el.remove(), 4000);
}

function g(i) {
  return document.getElementById(i);
}

function v(i) {
  return g(i)?.value || '';
}

function oOv(i) {
  g(i).classList.add('open');
}

function cOv(i) {
  g(i).classList.remove('open');
}

document.querySelectorAll('.ov').forEach(o => o.addEventListener('click', e => {
  if (e.target === o) o.classList.remove('open');
}));