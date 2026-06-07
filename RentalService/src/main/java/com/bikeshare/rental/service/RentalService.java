/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.service;

/**
 *
 * @author bnuevo
 */


import com.bikeshare.rental.model.DetalleServicio;
import com.bikeshare.rental.model.Domicilio;
import com.bikeshare.rental.model.Factura;
import com.bikeshare.rental.model.Servicio;
import com.bikeshare.rental.repository.RentalRepository;
import com.bikeshare.reservation.client.BikeServiceClient;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class RentalService {

    private final RentalRepository repository = new RentalRepository();

    // RQ-45: Crear alquiler
    public Servicio crearAlquiler(int idCliente, Integer idEmpleado, int idBicicleta,
                               int idPrecioTarifa, Integer idReserva,
                               boolean conDomicilio, String direccion, Integer creadoPor)
        throws ServiceException, SQLException {

    if (idCliente <= 0 || idBicicleta <= 0)
    throw new ServiceException("idCliente e idBicicleta son requeridos", 400);
    // Verificar reserva si viene con idReserva
    if (idReserva != null) {
        try {
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                new java.net.URL("http://localhost:8080/ReservationService/api/reservations/" + idReserva)
                    .openConnection();
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            if (code == 404) throw new ServiceException("La reserva no existe", 404);
            conn.disconnect();
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("Error consultando reserva: " + e.getMessage());
        }
    }

    Servicio s = new Servicio();
    s.setIdUsuarioCliente(idCliente);
    if (idEmpleado != null && idEmpleado > 0) s.setIdEmpleado(idEmpleado);
    s.setIdBicicleta(idBicicleta);
    s.setTipoServicio(conDomicilio ? "Domicilio" : "Alquiler");
    s.setFechaInicio(LocalDateTime.now());
    s.setEstado("Activo");
    s.setIdPrecioTarifa(idPrecioTarifa);
    s.setIdReserva(idReserva);
    s.setCreadoPor(creadoPor);

    Servicio creado = repository.create(s);

    // ── NUEVO: bici pasa a Ocupada en Bike Service ──
    new BikeServiceClient().cambiarEstado(idBicicleta, "Ocupada", idCliente);

    // Marcar reserva como convertida
    if (idReserva != null) {
        try {
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                new java.net.URL("http://localhost:8081/ReservationService/api/reservations/" + idReserva + "/convert")
                    .openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.getOutputStream().write("{}".getBytes());
            conn.getResponseCode();
            conn.disconnect();
        } catch (Exception e) {
            System.err.println("No se pudo notificar al ReservationService: " + e.getMessage());
        }
    }

    if (conDomicilio) {
        if (direccion == null || direccion.isBlank())
            throw new ServiceException("La direccion de domicilio es requerida", 400);
        Domicilio dom = new Domicilio();
        dom.setIdServicio(creado.getIdServicio());
        dom.setDireccion(direccion);
        dom.setEstado("Pendiente");
        repository.createDomicilio(dom);
        creado.setDomicilio(dom);
    }

    return creado;
}

    // RQ-39: Registrar devolución
    public Servicio registrarDevolucion(int idServicio, int idCliente)
        throws ServiceException, SQLException {

    Servicio s = repository.findById(idServicio);
    if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
    if (!s.getIdUsuarioCliente().equals(idCliente))
        throw new ServiceException("No tienes permiso para esta accion", 403);
    if (!"Activo".equals(s.getEstado()))
        throw new ServiceException("El alquiler no esta activo", 400);

    repository.registrarDevolucion(idServicio);

    // ── NUEVO: bici vuelve a Disponible en Bike Service ──
    new BikeServiceClient().cambiarEstado(s.getIdBicicleta(), "Disponible", idCliente);

    s.setEstado("Finalizado");
    s.setFechaFin(LocalDateTime.now());
    return s;
}

    // RQ-40: Cambiar bicicleta averiada
    public Servicio cambiarBicicleta(int idServicio, int idCliente, int nuevaBicicleta)
        throws ServiceException, SQLException {

    Servicio s = repository.findById(idServicio);
    if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
    if (!s.getIdUsuarioCliente().equals(idCliente))
        throw new ServiceException("No tienes permiso para esta accion", 403);
    if (!"Activo".equals(s.getEstado()))
        throw new ServiceException("Solo se puede cambiar bicicleta en alquileres activos", 400);

    int biciViejaId = s.getIdBicicleta();

    repository.cambiarBicicleta(idServicio, nuevaBicicleta);

    // ── NUEVO: bici vieja → En mantenimiento, bici nueva → Ocupada ──
    BikeServiceClient bikeClient = new BikeServiceClient();
    bikeClient.cambiarEstado(biciViejaId, "En mantenimiento", idCliente);
    bikeClient.cambiarEstado(nuevaBicicleta, "Ocupada", idCliente);

    s.setIdBicicleta(nuevaBicicleta);
    return s;
}

    // RQ-47: Cancelar alquiler
    public void cancelarAlquiler(int idServicio, int idCliente)
        throws ServiceException, SQLException {

    Servicio s = repository.findById(idServicio);
    if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
    if (!s.getIdUsuarioCliente().equals(idCliente))
        throw new ServiceException("No tienes permiso para esta accion", 403);
    if ("Cancelado".equals(s.getEstado()) || "Finalizado".equals(s.getEstado()))
        throw new ServiceException("El alquiler ya no puede cancelarse", 400);

    repository.updateEstado(idServicio, "Cancelado");

    // ── NUEVO: bici vuelve a Disponible en Bike Service ──
    new BikeServiceClient().cambiarEstado(s.getIdBicicleta(), "Disponible", idCliente);
}

    // RQ-48: Agregar accesorio al alquiler
    public DetalleServicio agregarAccesorio(int idServicio, int idCliente,
                                             int idAccesorio, int cantidad, int precioUnitario)
            throws ServiceException, SQLException {

        Servicio s = repository.findById(idServicio);
        if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
        if (!s.getIdUsuarioCliente().equals(idCliente))
            throw new ServiceException("No tienes permiso para esta accion", 403);
        if (!"Activo".equals(s.getEstado()))
            throw new ServiceException("Solo puedes agregar accesorios a alquileres activos", 400);

        DetalleServicio d = new DetalleServicio(idServicio, idAccesorio, cantidad, precioUnitario);
        return repository.addAccesorio(d);
    }

    // RQ-49: Solicitar domicilio
    public Domicilio solicitarDomicilio(int idServicio, int idCliente, String direccion)
            throws ServiceException, SQLException {

        Servicio s = repository.findById(idServicio);
        if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
        if (!s.getIdUsuarioCliente().equals(idCliente))
            throw new ServiceException("No tienes permiso para esta accion", 403);
        if (!"Activo".equals(s.getEstado()))
            throw new ServiceException("Solo puedes solicitar domicilio en alquileres activos", 400);
        if (s.getDomicilio() != null)
            throw new ServiceException("Este alquiler ya tiene un domicilio asignado", 400);
        if (direccion == null || direccion.isBlank())
            throw new ServiceException("La direccion es requerida", 400);

        Domicilio dom = new Domicilio();
        dom.setIdServicio(idServicio);
        dom.setDireccion(direccion);
        dom.setEstado("Pendiente");
        return repository.createDomicilio(dom);
    }

    // RQ-46: Pagar alquiler
    public Factura pagarAlquiler(int idServicio, int idCliente,
                                  String metodoPago, BigDecimal total, Integer idPromocion)
            throws ServiceException, SQLException {

        Servicio s = repository.findById(idServicio);
        if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
        if (!s.getIdUsuarioCliente().equals(idCliente))
            throw new ServiceException("No tienes permiso para esta accion", 403);
        if (metodoPago == null || metodoPago.isBlank())
            throw new ServiceException("El metodo de pago es requerido", 400);
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0)
            throw new ServiceException("El total debe ser mayor a 0", 400);

        Factura f = new Factura();
        f.setIdServicio(idServicio);
        f.setMetodoPago(metodoPago);
        f.setTotal(total);
        f.setIdPromocion(idPromocion);
        f.setEstado("Pagada");
        return repository.createFactura(f);
    }

    // RQ-31: Listar alquileres activos (Admin)
    public List<Servicio> getAlquileresActivos() throws SQLException {
        return repository.findAllActive();
    }

    public Servicio getById(int id) throws ServiceException, SQLException {
        Servicio s = repository.findById(id);
        if (s == null) throw new ServiceException("Alquiler no encontrado", 404);
        return s;
    }
    
    public List<java.util.Map<String, Object>> getDemandByBike(String from, String to) throws SQLException {
        return repository.getDemandByBike(from, to);
    }

    public List<java.util.Map<String, Object>> getTopClients(String from, String to, int limit) throws SQLException {
        return repository.getTopClients(from, to, limit);
    }
    
    
}
