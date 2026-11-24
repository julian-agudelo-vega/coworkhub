/* Interfaz web de CoWorkHub: consume la API REST con el JWT del usuario. */
(() => {
  const session = Api.session();
  if (!session || !session.token) {
    window.location.href = 'index.html';
    return;
  }

  const isStaff = session.rol === 'ADMIN' || session.rol === 'RECEPTIONIST';
  const isAdmin = session.rol === 'ADMIN';
  const money = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });
  const $ = (id) => document.getElementById(id);

  const state = { sedes: [], salas: [], planes: [], servicios: [], miembros: [], salaElegida: null };

  // ---------- Utilidades ----------

  function toast(message, isError = false) {
    const box = $('toast');
    box.textContent = message;
    box.className = 'toast' + (isError ? ' error' : '');
    box.hidden = false;
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => { box.hidden = true; }, 4500);
  }

  async function run(action, successMessage) {
    try {
      const result = await action();
      if (successMessage) toast(successMessage);
      return result;
    } catch (e) {
      toast(e.message, true);
      return undefined;
    }
  }

  function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  const fmtDate = (iso) => iso ? iso.replace('T', ' ').slice(0, 16) : '';
  const options = (items, label, selected) => items
    .map((i) => `<option value="${i.id}" ${i.id === selected ? 'selected' : ''}>${escapeHtml(label(i))}</option>`).join('');

  function plusDays(isoDate, days) {
    const d = new Date(isoDate + 'T00:00:00Z');
    d.setUTCDate(d.getUTCDate() + days);
    return d.toISOString().slice(0, 10);
  }

  // ---------- Pestañas ----------

  const tabs = [
    { id: 'disponibilidad', label: 'Disponibilidad', visible: true },
    { id: 'reservas', label: isStaff ? 'Reservas' : 'Mis reservas', visible: true },
    { id: 'consumo', label: 'Consumo', visible: true },
    { id: 'miembros', label: 'Miembros', visible: isStaff },
    { id: 'catalogos', label: 'Catálogos', visible: true }
  ].filter((t) => t.visible);

  function showTab(id) {
    document.querySelectorAll('.tab').forEach((s) => { s.hidden = s.id !== 'tab-' + id; });
    document.querySelectorAll('#tabs button').forEach((b) => b.classList.toggle('active', b.dataset.tab === id));
    if (id === 'reservas') loadBookings();
    if (id === 'miembros') loadMembers();
    if (id === 'catalogos') renderCatalogs();
  }

  $('tabs').innerHTML = tabs.map((t) => `<button data-tab="${t.id}">${t.label}</button>`).join('');
  $('tabs').addEventListener('click', (e) => { if (e.target.dataset.tab) showTab(e.target.dataset.tab); });

  $('user-info').textContent = `${session.usuario} · ${session.rol}`;
  $('logout').addEventListener('click', () => { Api.clearSession(); window.location.href = 'index.html'; });

  // ---------- Carga inicial ----------

  async function init() {
    const [sedes, salas, planes, servicios, info] = await Promise.all([
      Api.get('/api/sedes'), Api.get('/api/salas'), Api.get('/api/planes'), Api.get('/api/servicios-adicionales'),
      fetch('/actuator/info').then((r) => r.json()).catch(() => ({}))
    ]);
    Object.assign(state, { sedes, salas, planes, servicios });
    if (isStaff) state.miembros = await Api.get('/api/miembros');

    const today = info.reloj && info.reloj.hoy ? info.reloj.hoy : new Date().toISOString().slice(0, 10);
    $('disp-fecha').value = plusDays(today, 1);
    $('consumo-mes').value = today.slice(0, 7);
    $('disp-sede').innerHTML = options(sedes, (s) => `${s.nombre} (${s.ciudad})`);
    $('nuevo-miembro-plan').innerHTML = options(planes, (p) => p.nombre);

    const memberOptions = options(state.miembros.filter((m) => m.estado === 'ACTIVE'), (m) => `${m.nombreCompleto} (#${m.id})`);
    $('reserva-miembro').innerHTML = memberOptions;
    $('consumo-miembro').innerHTML = options(state.miembros, (m) => `${m.nombreCompleto} (#${m.id})`);
    $('reserva-miembro-label').hidden = !isStaff;
    $('consumo-miembro-label').hidden = !isStaff;
    $('admin-sede').hidden = !isAdmin;
    showTab('disponibilidad');
  }

  // ---------- Disponibilidad y reserva ----------

  $('form-disponibilidad').addEventListener('submit', async (e) => {
    e.preventDefault();
    const params = new URLSearchParams({
      sedeId: $('disp-sede').value, fecha: $('disp-fecha').value,
      horaInicio: $('disp-inicio').value, horaFin: $('disp-fin').value,
      capacidadMinima: $('disp-capacidad').value || '1'
    });
    const salas = await run(() => Api.get('/api/disponibilidad?' + params));
    if (!salas) return;
    $('disp-resultado').innerHTML = salas.length === 0
      ? '<p class="muted">No hay salas libres con esos filtros.</p>'
      : salas.map((s) => `
          <article class="card">
            <h4>${escapeHtml(s.nombre)}</h4>
            <span class="muted small">${s.tipo} · ${s.capacidad} personas · ${money.format(s.tarifaHora)}/h</span>
            <div>${s.equipamiento.map((e) => `<span class="tag">${escapeHtml(e.nombre)}</span>`).join('')}</div>
            <button class="primary" data-sala="${s.id}">Reservar</button>
          </article>`).join('');
  });

  $('disp-resultado').addEventListener('click', (e) => {
    const id = Number(e.target.dataset.sala);
    if (!id) return;
    state.salaElegida = state.salas.find((s) => s.id === id);
    $('reserva-resumen').textContent =
      `${state.salaElegida.nombre} · ${$('disp-fecha').value} de ${$('disp-inicio').value} a ${$('disp-fin').value}`;
    $('reserva-asistentes').max = state.salaElegida.capacidad;
    $('reserva-servicios').innerHTML = state.servicios.map((s) => `
      <label>${escapeHtml(s.nombre)} (${money.format(s.precioUnitario)})
        <input type="number" min="0" value="0" data-servicio="${s.id}">
      </label>`).join('');
    $('dialog-reserva').showModal();
  });

  $('form-reserva').addEventListener('submit', async (e) => {
    if (e.submitter && e.submitter.value === 'cancel') return;
    e.preventDefault();
    const fecha = $('disp-fecha').value;
    const body = {
      salaId: state.salaElegida.id,
      inicio: `${fecha}T${$('disp-inicio').value}:00`,
      fin: `${fecha}T${$('disp-fin').value}:00`,
      asistentes: Number($('reserva-asistentes').value),
      servicios: [...document.querySelectorAll('[data-servicio]')]
        .filter((i) => Number(i.value) > 0)
        .map((i) => ({ servicioId: Number(i.dataset.servicio), cantidad: Number(i.value) }))
    };
    if (isStaff) body.miembroId = Number($('reserva-miembro').value);
    const created = await run(() => Api.post('/api/reservas', body));
    if (created) {
      $('dialog-reserva').close();
      toast(`Reserva #${created.id} creada. Total: ${money.format(created.costoTotal)}`);
      $('form-disponibilidad').requestSubmit();
    }
  });

  // ---------- Reservas ----------

  async function loadBookings() {
    const estado = $('filtro-estado').value;
    let path = '/api/reservas';
    if (!isStaff) path += '?miembroId=' + session.miembroId;
    else if (estado) path += '?estado=' + estado;
    let reservas = await run(() => Api.get(path));
    if (!reservas) return;
    if (!isStaff && estado) reservas = reservas.filter((r) => r.estado === estado);
    $('tabla-reservas').innerHTML = reservas.map((r) => `
      <tr>
        <td>${r.id}</td>
        <td>${escapeHtml(r.miembroNombre)}</td>
        <td>${escapeHtml(r.salaNombre)}<br><span class="muted small">${escapeHtml(r.sedeNombre)}</span></td>
        <td>${fmtDate(r.inicio)}</td>
        <td>${fmtDate(r.fin)}</td>
        <td><span class="status ${r.estado}">${r.estado}</span></td>
        <td>${money.format(r.costoTotal)}</td>
        <td>${money.format(r.cargoCancelacion)}</td>
        <td><div class="actions">${bookingActions(r)}</div></td>
      </tr>`).join('') || '<tr><td colspan="9" class="muted">Sin reservas.</td></tr>';
  }

  function bookingActions(r) {
    const buttons = [];
    if (isStaff && r.estado === 'PENDING') buttons.push(`<button class="small" data-accion="confirmar" data-id="${r.id}">Confirmar</button>`);
    if (isStaff && r.estado === 'CONFIRMED') buttons.push(`<button class="small" data-accion="completar" data-id="${r.id}">Completar</button>`);
    if (r.estado === 'PENDING' || r.estado === 'CONFIRMED') buttons.push(`<button class="small danger" data-accion="cancelar" data-id="${r.id}">Cancelar</button>`);
    return buttons.join('');
  }

  $('form-reservas').addEventListener('submit', (e) => { e.preventDefault(); loadBookings(); });
  $('tabla-reservas').addEventListener('click', async (e) => {
    const { accion, id } = e.target.dataset;
    if (!accion) return;
    const result = await run(() => Api.post(`/api/reservas/${id}/${accion}`));
    if (result) {
      const extra = accion === 'cancelar' ? ` Cargo: ${money.format(result.cargoCancelacion)}` : '';
      toast(`Reserva #${id}: ${result.estado}.${extra}`);
      loadBookings();
    }
  });

  // ---------- Consumo ----------

  $('form-consumo').addEventListener('submit', async (e) => {
    e.preventDefault();
    const memberId = isStaff ? $('consumo-miembro').value : session.miembroId;
    const mes = $('consumo-mes').value;
    const c = await run(() => Api.get(`/api/miembros/${memberId}/consumo${mes ? '?mes=' + mes : ''}`));
    if (!c) return;
    $('consumo-resultado').innerHTML = [
      ['Horas incluidas', c.horasIncluidas], ['Horas usadas', c.horasUsadas],
      ['Horas restantes', c.horasRestantes], ['Horas excedentes', c.horasExcedentes]
    ].map(([label, value]) => `<div class="stat"><span class="muted">${label}</span><strong>${value}</strong></div>`).join('');
  });

  // ---------- Miembros ----------

  async function loadMembers() {
    const params = new URLSearchParams();
    if ($('miembros-nombre').value.trim()) params.set('nombre', $('miembros-nombre').value.trim());
    if ($('miembros-estado').value) params.set('estado', $('miembros-estado').value);
    const miembros = await run(() => Api.get('/api/miembros' + (params.toString() ? '?' + params : '')));
    if (!miembros) return;
    $('tabla-miembros').innerHTML = miembros.map((m) => `
      <tr>
        <td>${m.id}</td><td>${escapeHtml(m.documento)}</td><td>${escapeHtml(m.nombreCompleto)}</td>
        <td>${escapeHtml(m.email)}</td><td>${escapeHtml(m.planNombre)}</td><td>${escapeHtml(m.usuario || '—')}</td>
        <td><span class="status ${m.estado}">${m.estado}</span></td>
        <td><div class="actions">${m.estado === 'ACTIVE'
          ? `<button class="small danger" data-miembro="${m.id}" data-accion="suspender">Suspender</button>`
          : `<button class="small" data-miembro="${m.id}" data-accion="activar">Activar</button>`}</div></td>
      </tr>`).join('');
  }

  $('form-miembros').addEventListener('submit', (e) => { e.preventDefault(); loadMembers(); });
  $('tabla-miembros').addEventListener('click', async (e) => {
    const { miembro, accion } = e.target.dataset;
    if (!miembro) return;
    if (await run(() => Api.patch(`/api/miembros/${miembro}/${accion}`), 'Miembro actualizado')) loadMembers();
  });

  $('form-nuevo-miembro').addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = Object.fromEntries(new FormData(e.target));
    body.planId = Number(body.planId);
    const created = await run(() => Api.post('/api/miembros', body), 'Miembro registrado');
    if (created) {
      e.target.reset();
      state.miembros = await Api.get('/api/miembros');
      loadMembers();
    }
  });

  // ---------- Catálogos ----------

  function renderCatalogs() {
    $('lista-sedes').innerHTML = state.sedes.map((s) =>
      `<li><strong>${escapeHtml(s.nombre)}</strong><br><span class="muted small">${escapeHtml(s.ciudad)} · ${s.horaApertura.slice(0, 5)}–${s.horaCierre.slice(0, 5)}</span></li>`).join('');
    $('lista-salas').innerHTML = state.salas.map((s) =>
      `<li>${escapeHtml(s.nombre)} ${s.activa ? '' : '<span class="status CANCELLED">inactiva</span>'}<br><span class="muted small">${escapeHtml(s.sedeNombre)} · ${s.capacidad} pers. · ${money.format(s.tarifaHora)}/h</span></li>`).join('');
    $('lista-planes').innerHTML = state.planes.map((p) =>
      `<li><strong>${escapeHtml(p.nombre)}</strong><br><span class="muted small">${p.horasIncluidasMes} h/mes · ${p.descuentoExcedente}% desc. · máx. ${p.maxReservasActivas} reservas</span></li>`).join('');
    $('lista-servicios').innerHTML = state.servicios.map((s) =>
      `<li>${escapeHtml(s.nombre)}<br><span class="muted small">${money.format(s.precioUnitario)}</span></li>`).join('');
  }

  $('form-sede').addEventListener('submit', async (e) => {
    e.preventDefault();
    const created = await run(() => Api.post('/api/sedes', Object.fromEntries(new FormData(e.target))), 'Sede creada');
    if (created) {
      e.target.reset();
      state.sedes = await Api.get('/api/sedes');
      $('disp-sede').innerHTML = options(state.sedes, (s) => `${s.nombre} (${s.ciudad})`);
      renderCatalogs();
    }
  });

  init().catch((e) => toast(e.message, true));
})();
