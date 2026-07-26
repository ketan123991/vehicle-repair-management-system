
const B = 'https://vehicle-repair-management-system-production.up.railway.app/api/v1';

let T = localStorage.getItem('aT');
let ME = null;
let CUR = 'dashboard';
let ALLBK = [];
let ALLUSERS = [];
let ALLVEHS = [];

async function init() {
  try {
    const r = await api('/customer/profile');
    ME = r.data;
    if (ME.role !== 'ROLE_ADMIN') {
      alert('Not an admin account!');
      location.href = '../index.html';
      return;
    }
    g('sbAv').textContent = ME.fullName[0].toUpperCase();
    g('sbN').textContent = ME.fullName;
    g('sbE').textContent = ME.email;
    go('dashboard');
  } catch (e) {
    location.href = '../index.html';
  }
}

if (T) {
  init();
} else {
  location.href = '../frontend/login.html';
}

function logout() {
  localStorage.removeItem('aT');
  location.href = '../frontend/login.html';
}

async function api(p, m = 'GET', b = null, a = true) {
  const h = { 'Content-Type': 'application/json' };
  if (a && T) h['Authorization'] = 'Bearer ' + T;

  const r = await fetch(B + p, {
    method: m,
    headers: h,
    body: b ? JSON.stringify(b) : null
  });

  const d = await r.json();
  if (!r.ok || !d.success) throw new Error(d.error || d.message || 'Failed');
  return d;
}

const TITLES = {
  dashboard: 'Dashboard',
  reports: 'Reports & Revenue',
  bookings: 'Booking Management',
  mechanics: 'Mechanic Management',
  customers: 'Customer Management',
  vehicles: 'Vehicle Registry',
  services: 'Service Types',
  complaints: 'Complaint Handling',
  feedback: 'Customer Feedback',
  notifications: 'Notifications'
};

function go(pg) {
  CUR = pg;

  document.querySelectorAll('.page').forEach(p => p.classList.remove('on'));
  document.querySelectorAll('.nl').forEach(n => n.classList.remove('on'));

  g('page-' + pg).classList.add('on');

  document.querySelectorAll('.nl').forEach(n => {
    if (n.textContent.trim().toLowerCase().startsWith(
      TITLES[pg]?.split(' ')[0]?.toLowerCase() || pg
    )) {
      n.classList.add('on');
    }
  });

  g('ptitle').textContent = TITLES[pg] || pg;

  const pageLoaders = {
    dashboard: loadDash,
    reports: loadReports,
    bookings: loadBks,
    mechanics: loadMechs,
    customers: loadUsers,
    vehicles: loadVehs,
    services: loadSvcs,
    complaints: loadCmps,
    feedback: loadFB
  };

  pageLoaders[pg]?.();
}

