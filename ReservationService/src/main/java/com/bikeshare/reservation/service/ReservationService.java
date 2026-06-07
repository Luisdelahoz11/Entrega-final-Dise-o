package com.bikeshare.reservation.service;

import com.bikeshare.reservation.client.BikeServiceClient;
import com.bikeshare.reservation.client.PaymentServiceClient;
import com.bikeshare.reservation.model.Reservation;
import com.bikeshare.reservation.model.ReservationAccessory;
import com.bikeshare.reservation.repository.ReservationRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationService {

    private final ReservationRepository repository = new ReservationRepository();

    
    // RQ-41: Crear reserva
    public Reservation createReservation(int idCliente, int idBicicleta,
            LocalDateTime fechaInicio, LocalDateTime fechaFin,
            Integer creadoPor,
            String cardToken, String clientEmail, long anticipo)
            throws ServiceException, SQLException {

        if (fechaInicio == null || fechaFin == null) {
            throw new ServiceException("Las fechas son requeridas", 400);
        }
        if (!fechaFin.isAfter(fechaInicio)) {
            throw new ServiceException("La fecha fin debe ser posterior a la fecha inicio", 400);
        }
        if (fechaInicio.isBefore(LocalDateTime.now())) {
            throw new ServiceException("No se puede reservar en fechas pasadas", 400);
        }

        // Verificar en Bike Service
        try {
            new BikeServiceClient().verificarDisponibilidadParaReserva(idBicicleta);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage(), 400);
        } catch (IllegalStateException e) {
            throw new ServiceException(e.getMessage(), 503);
        }

        // Verificar conflicto de fechas local
        if (repository.hasConflict(idBicicleta, fechaInicio, fechaFin)) {
            throw new ServiceException("La bicicleta no está disponible en esas fechas", 409);
        }

        // Crear reserva
        Reservation r = new Reservation();
        r.setIdUsuarioCliente(idCliente);
        r.setIdBicicleta(idBicicleta);
        r.setFechaInicio(fechaInicio);
        r.setFechaFin(fechaFin);
        r.setEstado("Activa");
        r.setCreadoPor(creadoPor);
        Reservation creada = repository.create(r);

        // ── Si viene con anticipo, llamar al Payment Service ──
        if (cardToken != null && !cardToken.isBlank() && anticipo > 0) {
            String referencia = "res_" + creada.getIdReserva();
            new PaymentServiceClient().cobrarAnticipo(
                    cardToken,
                    clientEmail,
                    String.valueOf(idCliente),
                    anticipo,
                    referencia
            );
        }
        // ─────────────────────────────────────────────────────

        return creada;
    }

    // RQ-42: Cancelar reserva (cliente)
    public void cancelarPorCliente(int idReserva, int idCliente)
            throws ServiceException, SQLException {

        Reservation r = repository.findById(idReserva);
        if (r == null) {
            throw new ServiceException("Reserva no encontrada", 404);
        }
        if (!r.getIdUsuarioCliente().equals(idCliente)) {
            throw new ServiceException("No tienes permiso para cancelar esta reserva", 403);
        }
        if ("Cancelada".equals(r.getEstado()) || "Completada".equals(r.getEstado())) {
            throw new ServiceException("La reserva ya no puede cancelarse", 400);
        }

        repository.updateEstado(idReserva, "Cancelada", "Cancelada por el cliente", null);
    }

    // RQ-43: Historial del cliente
    public List<Reservation> getHistorialCliente(int idCliente) throws SQLException {
        return repository.findByClienteId(idCliente);
    }

    // RQ-44: Agregar accesorio
    public ReservationAccessory agregarAccesorio(int idReserva, int idCliente,
            String nombreAccesorio, int cantidad)
            throws ServiceException, SQLException {

        Reservation r = repository.findById(idReserva);
        if (r == null) {
            throw new ServiceException("Reserva no encontrada", 404);
        }
        if (!r.getIdUsuarioCliente().equals(idCliente)) {
            throw new ServiceException("No tienes permiso para modificar esta reserva", 403);
        }
        if (!"Activa".equals(r.getEstado())) {
            throw new ServiceException("Solo puedes agregar accesorios a reservas activas", 400);
        }
        if (nombreAccesorio == null || nombreAccesorio.isBlank()) {
            throw new ServiceException("El nombre del accesorio es requerido", 400);
        }
        if (cantidad <= 0) {
            throw new ServiceException("La cantidad debe ser mayor a 0", 400);
        }

        ReservationAccessory acc = new ReservationAccessory(idReserva, nombreAccesorio, cantidad);
        return repository.addAccesorio(acc);
    }

    // RQ-18: Listar activas (Admin)
    public List<Reservation> getReservasActivas() throws SQLException {
        return repository.findAllActive();
    }

    // RQ-19: Cancelar con descripción (Admin)
    public void cancelarPorAdmin(int idReserva, String descripcion, Integer idEmpleado)
            throws ServiceException, SQLException {

        Reservation r = repository.findById(idReserva);
        if (r == null) {
            throw new ServiceException("Reserva no encontrada", 404);
        }
        if ("Cancelada".equals(r.getEstado()) || "Completada".equals(r.getEstado())) {
            throw new ServiceException("La reserva ya no puede cancelarse", 400);
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new ServiceException("Debes proporcionar una descripción de cancelación", 400);
        }

        repository.updateEstado(idReserva, "Cancelada", descripcion, idEmpleado);
    }

    public Reservation getById(int id) throws ServiceException, SQLException {
        Reservation r = repository.findById(id);
        if (r == null) {
            throw new ServiceException("Reserva no encontrada", 404);
        }
        return r;
    }

    public void convertirReserva(int idReserva) throws ServiceException, SQLException {
        Reservation r = repository.findById(idReserva);
        if (r == null) {
            throw new ServiceException("Reserva no encontrada", 404);
        }
        if (!"Activa".equals(r.getEstado()) && !"Confirmada".equals(r.getEstado())) {
            throw new ServiceException("La reserva no puede convertirse en este estado", 400);
        }
        repository.updateEstado(idReserva, "Convertida", "Convertida a alquiler activo", null);
    }
}
