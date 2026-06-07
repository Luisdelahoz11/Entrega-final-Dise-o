/* ============================================================
   BikeShare — API layer corregida y verificada contra servlets
   ============================================================ */

const API = {
  AUTH:        'http://localhost:8080/auth',
  USER:        'http://localhost:8080/user',
  BIKE:        'http://localhost:8080/bike-service',
  RESERVATION: 'http://localhost:8080/ReservationService',
  RENTAL:      'http://localhost:8080/RentalService',
  PAYMENT:     'http://localhost:8080/paymentservice',
  DELIVERY:    'http://localhost:8080/delivery',
  MAINTENANCE: 'http://localhost:8080/maintenance',
  WAREHOUSE:   'http://localhost:8080/warehouse',
  REVIEW:      'http://localhost:8080/review-service',
  REPORT:      'http://localhost:8080/report-service',
  NOTIFICATION:'http://localhost:8080/notification'
};

// ── Util: querystring ─────────────────────────────────────────
function _q(p) {
  const s = new URLSearchParams(p).toString();
  return s ? '?' + s : '';
}

async function apiFetch(method, url, body = null) {
  const token = localStorage.getItem('authToken');
  const opts = {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { 'Authorization': `Bearer ${token}` } : {})
    }
  };
  if (body) opts.body = JSON.stringify(body);
  const r = await fetch(url, opts);
  if (r.status === 204) return {};
  const json = await r.json().catch(() => ({}));
  if (!r.ok) throw new Error(json.message || json.error || `Error ${r.status}`);
  return json.data !== undefined ? json.data : json;
}

// ── Auth Service ──────────────────────────────────────────────
// POST /auth/api/auth/login    → { id, name, email, role, token }
// POST /auth/api/auth/register
// GET  /auth/api/auth/validate
const AuthAPI = {
  login:    (email, password) => apiFetch('POST', `${API.AUTH}/api/auth/login`,    { email, password }),
  register: (data)            => apiFetch('POST', `${API.AUTH}/api/auth/register`, data),
  validate: ()                => apiFetch('GET',  `${API.AUTH}/api/auth/validate`)
};

// ── User Service ──────────────────────────────────────────────
// GET /user/api/users/{id}
// GET /user/api/users?role=MECANICO
// GET /user/api/users/inactive-mechanics?days=100
// PUT /user/api/users/{id}
// DELETE /user/api/users/{id}
const UserAPI = {
  getById:            (id)    => apiFetch('GET',    `${API.USER}/api/users/${id}`),
  listarPorRol:       (role)  => apiFetch('GET',    `${API.USER}/api/users?role=${role}`),
  update:             (id, d) => apiFetch('PUT',    `${API.USER}/api/users/${id}`, d),
  eliminar:           (id)    => apiFetch('DELETE', `${API.USER}/api/users/${id}`),
  mecanicosInactivos: (days)  => apiFetch('GET',    `${API.USER}/api/users/inactive-mechanics?days=${days}`)
  // ⚠️ inactive-riders no existe en user-service, está en delivery
};

// ── Bike Service ──────────────────────────────────────────────
// GET  /bike-service/bikes                            → lista con filtros ?tipo=&estadoOperativo=
// GET  /bike-service/bikes/disponibles                → solo disponibles
// GET  /bike-service/bikes/inspeccion                 → pendientes revisión arrendador
// GET  /bike-service/bikes/{id}
// GET  /bike-service/bikes/{id}/ubicacion
// POST /bike-service/bikes                            → registrar
// PATCH /bike-service/bikes/{id}/status               → body: { nuevoEstado }
// PATCH /bike-service/bikes/{id}/vinculativo          → body: { nuevoEstado }
// DELETE /bike-service/bikes/{id}
const BikeAPI = {
  listarTodas:          (p={})   => apiFetch('GET',   `${API.BIKE}/bikes${_q(p)}`),
  listarDisponibles:    (tipo)   => apiFetch('GET',   `${API.BIKE}/bikes/disponibles${tipo ? '?tipo='+tipo : ''}`),
  listarInspeccion:     ()       => apiFetch('GET',   `${API.BIKE}/bikes/inspeccion`),
  getById:              (id)     => apiFetch('GET',   `${API.BIKE}/bikes/${id}`),
  getUbicacion:         (id)     => apiFetch('GET',   `${API.BIKE}/bikes/${id}/ubicacion`),
  registrar:            (d)      => apiFetch('POST',  `${API.BIKE}/bikes`, d),
  // ⚠️ el campo es "nuevoEstado", NO "estadoOperativo"
  actualizarEstado:     (id, e)  => apiFetch('PATCH', `${API.BIKE}/bikes/${id}/status`,      { nuevoEstado: e }),
  actualizarVinculativo:(id, e)  => apiFetch('PATCH', `${API.BIKE}/bikes/${id}/vinculativo`, { nuevoEstado: e }),
  eliminar:             (id)     => apiFetch('DELETE',`${API.BIKE}/bikes/${id}`)
};