async function loadDash() {
  try {
    const r = await api('/admin/reports/dashboard');
    const s = r.data;

    g('dTB').textContent = s.totalBookings;
    g('dTBs').textContent = (s.todayBookings || 0) + ' today';
    g('dPB').textContent = s.pendingBookings;
    g('dIP').textContent = s.inProgressBookings;
    g('dTR').textContent = '₹' + (s.todayRevenue || 0).toLocaleString();
    g('dCU').textContent = s.totalCustomers;
    g('dCUs').textContent = (s.activeCustomers || 0) + ' active';
    g('dOC').textContent = s.openComplaints;

    const total = s.totalBookings || 1;
    const breakdownItems = [
      { k: 'pendingBookings', l: 'Pending', c: 'b-or' },
      { k: 'inProgressBookings', l: 'In Progress', c: 'b-pu' },
      { k: 'completedBookings', l: 'Completed', c: 'b-gr' },
      { k: 'cancelledBookings', l: 'Cancelled', c: 'b-rd' }
    ];

    g('brkDown').innerHTML = breakdownItems.map(st => {
      const pct = Math.round(((s[st.k] || 0) / total) * 100);
      return `
        <div class="mb3">
          <div style="display:flex;justify-content:space-between;font-size:12px;margin-bottom:3px">
            <span style="color:var(--sub)">${st.l}</span>
            <span class="bdg ${st.c}">${s[st.k] || 0}</span>
          </div>
          <div class="pb"><div class="pf" style="width:${pct}%"></div></div>
        </div>`;
    }).join('');

    g('topSvcs').innerHTML = (s.topServices || []).map((t, i) => `
      <div class="kv">
        <span class="l">${i + 1}. ${t.serviceName}</span>
        <span class="r">${t.bookingCount} bookings</span>
      </div>`).join('') ||
      '<div class="emp" style="padding:20px"><div class="eico">🛠</div><h3>No data</h3></div>';

    loadBks(true);
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function loadReports() {
  try {
    const r = await api('/admin/reports/dashboard');
    const s = r.data;

    g('monthRev').textContent = '₹' + (s.monthlyRevenue || 0).toLocaleString();
    g('totalRev').textContent = '₹' + (s.totalRevenue || 0).toLocaleString();
    g('todayRev').textContent = '₹' + (s.todayRevenue || 0).toLocaleString();

    g('topSvcList').innerHTML = (s.topServices || []).map((t, i) => `
      <div class="kv">
        <span class="l">${i + 1}. ${t.serviceName}</span>
        <span class="r">${t.bookingCount} bookings</span>
      </div>`).join('') || '<p style="color:var(--sub);font-size:12px">No data</p>';

    const mr = await api('/admin/mechanics?page=0&size=100');
    const ms = mr.data?.content || mr.data || [];

    g('mechLoad').innerHTML = ms.map(m => `
      <div class="kv">
        <span class="l"><span class="adot ${m.available ? 'free' : 'busy'}"></span>${m.fullName}</span>
        <span class="r">${m.specialization}</span>
      </div>`).join('') || '<p style="color:var(--sub);font-size:12px">No mechanics</p>';

    const now = new Date();
    const first = new Date(now.getFullYear(), now.getMonth(), 1);
    g('repFrom').value = first.toISOString().split('T')[0];
    g('repTo').value = now.toISOString().split('T')[0];
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function loadRevReport() {
  const from = g('repFrom').value;
  const to = g('repTo').value;
  if (!from || !to) return toast('Select date range', 'e');

  try {
    const r = await api(`/admin/reports/revenue?from=${from}&to=${to}`);
    const rep = r.data;
    const days = rep.dailyBreakdown || [];
    const max = Math.max(...days.map(d => parseFloat(d.revenue) || 0), 1);

    g('revChart').innerHTML = days.length
      ? days.map(d => {
          const pct = Math.max(5, Math.round(((parseFloat(d.revenue) || 0) / max) * 100));
          return `
            <div class="bw">
              <div class="br" style="height:${pct}%" title="₹${Number(d.revenue || 0).toLocaleString()}"></div>
              <div class="bl2">${d.date?.slice(5) || ''}</div>
            </div>`;
        }).join('')
      : '<p style="color:var(--sub);font-size:12px">No data</p>';

    g('revTable').innerHTML = days.length
      ? `<table>
           <thead><tr><th>Date</th><th>Revenue</th><th>Bookings</th></tr></thead>
           <tbody>
             ${days.map(d => `
               <tr>
                 <td>${d.date}</td>
                 <td style="color:var(--green);font-weight:700">₹${Number(d.revenue || 0).toLocaleString()}</td>
                 <td>${d.bookingCount}</td>
               </tr>`).join('')}
           </tbody>
         </table>`
      : '';
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function loadBks(forDash = false) {
  try {
    const status = forDash ? '' : g('bkStat')?.value || '';
    const r = await api(`/admin/bookings?page=0&size=100${status ? '&status=' + status : ''}`);
    ALLBK = r.data?.content || r.data || [];

    const tbl = forDash ? 'dashBkTbl' : 'bkTbl';
    const rows = forDash ? ALLBK.slice(0, 8) : ALLBK;

    g(tbl).innerHTML = rows.length
      ? rows.map(bkRow).join('')
      : `<tr><td colspan="${forDash ? 8 : 9}" style="text-align:center;padding:36px;color:var(--muted)">No bookings</td></tr>`;
  } catch (e) {
    toast('Failed', 'e');
  }
}

function searchBks() {
  const q = g('bkSearch').value.toLowerCase();
  const f = ALLBK.filter(b =>
    b.bookingNumber?.toLowerCase().includes(q) ||
    b.customerName?.toLowerCase().includes(q)
  );

  g('bkTbl').innerHTML = f.length
    ? f.map(bkRow).join('')
    : '<tr><td colspan="9" style="text-align:center;padding:36px;color:var(--muted)">No matches</td></tr>';
}

function bkRow(b) {
  return `
    <tr>
      <td>${b.bookingNumber}<span class="ts">${b.createdAt?.split('T')[0] || ''}</span></td>
      <td>${b.customerName}<span class="ts">${b.customerEmail || ''}</span></td>
      <td>${b.serviceName}</td>
      <td>${b.vehicleMake} ${b.vehicleModel}<span class="ts">${b.registrationNumber}</span></td>
      <td>${b.bookingDate}</td>
      <td>${
        b.mechanicName
          ? `<span style="color:var(--green);font-weight:600">${b.mechanicName}</span>`
          : '<span style="color:var(--muted)">Unassigned</span>'
      }</td>
      <td>${bdg(b.status)}</td>
      <td style="font-weight:700">₹${(b.finalCost || b.estimatedCost || 0).toLocaleString()}</td>
      <td>
        <div class="tda">
          ${
            !b.mechanicName && !['CANCELLED', 'COMPLETED'].includes(b.status)
              ? `<button class="btn btn-or btn-sm" onclick="openAssign(${b.id},'${b.bookingNumber}')">Assign</button>`
              : ''
          }
          ${
            ['PENDING', 'CONFIRMED', 'IN_PROGRESS'].includes(b.status)
              ? `<button class="btn btn-b btn-sm" onclick="openStatus(${b.id},'${b.bookingNumber}','${b.status}')">Status</button>`
              : ''
          }
        </div>
      </td>
    </tr>`;
}

async function openAssign(bkId, bkNum) {
  g('assignBkId').value = bkId;
  g('assignBkNum').textContent = 'Booking: ' + bkNum;

  try {
    const r = await api('/admin/mechanics/available');
    const ms = r.data || [];
    g('assignMechId').innerHTML = '<option value="">-- Select --</option>' +
      ms.map(m => `<option value="${m.id}">${m.fullName} – ${m.specialization}</option>`).join('');
  } catch (e) {
    toast('Failed', 'e');
  }

  oOv('assignOv');
}

async function doAssign() {
  const bkId = g('assignBkId').value;
  const mId = g('assignMechId').value;
  if (!mId) return toast('Select mechanic', 'e');

  try {
    await api('/admin/bookings/' + bkId + '/assign-mechanic', 'PATCH', { mechanicId: +mId });
    toast('Mechanic assigned!', 's');
    cOv('assignOv');
    loadBks();
  } catch (e) {
    toast(e.message, 'e');
  }
}

function openStatus(bkId, bkNum, cur) {
  g('statusBkId').value = bkId;
  g('statusBkInfo').textContent = `${bkNum} · Current: ${cur}`;
  g('newStatus').value = '';
  g('techNotes').value = '';
  g('finalCost').value = '';
  g('fcWrap').style.display = 'none';
  oOv('statusOv');
}

async function doUpdateStatus() {
  const bkId = g('statusBkId').value;
  const status = g('newStatus').value;
  if (!status) return toast('Select status', 'e');

  const body = { status, technicianNotes: g('techNotes').value };
  if (status === 'COMPLETED' && g('finalCost').value) {
    body.finalCost = parseFloat(g('finalCost').value);
  }

  try {
    await api('/admin/bookings/' + bkId + '/status', 'PATCH', body);
    toast('Updated!', 's');
    cOv('statusOv');
    loadBks();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function loadMechs() {
  try {
    const r = await api('/admin/mechanics?page=0&size=100');
    const ms = r.data?.content || r.data || [];
    const avail = ms.filter(m => m.available).length;

    g('mechStats').textContent = `${ms.length} total · ${avail} available · ${ms.length - avail} busy`;
    g('mechGrid').innerHTML = ms.length
      ? ms.map(mechCard).join('')
      : '<div class="emp"><div class="eico">🔧</div><h3>No mechanics</h3></div>';
  } catch (e) {
    toast('Failed', 'e');
  }
}

function mechCard(m) {
  return `
    <div class="mc">
      <div class="mc-top">
        <div class="mc-av">${m.fullName[0]}</div>
        <div>
          <div class="mc-name">${m.fullName}</div>
          <div class="mc-spec">
            <span class="adot ${m.available ? 'free' : 'busy'}"></span>${m.available ? 'Available' : 'Busy'}
          </div>
        </div>
      </div>
      <div class="mc-meta">🔧 ${m.specialization}</div>
      <div class="mc-meta">📞 ${m.phone}</div>
      <div class="mc-meta">⭐ ${m.experienceYears || 0} yrs · ${m.totalAssignedJobs || 0} jobs</div>
      <div class="mc-acts">
        <button class="btn btn-o btn-sm" onclick='editMech(${JSON.stringify(m).replace(/"/g, "&quot;")})'>Edit</button>
        <button class="btn btn-sm ${m.available ? 'btn-or' : 'btn-g'}" onclick="toggleAvail(${m.id},${m.available})">
          ${m.available ? 'Mark Busy' : 'Mark Free'}
        </button>
        <button class="btn btn-d btn-sm" onclick="delMech(${m.id})">Remove</button>
      </div>
    </div>`;
}

function openMechM() {
  g('mechMT').textContent = 'Add Mechanic';
  g('mechId').value = '';
  ['mN', 'mPh', 'mEm', 'mSp', 'mEx', 'mAd'].forEach(i => g(i).value = '');
  oOv('mechOv');
}

function editMech(m) {
  g('mechMT').textContent = 'Edit Mechanic';
  g('mechId').value = m.id;
  g('mN').value = m.fullName;
  g('mPh').value = m.phone;
  g('mEm').value = m.email;
  g('mSp').value = m.specialization;
  g('mEx').value = m.experienceYears || '';
  g('mAd').value = m.address || '';
  oOv('mechOv');
}

async function saveMech() {
  const id = g('mechId').value;
  const body = {
    fullName: g('mN').value,
    phone: g('mPh').value,
    email: g('mEm').value,
    specialization: g('mSp').value,
    experienceYears: +g('mEx').value || 0,
    address: g('mAd').value
  };

  try {
    if (id) {
      await api('/admin/mechanics/' + id, 'PUT', body);
    } else {
      await api('/admin/mechanics', 'POST', body);
    }
    toast(id ? 'Updated!' : 'Added!', 's');
    cOv('mechOv');
    loadMechs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function toggleAvail(id, cur) {
  try {
    await api(`/admin/mechanics/${id}/toggle-availability?available=${!cur}`, 'PATCH');
    toast('Updated', 's');
    loadMechs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function delMech(id) {
  if (!confirm('Remove this mechanic?')) return;
  try {
    await api('/admin/mechanics/' + id, 'DELETE');
    toast('Removed', 's');
    loadMechs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function loadUsers() {
  try {
    const r = await api('/admin/users?page=0&size=200');
    ALLUSERS = r.data?.content || r.data || [];
    renderUsers(ALLUSERS);
  } catch (e) {
    toast('Failed', 'e');
  }
}

function filterUsers() {
  const q = g('usrSearch').value.toLowerCase();
  renderUsers(ALLUSERS.filter(u =>
    u.fullName?.toLowerCase().includes(q) ||
    u.email?.toLowerCase().includes(q)
  ));
}

function renderUsers(us) {
  g('usersTbl').innerHTML = us.length
    ? us.map(u => `
        <tr>
          <td>${u.id}</td>
          <td style="font-weight:700">${u.fullName}</td>
          <td>${u.email}</td>
          <td>${u.phone || '–'}</td>
          <td>${u.createdAt?.split('T')[0] || '–'}</td>
          <td>${u.active ? '<span class="bdg b-gr">Active</span>' : '<span class="bdg b-rd">Blocked</span>'}</td>
          <td>
            <div class="tda">
              ${
                u.active
                  ? `<button class="btn btn-d btn-sm" onclick="blockUser(${u.id})">Block</button>`
                  : `<button class="btn btn-g btn-sm" onclick="unblockUser(${u.id})">Unblock</button>`
              }
            </div>
          </td>
        </tr>`).join('')
    : '<tr><td colspan="7" style="text-align:center;padding:36px;color:var(--muted)">No customers</td></tr>';
}

async function blockUser(id) {
  if (!confirm('Block?')) return;
  try {
    await api('/admin/users/' + id + '/block', 'PATCH');
    toast('Blocked', 's');
    loadUsers();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function unblockUser(id) {
  try {
    await api('/admin/users/' + id + '/unblock', 'PATCH');
    toast('Unblocked', 's');
    loadUsers();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function loadVehs() {
  try {
    const r = await api('/admin/vehicles?page=0&size=200');
    ALLVEHS = r.data?.content || r.data || [];
    renderVehs(ALLVEHS);
  } catch (e) {
    toast('Failed', 'e');
  }
}

function filterVehs() {
  const q = g('vehSearch').value.toLowerCase();
  const t = g('vehTypeF').value;

  renderVehs(ALLVEHS.filter(v =>
    (v.registrationNumber?.toLowerCase().includes(q) ||
     v.make?.toLowerCase().includes(q) ||
     v.ownerName?.toLowerCase().includes(q)) &&
    (!t || v.vehicleType === t)
  ));
}

function renderVehs(vs) {
  g('vehTbl').innerHTML = vs.length
    ? vs.map(v => `
        <tr>
          <td style="font-family:monospace;color:var(--blue);font-weight:700">${v.registrationNumber}</td>
          <td>${v.ownerName || '–'}</td>
          <td>${v.make} ${v.model}</td>
          <td>${v.vehicleType}</td>
          <td>${v.year}</td>
          <td>${v.fuelType || '–'}</td>
          <td>${(v.currentMileage || 0).toLocaleString()} km</td>
        </tr>`).join('')
    : '<tr><td colspan="7" style="text-align:center;padding:36px;color:var(--muted)">No vehicles</td></tr>';
}

async function loadSvcs() {
  try {
    const r = await api('/admin/services');
    const ss = r.data || [];

    g('svcGrid').innerHTML = ss.length
      ? ss.map(s => `
          <div class="sc" style="opacity:${s.active ? 1 : .6}">
            <div style="display:flex;justify-content:space-between;margin-bottom:3px">
              <div class="sc-price">₹${(s.estimatedCost || 0).toLocaleString()}</div>
              ${s.active ? '<span class="bdg b-gr">Active</span>' : '<span class="bdg b-gy">Off</span>'}
            </div>
            <div class="sc-name">${s.name}</div>
            <div class="sc-dur">⏱ ~${s.estimatedDurationMinutes}min · ${s.applicableVehicleType || 'All'}</div>
            ${s.averageRating ? `<div style="color:var(--orange);font-size:11px;margin-top:3px">⭐ ${s.averageRating.toFixed(1)}</div>` : ''}
            <div class="sc-acts">
              <button class="btn btn-o btn-sm" onclick='editSvc(${JSON.stringify(s).replace(/"/g, "&quot;")})'>Edit</button>
              <button class="btn btn-sm ${s.active ? 'btn-d' : 'btn-g'}" onclick="toggleSvc(${s.id},${s.active})">
                ${s.active ? 'Disable' : 'Enable'}
              </button>
            </div>
          </div>`).join('')
      : '<div class="emp"><div class="eico">🛠</div><h3>No services yet</h3></div>';
  } catch (e) {
    toast('Failed', 'e');
  }
}

function openSvcM() {
  g('svcMT').textContent = 'Add Service Type';
  g('svcId').value = '';
  ['sN', 'sD', 'sCost', 'sDur'].forEach(i => g(i).value = '');
  g('sVT').value = '';
  oOv('svcOv');
}

function editSvc(s) {
  g('svcMT').textContent = 'Edit Service';
  g('svcId').value = s.id;
  g('sN').value = s.name;
  g('sD').value = s.description || '';
  g('sCost').value = s.estimatedCost;
  g('sDur').value = s.estimatedDurationMinutes;
  g('sVT').value = s.applicableVehicleType || '';
  oOv('svcOv');
}

async function saveSvc() {
  const id = g('svcId').value;
  const body = {
    name: g('sN').value,
    description: g('sD').value,
    estimatedCost: parseFloat(g('sCost').value),
    estimatedDurationMinutes: +g('sDur').value,
    applicableVehicleType: g('sVT').value || null
  };

  try {
    if (id) {
      await api('/admin/services/' + id, 'PUT', body);
    } else {
      await api('/admin/services', 'POST', body);
    }
    toast(id ? 'Updated!' : 'Added!', 's');
    cOv('svcOv');
    loadSvcs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function toggleSvc(id, cur) {
  try {
    await api(`/admin/services/${id}/toggle-active?active=${!cur}`, 'PATCH');
    toast('Updated', 's');
    loadSvcs();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function loadCmps() {
  try {
    const status = g('cmpStat').value;
    const r = await api('/admin/complaints?page=0&size=100' + (status ? '&status=' + status : ''));
    const cs = r.data?.content || r.data || [];

    g('cmpTbl').innerHTML = cs.length
      ? cs.map(c => `
          <tr>
            <td>${c.id}</td>
            <td>${c.customerName}<span class="ts">${c.customerEmail}</span></td>
            <td style="max-width:170px">${c.subject}</td>
            <td>${c.bookingNumber || '–'}</td>
            <td>${bdg(c.status)}</td>
            <td>${c.createdAt?.split('T')[0]}</td>
            <td><button class="btn btn-b btn-sm" onclick='openResolveCmp(${JSON.stringify(c).replace(/"/g, "&quot;")})'>Respond</button></td>
          </tr>`).join('')
      : '<tr><td colspan="7" style="text-align:center;padding:36px;color:var(--muted)">No complaints</td></tr>';
  } catch (e) {
    toast('Failed', 'e');
  }
}

function openResolveCmp(c) {
  g('cmpId').value = c.id;
  g('cmpDetail').innerHTML = `
    <div class="kv"><span class="l">Subject</span><span class="r">${c.subject}</span></div>
    <div class="kv"><span class="l">From</span><span class="r">${c.customerName}</span></div>
    <div style="background:#f8fafc;padding:10px;border-radius:8px;font-size:12px;color:var(--sub);margin-bottom:8px">${c.description}</div>`;
  g('cmpResp').value = '';
  oOv('cmpOv');
}

async function doResolveCmp() {
  const id = g('cmpId').value;
  const resp = g('cmpResp').value;
  const status = g('cmpStat2').value;
  if (!resp) return toast('Write a response', 'e');

  try {
    await api('/admin/complaints/' + id + '/resolve', 'PATCH', { status, adminResponse: resp });
    toast('Response sent', 's');
    cOv('cmpOv');
    loadCmps();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function loadFB() {
  try {
    const r = await api('/admin/feedback?page=0&size=100');
    const fs = r.data?.content || r.data || [];
    const avg = fs.length ? fs.reduce((a, f) => a + f.rating, 0) / fs.length : 0;

    g('avgRating').innerHTML = `
      <div style="display:flex;align-items:center;gap:14px">
        <div style="font-size:38px;font-weight:800;color:var(--orange)">${avg.toFixed(1)}</div>
        <div>
          <div style="color:var(--orange);font-size:20px">${'★'.repeat(Math.round(avg))}${'☆'.repeat(5 - Math.round(avg))}</div>
          <div style="font-size:12px;color:var(--sub)">${fs.length} total reviews</div>
        </div>
      </div>`;

    g('fbTbl').innerHTML = fs.length
      ? fs.map(f => `
          <tr>
            <td>${f.customerName}</td>
            <td>${f.serviceName || '–'}</td>
            <td style="color:var(--orange)">${'★'.repeat(f.rating)}</td>
            <td style="max-width:200px;font-size:11px">${f.review || '–'}</td>
            <td>${f.createdAt?.split('T')[0]}</td>
            <td><button class="btn btn-o btn-sm" onclick="toggleFB(${f.id},${f.visible})">${f.visible ? 'Hide' : 'Show'}</button></td>
          </tr>`).join('')
      : '<tr><td colspan="6" style="text-align:center;padding:36px;color:var(--muted)">No feedback yet</td></tr>';
  } catch (e) {
    toast('Failed', 'e');
  }
}

async function toggleFB(id, cur) {
  try {
    await api(`/admin/feedback/${id}/toggle-visible?visible=${!cur}`, 'PATCH');
    toast('Updated', 's');
    loadFB();
  } catch (e) {
    toast(e.message, 'e');
  }
}

async function sendBroadcast() {
  const title = g('notifTitle').value;
  const msg = g('notifMsg').value;
  const type = g('notifType').value;
  if (!title || !msg) return toast('Fill title and message', 'e');

  const body = { title, message: msg, type, userIds: null };
  if (g('notifTarget').value === 'specific' && g('notifUIDs').value) {
    body.userIds = g('notifUIDs').value.split(',').map(i => +i.trim()).filter(Boolean);
  }

  try {
    await api('/admin/notifications/broadcast', 'POST', body);
    toast('Broadcast sent! 📡', 's');
    g('notifTitle').value = '';
    g('notifMsg').value = '';
  } catch (e) {
    toast(e.message, 'e');
  }
}

function bdg(s) {
  const m = {
    PENDING: 'b-or',
    CONFIRMED: 'b-bl',
    IN_PROGRESS: 'b-pu',
    COMPLETED: 'b-gr',
    CANCELLED: 'b-rd',
    PAID: 'b-gr',
    FAILED: 'b-rd',
    OPEN: 'b-or',
    IN_REVIEW: 'b-cy',
    RESOLVED: 'b-gr',
    CLOSED: 'b-gy'
  };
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

function oOv(i) {
  g(i).classList.add('open');
}

function cOv(i) {
  g(i).classList.remove('open');
}

document.querySelectorAll('.ov').forEach(o => {
  o.addEventListener('click', e => {
    if (e.target === o) o.classList.remove('open');
  });
});