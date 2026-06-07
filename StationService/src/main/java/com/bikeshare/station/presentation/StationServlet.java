package com.bikeshare.station.presentation;

import com.bikeshare.station.model.*;
import com.bikeshare.station.service.StationService;
import com.bikeshare.station.util.JsonUtil;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

public class StationServlet extends HttpServlet {

    private final StationService service = new StationService();

    private void writeJson(HttpServletResponse res, int status, Object body)
            throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();
        out.print(JsonUtil.toJson(body));
        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        String path = req.getPathInfo();

        try {
            // GET /api/stations/active
            if ("/active".equals(path)) {
                writeJson(res, 200, ApiResponse.ok(service.findAllActive()));
                return;
            }

            // GET /api/stations/nearby?lat=&lng=&radius=
            if ("/nearby".equals(path)) {
                double lat    = Double.parseDouble(req.getParameter("lat"));
                double lng    = Double.parseDouble(req.getParameter("lng"));
                double radius = req.getParameter("radius") != null
                                ? Double.parseDouble(req.getParameter("radius")) : 5.0;
                writeJson(res, 200, ApiResponse.ok(service.findNearby(lat, lng, radius)));
                return;
            }

            // GET /api/stations/{id}/availability  o  /capacity
            if (path != null && path.matches("/\\d+/(availability|capacity)")) {
                String[] parts = path.split("/");
                Integer id = Integer.parseInt(parts[1]);
                writeJson(res, 200, ApiResponse.ok(service.getAvailability(id)));
                return;
            }

            // GET /api/stations/{id}
            if (path != null && path.matches("/\\d+")) {
                Integer id = Integer.parseInt(path.substring(1));
                writeJson(res, 200, ApiResponse.ok(service.findById(id)));
                return;
            }

            // GET /api/stations
            writeJson(res, 200, ApiResponse.ok(service.findAll()));

        } catch (NumberFormatException e) {
            writeJson(res, 400, ApiResponse.error("Parámetros inválidos", 400));
        } catch (IllegalArgumentException e) {
            writeJson(res, 404, ApiResponse.error(e.getMessage(), 404));
        } catch (SQLException e) {
            writeJson(res, 500, ApiResponse.error("Error de base de datos: " + e.getMessage(), 500));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        try {
            String body = new String(req.getInputStream().readAllBytes());
            StationRequestDTO dto = JsonUtil.fromJson(body, StationRequestDTO.class);
            writeJson(res, 201, ApiResponse.created(service.create(dto)));
        } catch (IllegalArgumentException e) {
            writeJson(res, 400, ApiResponse.error(e.getMessage(), 400));
        } catch (SQLException e) {
            writeJson(res, 500, ApiResponse.error("Error de base de datos: " + e.getMessage(), 500));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        String path = req.getPathInfo();
        if (path == null || !path.matches("/\\d+")) {
            writeJson(res, 400, ApiResponse.error("ID requerido", 400));
            return;
        }
        try {
            Integer id = Integer.parseInt(path.substring(1));
            String body = new String(req.getInputStream().readAllBytes());
            StationRequestDTO dto = JsonUtil.fromJson(body, StationRequestDTO.class);
            writeJson(res, 200, ApiResponse.ok("Actualizado", service.update(id, dto)));
        } catch (IllegalArgumentException e) {
            writeJson(res, 404, ApiResponse.error(e.getMessage(), 404));
        } catch (SQLException e) {
            writeJson(res, 500, ApiResponse.error("Error de base de datos: " + e.getMessage(), 500));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        String path = req.getPathInfo();
        if (path == null || !path.matches("/\\d+")) {
            writeJson(res, 400, ApiResponse.error("ID requerido", 400));
            return;
        }
        try {
            Integer id = Integer.parseInt(path.substring(1));
            boolean deleted = service.delete(id);
            if (deleted) writeJson(res, 200, ApiResponse.ok("Estación eliminada", null));
            else writeJson(res, 404, ApiResponse.error("Estación no encontrada", 404));
        } catch (SQLException e) {
            writeJson(res, 500, ApiResponse.error("Error de base de datos: " + e.getMessage(), 500));
        }
    }
}