// ── Rental Service ────────────────────────────────────────────
// POST /RentalService/api/rentals          → crear alquiler
// GET  /RentalService/api/rentals/active   → listar activos
// GET  /RentalService/api/rentals/{id}     → detalle
// PUT  /RentalService/api/rentals-action/{id}/devolucion → body: { idCliente }
// PUT  /RentalService/api/rentals-action/{id}/cambio     → body: { idCliente, nuevaBicicleta }
// PUT  /RentalService/api/rentals-action/{id}/cancelar   → body: { idCliente }
// POST /RentalService/api/rentals-action/{id}/pagar      → body: { idCliente, metodoPago, total, idPromocion }
// POST /RentalService/api/rentals-action/{id}/domicilio  → body: { idCliente, direccion }
const RentalAPI = {
  listarActivos:       ()           => apiFetch('GET',  `${API.RENTAL}/api/rentals/active`),
  getById:             (id)         => apiFetch('GET',  `${API.RENTAL}/api/rentals/${id}`),
  crear:               (d)          => apiFetch('POST', `${API.RENTAL}/api/rentals`, d),
  // ⚠️ todos los actions necesitan idCliente en el body
  registrarDevolucion: (id, cId)    => apiFetch('PUT',  `${API.RENTAL}/api/rentals-action/${id}/devolucion`, { idCliente: cId }),
  solicitarCambio:     (id, cId, nuevaBici) => apiFetch('PUT', `${API.RENTAL}/api/rentals-action/${id}/cambio`, { idCliente: cId, nuevaBicicleta: nuevaBici }),
  cancelar:            (id, cId)    => apiFetch('PUT',  `${API.RENTAL}/api/rentals-action/${id}/cancelar`, { idCliente: cId }),
  pagar:               (id, d)      => apiFetch('POST', `${API.RENTAL}/api/rentals-action/${id}/pagar`, d),
  solicitarDomicilio:  (id, cId, dir) => apiFetch('POST', `${API.RENTAL}/api/rentals-action/${id}/domicilio`, { idCliente: cId, direccion: dir })
};

// ── Reservation Service ───────────────────────────────────────
// GET    /ReservationService/api/reservations/active
// GET    /ReservationService/api/reservations/client/{idCliente}
// GET    /ReservationService/api/reservations/{id}
// POST   /ReservationService/api/reservations              → body: { idCliente, idBicicleta, fechaInicio, fechaFin }
// DELETE /ReservationService/api/reservations-cancel/{id}?idCliente=X
// PUT    /ReservationService/api/reservations-cancel/{id}  → body: { descripcionCancelacion, idEmpleado }
// POST   /ReservationService/api/reservations-accessories/{id}?idCliente=X → body: { nombreAccesorio, cantidad }
const ReservationAPI = {
  listarActivas:    ()              => apiFetch('GET',    `${API.RESERVATION}/api/reservations/active`),
  listarPorCliente: (cId)           => apiFetch('GET',    `${API.RESERVATION}/api/reservations/client/${cId}`),
  getById:          (id)            => apiFetch('GET',    `${API.RESERVATION}/api/reservations/${id}`),
  crear:            (d)             => apiFetch('POST',   `${API.RESERVATION}/api/reservations`, d),
  // ⚠️ cancelarCliente necesita ?idCliente= como query param
  cancelarCliente:  (id, cId)       => apiFetch('DELETE', `${API.RESERVATION}/api/reservations-cancel/${id}?idCliente=${cId}`),
  // ⚠️ el campo es "descripcionCancelacion", no "descripcion"
  cancelarAdmin:    (id, desc, eId) => apiFetch('PUT',    `${API.RESERVATION}/api/reservations-cancel/${id}`, { descripcionCancelacion: desc, idEmpleado: eId }),
  agregarAccesorio: (id, cId, d)    => apiFetch('POST',   `${API.RESERVATION}/api/reservations-accessories/${id}?idCliente=${cId}`, d)
};

