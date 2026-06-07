/* ============================================================
   BikeShare — Utils v2
   Sesión · Toasts · Helpers · Formatters · Badges
   ============================================================ */

// ── Sesión ────────────────────────────────────────────────────
function getSession() {
  return {
    id:     localStorage.getItem('userId'),
    nombre: localStorage.getItem('userName'),
    email:  localStorage.getItem('userEmail'),
    rol:    localStorage.getItem('userRol'),
    token:  localStorage.getItem('authToken')
  };
}
function setSession(id, nombre, email, rol, token) {
  localStorage.setItem('userId',    id     || '');
  localStorage.setItem('userName',  nombre || '');
  localStorage.setItem('userEmail', email  || '');
  localStorage.setItem('userRol',   rol    || '');
  localStorage.setItem('authToken', token  || '');
}
function clearSession() {
  ['userId','userName','userEmail','userRol','authToken'].forEach(k => localStorage.removeItem(k));
}
function requireAuth(rolEsperado = null) {
  const s = getSession();
  if (!s.rol) { window.location.href = '../index.html'; return null; }
  if (rolEsperado && s.rol !== rolEsperado) { window.location.href = '../index.html'; return null; }
  return s;
}
function logout() { clearSession(); window.location.href = '../index.html'; }

// ── Navbar ────────────────────────────────────────────────────
function initNavbar() {
  const s = getSession();
  const nameEl   = document.getElementById('nav-user-name');
  const avatarEl = document.getElementById('nav-avatar');
  if (nameEl)   nameEl.textContent = s.email || s.nombre || '';
  if (avatarEl) avatarEl.textContent = getInitials(s.nombre);
}
function getInitials(n) {
  if (!n) return 'US';
  const p = n.trim().split(' ');
  return (p.length >= 2 ? p[0][0]+p[1][0] : p[0].substring(0,2)).toUpperCase();
}

// ── Toast ─────────────────────────────────────────────────────
function toast(msg, tipo = 'success', ms = 3600) {
  let c = document.getElementById('toast-container');
  if (!c) { c = document.createElement('div'); c.id='toast-container'; document.body.appendChild(c); }
  const icons = { success:'bi-check-circle-fill', error:'bi-x-circle-fill', warning:'bi-exclamation-triangle-fill', info:'bi-info-circle-fill' };
  const t = document.createElement('div');
  t.className = `bs-toast ${tipo}`;
  t.innerHTML = `<i class="bi ${icons[tipo]||icons.info}"></i><span>${msg}</span>`;
  c.appendChild(t);
  setTimeout(() => { t.classList.add('fade-out'); setTimeout(()=>t.remove(), 320); }, ms);
}

// ── Loading ───────────────────────────────────────────────────
function setLoading(btnId, on) {
  const b = document.getElementById(btnId); if(!b) return;
  if (on) { b.dataset.orig = b.innerHTML; b.innerHTML=`<span class="bs-spinner"></span>Cargando…`; b.disabled=true; }
  else    { b.innerHTML = b.dataset.orig||b.innerHTML; b.disabled=false; }
}

// ── DOM helpers ───────────────────────────────────────────────
function getVal(id) { const e=document.getElementById(id); return e ? e.value.trim() : ''; }
function setVal(id, v) { const e=document.getElementById(id); if(e) e.value=v; }

// ── Formatters ────────────────────────────────────────────────
function formatFecha(d) {
  if (!d) return '—';
  try { return new Date(d).toLocaleDateString('es-CO',{day:'2-digit',month:'short',year:'numeric'}); }
  catch { return d; }
}
function formatFechaHora(d) {
  if (!d) return '—';
  try { return new Date(d).toLocaleString('es-CO',{day:'2-digit',month:'short',hour:'2-digit',minute:'2-digit'}); }
  catch { return d; }
}
function tiempoTranscurrido(d) {
  if (!d) return '—';
  const diff = Date.now() - new Date(d).getTime();
  const h=Math.floor(diff/3600000), m=Math.floor((diff%3600000)/60000);
  return h>0 ? `${h}h ${m}m` : `${m}m`;
}
function formatCOP(v) {
  if (v==null) return '—';
  return new Intl.NumberFormat('es-CO',{style:'currency',currency:'COP',maximumFractionDigits:0}).format(v);
}

// ── Badges ────────────────────────────────────────────────────
function badgeBici(e) {
  const m = {
    'Disponible':'bs-badge-disponible','Ocupada':'bs-badge-en-uso',
    'En mantenimiento':'bs-badge-mantenimiento','Retirada':'bs-badge-retirada',
    'en_uso':'bs-badge-en-uso','disponible':'bs-badge-disponible',
    'mantenimiento':'bs-badge-mantenimiento','baja':'bs-badge-retirada'
  };
  return `<span class="bs-badge ${m[e]||'bs-badge-retirada'}">${e||'—'}</span>`;
}
function badgeReserva(e) {
  const m = {'Activa':'bs-badge-activa','Cancelada':'bs-badge-cancelada','Completada':'bs-badge-completada','Convertida':'bs-badge-completada'};
  return `<span class="bs-badge ${m[e]||'bs-badge-pendiente'}">${e||'—'}</span>`;
}
function badgeAlquiler(e) {
  const m = {'Activo':'bs-badge-activo','Finalizado':'bs-badge-completada','Cancelado':'bs-badge-cancelada'};
  return `<span class="bs-badge ${m[e]||'bs-badge-pendiente'}">${e||'—'}</span>`;
}
function badgeEntrega(e) {
  const m = {'Pendiente':'bs-badge-pendiente','EN_CAMINO':'bs-badge-en-uso','Entregado':'bs-badge-completada','Cancelado':'bs-badge-cancelada'};
  return `<span class="bs-badge ${m[e]||'bs-badge-pendiente'}">${e||'—'}</span>`;
}
function badgeStock(actual, min) {
  if (actual == null) return '';
  if (actual <= 0)      return `<span class="bs-badge bs-badge-critico"><i class="bi bi-x-circle"></i> Crítico</span>`;
  if (actual <= min)    return `<span class="bs-badge bs-badge-bajo"><i class="bi bi-exclamation-triangle"></i> Bajo</span>`;
  return `<span class="bs-badge bs-badge-ok"><i class="bi bi-check-circle"></i> OK</span>`;
}

// ── Estados vacíos ────────────────────────────────────────────
function emptyState(icon, title, desc) {
  return `<div class="bs-empty fade-in">
    <div class="empty-icon">${icon}</div>
    <h5>${title}</h5><p>${desc}</p>
  </div>`;
}
function errorState(msg='Error al conectar con el servidor.') {
  return `<div class="bs-error fade-in"><i class="bi bi-exclamation-triangle-fill"></i>${msg}</div>`;
}

function badgeMantenimiento(e) {
  const m = {
    'Pendiente':   'bs-badge-pendiente',
    'En proceso':  'bs-badge-en-uso',
    'Finalizado':  'bs-badge-completada'
  };
  return `<span class="bs-badge ${m[e] || 'bs-badge-pendiente'}">${e || '—'}</span>`;
}