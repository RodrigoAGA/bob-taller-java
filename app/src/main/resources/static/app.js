const TIPOS = { AHO: 'Ahorro simple', AHP: 'Ahorro programado', CTS: 'Depósito CTS' };
const MOVS = { DEP: 'Depósito', RET: 'Retiro', INT: 'Intereses', ITF: 'ITF' };
const soles = n => 'S/ ' + Number(n || 0).toLocaleString('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const fecha = f => {
  if (!f) return '';
  if (f.length <= 10) { const [a, m, d] = f.split('-').map(Number); return new Date(a, m - 1, d).toLocaleDateString('es-PE', { dateStyle: 'medium' }); }
  return new Date(f).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' });
};
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const app = document.getElementById('app');

async function api(url, opts) {
  const r = await fetch(url, opts);
  if (!r.ok) throw new Error('La operación no se pudo completar (HTTP ' + r.status + ')');
  return r.json();
}

function toast(msg, error) {
  const t = document.getElementById('toast');
  t.textContent = msg;
  t.className = 'toast show' + (error ? ' error' : '');
  setTimeout(() => t.className = 'toast', 3500);
}

function marcarNav(seccion) {
  document.querySelectorAll('[data-nav]').forEach(a => a.classList.toggle('active', a.dataset.nav === seccion));
}

async function vistaResumen(id) {
  marcarNav('resumen');
  const [tipos, cuentas] = await Promise.all([api('/api/cuentas/reportes/saldos-por-tipo'), api('/api/cuentas')]);
  if (!vigente(id)) return;
  const total = tipos.reduce((s, t) => s + Number(t.SALDO_TOTAL), 0);
  const activas = cuentas.filter(c => c.estado === 'ACT').length;
  app.innerHTML = `
    <h1>Resumen</h1>
    <p class="subtitle">Saldos de la cartera de cuentas de ahorro</p>
    <div class="tiles">
      <div class="tile"><div class="label">Saldo total</div><div class="value">${soles(total)}</div></div>
      <div class="tile"><div class="label">Cuentas</div><div class="value">${cuentas.length}</div><div class="hint">${activas} activas</div></div>
      ${tipos.map(t => `<div class="tile"><div class="label">${esc(TIPOS[t.TIPO] || t.TIPO)}</div>
        <div class="value">${soles(t.SALDO_TOTAL)}</div><div class="hint">${t.CUENTAS} cuenta(s)</div></div>`).join('')}
    </div>
    <h2>Cuentas</h2>
    ${tablaCuentas(cuentas)}`;
  enlazarFilas();
}

function tablaCuentas(cuentas) {
  if (!cuentas.length) return '<div class="panel empty">No se encontraron cuentas.</div>';
  return `<table><thead><tr><th>Número</th><th>Titular</th><th>Tipo</th><th>Estado</th><th class="num">Saldo</th></tr></thead><tbody>
    ${cuentas.map(c => {
      const numero = c.numero ?? c.NUMERO, estado = c.estado ?? 'ACT';
      return `<tr class="clickable" data-numero="${esc(numero)}">
        <td>${esc(numero)}</td><td>${esc(c.titular ?? c.TITULAR)}</td><td>${esc(TIPOS[c.tipo ?? c.TIPO] || c.tipo || c.TIPO)}</td>
        <td>${c.estado === undefined ? '' : `<span class="tag ${estado === 'INA' ? 'ina' : ''}">${estado === 'INA' ? 'Inactiva' : 'Activa'}</span>`}</td>
        <td class="num">${soles(c.saldo ?? c.SALDO)}</td></tr>`;
    }).join('')}</tbody></table>`;
}

function enlazarFilas() {
  document.querySelectorAll('tr[data-numero]').forEach(tr => tr.onclick = () => location.hash = '#/cuentas/' + tr.dataset.numero);
}