// ── Payment Service ───────────────────────────────────────────
// POST   /paymentservice/api/payments
// GET    /paymentservice/api/payments/finance
// GET    /paymentservice/api/payments/finance/owner/{id}
// GET    /paymentservice/api/payments/promotions
// POST   /paymentservice/api/payments/promotions
// PUT    /paymentservice/api/payments/promotions/{id}
// DELETE /paymentservice/api/payments/promotions/{id}
const PaymentAPI = {
  cobrar:            (d)       => apiFetch('POST',   `${API.PAYMENT}/api/payments`, d),
  getFinanzas:       ()        => apiFetch('GET',    `${API.PAYMENT}/api/payments/finance`),
  // ✅ Ruta real: GET /api/payments/finance/owner/{ownerId}/balance
  balanceArrendador: (ownerId, from='', to='') =>
  apiFetch('GET', `${API.PAYMENT}/api/payments/finance/owner/${ownerId}/balance${from?`?from=${from}&to=${to}`:''}`),
  listarPromociones: ()        => apiFetch('GET',    `${API.PAYMENT}/api/payments/promotions`),
  crearPromocion:    (d)       => apiFetch('POST',   `${API.PAYMENT}/api/payments/promotions`, d),
  editarPromocion:   (id, d)   => apiFetch('PUT',    `${API.PAYMENT}/api/payments/promotions/${id}`, d),
  eliminarPromocion: (id)      => apiFetch('DELETE', `${API.PAYMENT}/api/payments/promotions/${id}`)
};

// ── Delivery Service ──────────────────────────────────────────
// POST /delivery/api/deliveries                      → body: objeto Delivery
// PUT  /delivery/api/deliveries/{id}/assign          → body: { rider_id }  ⚠️ con guion bajo
// PUT  /delivery/api/deliveries/{id}/status          → body: { status }    ⚠️ "status" no "estado"
// GET  /delivery/api/deliveries?rider_id=X           → entregas de un repartidor
// GET  /delivery/api/deliveries/history?rider_id=X   → historial
// GET  /delivery/api/deliveries/{id}                 → detalle
// GET  /delivery/api/deliveries/riders/inactive?days=7
const DeliveryAPI = {
  crear:              (d)        => apiFetch('POST', `${API.DELIVERY}/api/deliveries`, d),
  // ⚠️ rider_id con guion bajo, NO repartidorId
  asignar:            (id, rId)  => apiFetch('PUT',  `${API.DELIVERY}/api/deliveries/${id}/assign`, { rider_id: rId }),
  // ⚠️ campo "status", NO "estado"
  actualizarEstado:   (id, e)    => apiFetch('PUT',  `${API.DELIVERY}/api/deliveries/${id}/status`, { status: e }),
  // ⚠️ query param rider_id con guion bajo
  // ✅ GET /api/deliveries?rider_id={id}  — rider_id es string
  listarPorRepartidor: (rId) => apiFetch('GET', `${API.DELIVERY}/api/deliveries?rider_id=${rId}`),
  historialRepartidor:(rId)      => apiFetch('GET',  `${API.DELIVERY}/api/deliveries/history?rider_id=${rId}`),
  getById:            (id)       => apiFetch('GET',  `${API.DELIVERY}/api/deliveries/${id}`),
  repartidoresInactivos:(days=7) => apiFetch('GET',  `${API.DELIVERY}/api/deliveries/riders/inactive?days=${days}`)
};

