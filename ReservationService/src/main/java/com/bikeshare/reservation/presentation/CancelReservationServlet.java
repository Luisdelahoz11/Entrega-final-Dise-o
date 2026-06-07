package com.bikeshare.reservation.presentation;

import com.bikeshare.reservation.service.ReservationService;
import com.bikeshare.reservation.service.ServiceException;
import com.bikeshare.reservation.util.JsonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/reservations-cancel/*")
public class CancelReservationServlet extends HttpServlet {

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

    // DELETE /api/reservations-cancel/{id}?idCliente=X  (RQ-42)
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                JsonUtil.writeError(res, 400, "ID de reserva requerido");
                return;
            }
            int idReserva = Integer.parseInt(pathInfo.substring(1));

            String clienteParam = req.getParameter("idCliente");
            if (clienteParam == null) {
                JsonUtil.writeError(res, 400, "Parametro idCliente requerido");
                return;
            }
            int idCliente = Integer.parseInt(clienteParam);

            service.cancelarPorCliente(idReserva, idCliente);
            JsonUtil.writeJson(res, 200, JsonUtil.ok("Reserva cancelada exitosamente", null));

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException e) {
            JsonUtil.writeError(res, 400, "ID invalido");
        }
    }

    // PUT /api/reservations-cancel/{id}  (RQ-19)
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                JsonUtil.writeError(res, 400, "ID de reserva requerido");
                return;
            }
            int idReserva = Integer.parseInt(pathInfo.substring(1));

            Map<String, Object> body = JsonUtil.readBody(req);
            String descripcion = body.get("descripcionCancelacion") != null
                    ? body.get("descripcionCancelacion").toString() : null;
            Integer idEmpleado = body.get("idEmpleado") != null
                    ? Integer.parseInt(body.get("idEmpleado").toString()) : null;

            service.cancelarPorAdmin(idReserva, descripcion, idEmpleado);
            JsonUtil.writeJson(res, 200, JsonUtil.ok("Reserva cancelada por el administrador", null));

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException e) {
            JsonUtil.writeError(res, 400, "ID invalido");
        }
    }
}