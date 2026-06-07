package com.bikeshare.reservation.presentation;

import com.bikeshare.reservation.model.Reservation;
import com.bikeshare.reservation.service.ReservationService;
import com.bikeshare.reservation.service.ServiceException;
import com.bikeshare.reservation.util.JsonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/reservations/*")
public class ReservationServlet extends HttpServlet {

    private final ReservationService service = new ReservationService();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        setCors(res);
        res.setStatus(HttpServletResponse.SC_OK);
    }

    private void setCors(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    @Override
protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    setCors(res);
    try {
        Map<String, Object> body = JsonUtil.readBody(req);

        int idCliente   = Integer.parseInt(body.get("idCliente").toString());
        int idBicicleta = Integer.parseInt(body.get("idBicicleta").toString());
        LocalDateTime fechaInicio = LocalDateTime.parse(body.get("fechaInicio").toString());
        LocalDateTime fechaFin    = LocalDateTime.parse(body.get("fechaFin").toString());
        Integer creadoPor = body.get("creadoPor") != null
                ? Integer.parseInt(body.get("creadoPor").toString()) : null;

        // Campos opcionales de pago
        String cardToken   = body.get("cardToken") != null
                ? body.get("cardToken").toString() : null;
        String clientEmail = body.get("clientEmail") != null
                ? body.get("clientEmail").toString() : null;
        long anticipo = body.get("anticipo") != null
                ? Long.parseLong(body.get("anticipo").toString()) : 0;

        Reservation created = service.createReservation(
            idCliente, idBicicleta, fechaInicio, fechaFin,
            creadoPor, cardToken, clientEmail, anticipo
        );
        JsonUtil.writeJson(res, 201, JsonUtil.ok("Reserva creada exitosamente", created));

    } catch (ServiceException e) {
        JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
    } catch (SQLException e) {
        JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
    } catch (DateTimeParseException | NumberFormatException | NullPointerException e) {
        JsonUtil.writeError(res, 400, "Datos invalidos. Se esperan: idCliente, idBicicleta, fechaInicio, fechaFin");
    }
}

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                JsonUtil.writeError(res, 400, "Ruta no valida");
                return;
            }

            // GET /api/reservations/active  (RQ-18)
            if (pathInfo.equals("/active")) {
                List<Reservation> activas = service.getReservasActivas();
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Reservas activas: " + activas.size(), activas));
                return;
            }

            // GET /api/reservations/client/{idCliente}  (RQ-43)
            if (pathInfo.startsWith("/client/")) {
                int idCliente = Integer.parseInt(pathInfo.substring("/client/".length()));
                List<Reservation> historial = service.getHistorialCliente(idCliente);
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Historial del cliente", historial));
                return;
            }

            // GET /api/reservations/{id}
            int id = Integer.parseInt(pathInfo.substring(1));
            Reservation r = service.getById(id);
            JsonUtil.writeJson(res, 200, JsonUtil.ok("Reserva encontrada", r));

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException e) {
            JsonUtil.writeError(res, 400, "ID invalido");
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String pathInfo = req.getPathInfo(); // /201/convert
        try {
            String[] parts = pathInfo.substring(1).split("/");
            int idReserva = Integer.parseInt(parts[0]);
            String accion = parts.length > 1 ? parts[1] : "";

            if ("convert".equals(accion)) {
                // Cambia estado a "Convertida" en tu repositorio
                service.convertirReserva(idReserva);
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Reserva convertida a alquiler", null));
            } else {
                JsonUtil.writeError(res, 400, "Accion no reconocida");
            }
        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException e) {
            JsonUtil.writeError(res, 400, "ID invalido");
        }
    }
    @Override
protected void doPatch(HttpServletRequest req, HttpServletResponse res) throws IOException {
    setCors(res);
    String pathInfo = req.getPathInfo();

    try {
        if (pathInfo == null) {
            JsonUtil.writeError(res, 400, "Ruta invalida");
            return;
        }

        // PATCH /api/reservations/{id}/payment-confirmed
        if (pathInfo.endsWith("/payment-confirmed")) {
            String idStr = pathInfo.replace("/payment-confirmed", "").substring(1);
            int idReserva = Integer.parseInt(idStr);
            Reservation r = service.getById(idReserva);
            // Confirmar pago: se marca la reserva como Confirmada
            // (ya existía como Activa, ahora queda con pago verificado)
            // Puedes usar un nuevo estado o simplemente registrar en log
            // Por ahora actualizamos un campo de observación via el repo
            System.out.println("Pago confirmado para reserva #" + idReserva);
            JsonUtil.writeJson(res, 200,
                JsonUtil.ok("Pago de reserva confirmado", null));
            return;
        }

        // PATCH /api/reservations/{id}/payment-failed
        if (pathInfo.endsWith("/payment-failed")) {
            String idStr = pathInfo.replace("/payment-failed", "").substring(1);
            int idReserva = Integer.parseInt(idStr);
            // Si el pago falló, cancelamos la reserva automáticamente
            service.cancelarPorAdmin(idReserva,
                "Pago del anticipo rechazado por la pasarela de pago", null);
            System.out.println("Pago fallido para reserva #" + idReserva + " - cancelada automaticamente");
            JsonUtil.writeJson(res, 200,
                JsonUtil.ok("Reserva cancelada por fallo de pago", null));
            return;
        }

        JsonUtil.writeError(res, 404, "Ruta no encontrada");

    } catch (ServiceException e) {
        JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
    } catch (Exception e) {
        JsonUtil.writeError(res, 500, "Error interno: " + e.getMessage());
    }
}
}