// ── Maintenance Service ───────────────────────────────────────
// GET  /maintenance/api/mantenimientos             → lista, filtro opcional ?resultado=
// GET  /maintenance/api/mantenimientos/{id}        → detalle
// GET  /maintenance/api/inspecciones               → bicicletas pendientes revisión arrendador
// POST /maintenance/api/mantenimientos/crear       → body: { idBicicleta, idEmpleado, observaciones }
// POST /maintenance/api/mantenimientos/terminar    → body: { idMantenimiento, idEmpleado, observaciones }  ⚠️ es POST no PUT
// POST /maintenance/api/mantenimientos/agregar-repuesto → body: { idMantenimiento, idEmpleado, idRepuesto, cantidad }
// GET  /maintenance/api/novedades?idUsuario=X      → listar novedades del usuario
// POST /maintenance/api/novedades                  → body: { idUsuario, titulo, descripcion }
// PUT  /maintenance/api/novedades                  → body: { idNovedad, idUsuario, titulo, descripcion }
// DELETE /maintenance/api/novedades?idNovedad=X&idUsuario=Y
const MaintenanceAPI = {
  listarTodos:        (filtro)     => apiFetch('GET',  `${API.MAINTENANCE}/api/mantenimientos${filtro ? '?resultado='+filtro : ''}`),
  listarInspecciones: ()           => apiFetch('GET',  `${API.MAINTENANCE}/api/inspecciones`),
  getById:            (id)         => apiFetch('GET',  `${API.MAINTENANCE}/api/mantenimientos/${id}`),
  crear:              (d)          => apiFetch('POST', `${API.MAINTENANCE}/api/mantenimientos/crear`, d),
  // ⚠️ terminar es POST, no PUT; y va en /terminar no /{id}/finalizar
  terminar:           (idMnt, idEmp, obs) => apiFetch('POST', `${API.MAINTENANCE}/api/mantenimientos/terminar`, { idMantenimiento: idMnt, idEmpleado: idEmp, observaciones: obs }),
  solicitarRepuesto:  (idMnt, idEmp, idRep, cant) => apiFetch('POST', `${API.MAINTENANCE}/api/mantenimientos/agregar-repuesto`, { idMantenimiento: idMnt, idEmpleado: idEmp, idRepuesto: idRep, cantidad: cant }),
  // Novedades
  listarNovedades:    (idUsuario)  => apiFetch('GET',    `${API.MAINTENANCE}/api/novedades?idUsuario=${idUsuario}`),
  crearNovedad:       (d)          => apiFetch('POST',   `${API.MAINTENANCE}/api/novedades`, d),
  editarNovedad:      (d)          => apiFetch('PUT',    `${API.MAINTENANCE}/api/novedades`, d),
  // ⚠️ DELETE usa query params, no path param
  eliminarNovedad:    (idNovedad, idUsuario) => apiFetch('DELETE', `${API.MAINTENANCE}/api/novedades?idNovedad=${idNovedad}&idUsuario=${idUsuario}`)
};

// ── Warehouse Service ─────────────────────────────────────────
// GET   /warehouse/api/warehouse/parts             → lista repuestos (filtros opcionales)
// GET   /warehouse/api/warehouse/parts/{id}        → detalle repuesto
// GET   /warehouse/api/warehouse/parts/search?query=X  ⚠️ "query" no "q"
// GET   /warehouse/api/warehouse/parts/demand?from=&to= → demanda
// GET   /warehouse/api/warehouse/stock/alerts      → alertas de stock mínimo
// PATCH /warehouse/api/warehouse/stock/alerts/{id}/resolve
// GET   /warehouse/api/warehouse/orders?status=X   → pedidos por estado
// GET   /warehouse/api/warehouse/orders/mechanic/{id}
// POST  /warehouse/api/warehouse/orders/deliver    → entregar repuesto
// GET   /warehouse/api/warehouse/reports/*         → reportes
const WarehouseAPI = {
  listarRepuestos:  (p={})  => apiFetch('GET',   `${API.WAREHOUSE}/api/warehouse/parts${_q(p)}`),
  getRepuesto:      (id)    => apiFetch('GET',   `${API.WAREHOUSE}/api/warehouse/parts/${id}`),
  // ⚠️ parámetro es "query" no "q"
  buscar:           (q)     => apiFetch('GET',   `${API.WAREHOUSE}/api/warehouse/parts/search?query=${encodeURIComponent(q)}`),
  listarAlertas:    ()      => apiFetch('GET',   `${API.WAREHOUSE}/api/warehouse/stock/alerts`),
  resolverAlerta:   (id)    => apiFetch('PATCH', `${API.WAREHOUSE}/api/warehouse/stock/alerts/${id}/resolve`, {}),
  registrarEntrega: (d)     => apiFetch('POST',  `${API.WAREHOUSE}/api/warehouse/orders/deliver`, d),
  listarPedidos:    (status)=> apiFetch('GET',   `${API.WAREHOUSE}/api/warehouse/orders${status ? '?status='+status : ''}`),
  pedidosPorMecanico:(mId)  => apiFetch('GET',   `${API.WAREHOUSE}/api/warehouse/orders/mechanic/${mId}`)
};

