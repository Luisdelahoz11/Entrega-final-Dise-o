/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.rental.presentation;

/**
 *
 * @author bnuevo
 */
import com.bikeshare.rental.model.Servicio;
import com.bikeshare.rental.service.RentalService;
import com.bikeshare.rental.service.ServiceException;
import com.bikeshare.rental.util.JsonUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/rentals/*")
public class RentalServlet extends HttpServlet {

    private final RentalService service = new RentalService();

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

    // POST /api/rentals  → crear alquiler (RQ-45)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        try {
            Map<String, Object> body = JsonUtil.readBody(req);
            int idCliente = Integer.parseInt(body.get("idCliente").toString());
            Integer idEmpleado = body.get("idEmpleado") != null
                    ? Integer.parseInt(body.get("idEmpleado").toString()) : null;
            int idBicicleta = Integer.parseInt(body.get("idBicicleta").toString());
            int idPrecioTarifa = Integer.parseInt(body.get("idPrecioTarifa").toString());
            Integer idReserva = body.get("idReserva") != null
                    ? Integer.parseInt(body.get("idReserva").toString()) : null;
            boolean conDomicilio = body.get("conDomicilio") != null
                    && Boolean.parseBoolean(body.get("conDomicilio").toString());
            String direccion = body.get("direccion") != null
                    ? body.get("direccion").toString() : null;
            Integer creadoPor = body.get("creadoPor") != null
                    ? Integer.parseInt(body.get("creadoPor").toString()) : null;

            Servicio creado = service.crearAlquiler(idCliente, idEmpleado, idBicicleta,
                    idPrecioTarifa, idReserva, conDomicilio, direccion, creadoPor);
            JsonUtil.writeJson(res, 201, JsonUtil.ok("Alquiler creado exitosamente", creado));

        } catch (ServiceException e) {
            JsonUtil.writeError(res, e.getHttpStatus(), e.getMessage());
        } catch (SQLException e) {
            JsonUtil.writeError(res, 500, "Error de base de datos: " + e.getMessage());
        } catch (NumberFormatException | NullPointerException e) {
            JsonUtil.writeError(res, 400, "Datos invalidos");
        }
    }

    // GET /api/rentals/active       → listar activos Admin (RQ-31)
    // GET /api/rentals/{id}         → detalle
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String pathInfo = req.getPathInfo();
        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                JsonUtil.writeError(res, 400, "Ruta no valida");
                return;
            }

            // --- NUEVO: Caso para reporte de demanda ---
            if (pathInfo.equals("/demand")) {
                String from = req.getParameter("from");
                String to = req.getParameter("to");
                List<java.util.Map<String, Object>> data = service.getDemandByBike(from, to);
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Demanda por bicicleta", data));
                return;
            }

            // --- NUEVO: Caso para reporte de clientes ---
            if (pathInfo.equals("/top-clients")) {
                String from = req.getParameter("from");
                String to = req.getParameter("to");
                int limit = req.getParameter("limit") != null ? Integer.parseInt(req.getParameter("limit")) : 50;
                List<java.util.Map<String, Object>> data = service.getTopClients(from, to, limit);
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Clientes mas activos", data));
                return;
            }
            if ("/demand".equals(pathInfo)) {
                String from = req.getParameter("from");
                String to = req.getParameter("to");
                List<Map<String, Object>> data = service.getDemandByBike(from, to);
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Demanda", data));
                return;
            }

            // REPORTE DE TOP CLIENTES (Para report-service)
            if ("/top-clients".equals(pathInfo)) {
                String from = req.getParameter("from");
                String to = req.getParameter("to");
                List<Map<String, Object>> data = service.getTopClients(from, to, 50);
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Top Clients", data));
                return;
            }

            if (pathInfo.equals("/active")) {
                List<Servicio> activos = service.getAlquileresActivos();
                JsonUtil.writeJson(res, 200, JsonUtil.ok("Alquileres activos: " + activos.size(), activos));
                return;
            }

            // Caso detalle por ID (el que ya tenías)
            int id = Integer.parseInt(pathInfo.substring(1));
            Servicio s = service.getById(id);
            JsonUtil.writeJson(res, 200, JsonUtil.ok("Alquiler encontrado", s));

        } catch (Exception e) {
            JsonUtil.writeError(res, 500, "Error: " + e.getMessage());
        }
    }
}