async function vistaCuentas(id) {
  marcarNav('cuentas');
  app.innerHTML = `
    <h1>Cuentas</h1>
    <p class="subtitle">Busca por nombre del titular o selecciona una cuenta para ver su detalle</p>
    <form class="toolbar" id="buscar">
      <input id="titular" placeholder="Nombre del titular" autocomplete="off">
      <button type="submit">Buscar</button>
      <button type="button" class="secondary" id="limpiar">Ver todas</button>
    </form>
    <div id="resultado"></div>`;
  const pintar = lista => { document.getElementById('resultado').innerHTML = tablaCuentas(lista); enlazarFilas(); };
  document.getElementById('buscar').onsubmit = async e => {
    e.preventDefault();
    try { pintar(await api('/api/cuentas/buscar?titular=' + encodeURIComponent(document.getElementById('titular').value))); }
    catch (err) { toast(err.message, true); }
  };
  document.getElementById('limpiar').onclick = async () => pintar(await api('/api/cuentas'));
  const lista = await api('/api/cuentas');
  if (vigente(id)) pintar(lista);
}

async function vistaDetalle(numero, id = vistaActual) {
  marcarNav('cuentas');
  const [c, movs, interes] = await Promise.all([
    api('/api/cuentas/' + encodeURIComponent(numero)),
    api('/api/cuentas/' + encodeURIComponent(numero) + '/movimientos'),
    api('/api/cuentas/' + encodeURIComponent(numero) + '/interes-mes')
  ]);
  if (!vigente(id)) return;
  app.innerHTML = `
    <a class="back" href="#/cuentas">&larr; Volver a cuentas</a>
    <h1>Cuenta ${esc(c.numero)}</h1>
    <p class="subtitle">${esc(c.titular)}</p>
    <div class="tiles">
      <div class="tile"><div class="label">Saldo disponible</div><div class="value">${soles(c.saldo)}</div></div>
      <div class="tile"><div class="label">Interés estimado del mes</div><div class="value">${soles(interes.interes)}</div><div class="hint">${interes.dias} días</div></div>
    </div>
    <div class="grid2" style="margin-top:16px">
      <div class="panel"><dl class="kv">
        <dt>Tipo</dt><dd>${esc(TIPOS[c.tipo] || c.tipo)}</dd>
        <dt>Estado</dt><dd><span class="tag ${c.estado === 'INA' ? 'ina' : ''}">${c.estado === 'INA' ? 'Inactiva' : 'Activa'}</span></dd>
        <dt>Apertura</dt><dd>${fecha(c.fechaApertura)}</dd>
      </dl></div>
      <div class="panel">
        <form class="toolbar" id="operacion" style="margin:0">
          <select id="tipoOp"><option value="depositos">Depósito</option><option value="retiros">Retiro</option></select>
          <input id="monto" type="number" step="0.01" placeholder="Monto (S/)" required>
          <button type="submit">Registrar</button>
        </form>
      </div>
    </div>
    <h2>Movimientos</h2>
    ${movs.length ? `<table><thead><tr><th>Fecha</th><th>Tipo</th><th class="num">Monto</th></tr></thead><tbody>
      ${movs.map(m => `<tr><td>${fecha(m.fecha)}</td><td><span class="tag ${m.tipo.toLowerCase()}">${MOVS[m.tipo] || m.tipo}</span></td>
        <td class="num">${soles(m.monto)}</td></tr>`).join('')}</tbody></table>` : '<div class="panel empty">La cuenta no tiene movimientos.</div>'}`;
  document.getElementById('operacion').onsubmit = async e => {
    e.preventDefault();
    const tipo = document.getElementById('tipoOp').value;
    try {
      await api('/api/cuentas/' + encodeURIComponent(numero) + '/' + tipo, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ monto: Number(document.getElementById('monto').value) })
      });
      toast(tipo === 'depositos' ? 'Depósito registrado' : 'Retiro registrado');
      vistaDetalle(numero, vistaActual);
    } catch (err) { toast(err.message, true); }
  };
}

let vistaActual = 0;
const vigente = id => id === vistaActual;

async function router() {
  const id = ++vistaActual;
  const ruta = location.hash.replace(/^#/, '') || '/';
  try {
    if (ruta.startsWith('/cuentas/')) await vistaDetalle(decodeURIComponent(ruta.slice(9)), id);
    else if (ruta === '/cuentas') await vistaCuentas(id);
    else await vistaResumen(id);
  } catch (err) {
    if (vigente(id)) app.innerHTML = `<h1>No se pudo cargar la información</h1><p class="subtitle">${esc(err.message)}</p>`;
  }
}
window.addEventListener('hashchange', router);
router();