// ── Review Service ────────────────────────────────────────────
// GET  /review-service/api/reviews     → listar reseñas
// POST /review-service/api/reviews     → body: { userId, role, rentalId, rating, comment }
// GET  /review-service/api/novelties   → listar novedades (todas)
// POST /review-service/api/novelties   → body: { userId, role, title, description }
// ⚠️ review-service NO tiene PUT, DELETE por ID — solo GET y POST
const ReviewAPI = {
  listarResenas:   ()    => apiFetch('GET',  `${API.REVIEW}/api/reviews`),
  crearResena:     (d)   => apiFetch('POST', `${API.REVIEW}/api/reviews`, d),
  listarNovedades: ()    => apiFetch('GET',  `${API.REVIEW}/api/novelties`),
  crearNovedad: (d) => apiFetch('POST', `${API.REVIEW}/api/novelties`, {
  userId:      d.idUsuario || d.userId,
  role:        d.tipoUsuario || d.role,
  title:       d.titulo || d.title,
  description: d.descripcion || d.description
  })
};

// ── Notification Service ──────────────────────────────────────
// GET  /notification/api/alerts
// GET  /notification/api/alerts/{id}
// POST /notification/api/alerts
// PUT  /notification/api/alerts/{id}/resolve
// POST /notification/api/notifications
// GET  /notification/api/notifications/{id}
const NotificationAPI = {
  listarAlertas:  ()    => apiFetch('GET',  `${API.NOTIFICATION}/api/alerts`),
  crearAlerta:    (d)   => apiFetch('POST', `${API.NOTIFICATION}/api/alerts`, d),
  resolverAlerta: (id)  => apiFetch('PUT',  `${API.NOTIFICATION}/api/alerts/${id}/resolve`, {}),
  enviar:         (d)   => apiFetch('POST', `${API.NOTIFICATION}/api/notifications`, d)
};

// ── Report Service ────────────────────────────────────────────
// GET /report-service/api/reports/{tipo}?from=YYYY-MM-DD&to=YYYY-MM-DD
// Tipos disponibles: bike-demand | active-owners | mechanic-productivity
//                    active-clients | inventory | reviews
// ⚠️ NO existen: delivery-ratings, active-renters
const ReportAPI = {
  demandaBicicletas:      (s, e) => apiFetch('GET', `${API.REPORT}/api/reports/bike-demand?from=${s}&to=${e}`),
  arrendadoresActivos:    (s, e) => apiFetch('GET', `${API.REPORT}/api/reports/active-owners?from=${s}&to=${e}`),
  productividadMecanicos: (s, e) => apiFetch('GET', `${API.REPORT}/api/reports/mechanic-productivity?from=${s}&to=${e}`),
  clientesActivos:        (s, e) => apiFetch('GET', `${API.REPORT}/api/reports/active-clients?from=${s}&to=${e}`),
  inventario:             (s, e) => apiFetch('GET', `${API.REPORT}/api/reports/inventory?from=${s}&to=${e}`),
  resenas:                (s, e) => apiFetch('GET', `${API.REPORT}/api/reports/reviews?from=${s}&to=${e}`)
};
