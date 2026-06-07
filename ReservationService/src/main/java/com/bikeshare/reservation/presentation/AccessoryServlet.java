package com.bikeshare.reservation.presentation;

import com.bikeshare.reservation.model.ReservationAccessory;
import com.bikeshare.reservation.service.ReservationService;
import com.bikeshare.reservation.service.ServiceException;
import com.bikeshare.reservation.util.JsonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/api/reservations-accessories/*")
public class AccessoryServlet extends HttpServlet {

    private final ReservationService service = new ReservationService();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        setCors(res);
        res.setStatus(HttpServletResponse.SC_OK);
    }

    private void setCors(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    // POST /api/reservations-accessories/{idReserva}?idCliente=X  (RQ-44)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        try {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                JsonUtil.writeError(res, 400, "ID de reserva requerido en la URL");
                return;
            }
            int idReserva = Integer.parseInt(pathInfo.substring(1));

            String clienteParam = req.getParameter("idCliente");
            if (clienteParam == null) {
                JsonUtil.writeError(res, 400, "Parametro idCliente requerido");
                return;
            }
            int idCliente = Integer.parseInt(clienteParam);

            Map<String, Object> body = JsonUtil.readBody(req);
            String nombreAccesorio = body.get("nombreAccesorio") != null
                    ? body.get("nombreAccesorio").toString() : null;
            int cantidad = body.get("cantidad") != null
                    ? Integer.parseInt(body.get("cantidad").toString()) : 1;

            ReservationAccessory created = service.agregarAccesorio(idReserva, idCliente, nombreAccesorio, cantidad);
            JsonUtil.writeJson(res, 201, JsonUtil.ok("Accesorio agregado exitosamente", created));

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException e) {
            JsonUtil.writeError(res, 400, "Datos numericos invalidos");
        }
    }
}