package delivery.presentation;

import delivery.dto.DeliveryResponseDto;
import delivery.exception.ApiException;
import delivery.model.Delivery;
import delivery.model.Rider;
import delivery.service.DeliveryService;
import delivery.util.JsonUtil;
import delivery.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Jakarta Servlet MVC Controller para el Delivery Service.
 *
 * Rutas:
 *   POST   /api/deliveries                       → Crear entrega
 *   PUT    /api/deliveries/{id}/assign           → Asignar repartidor
 *   PUT    /api/deliveries/{id}/status           → Cambiar estado
 *   GET    /api/deliveries?rider_id={id}         → Entregas por repartidor
 *   GET    /api/deliveries/history?rider_id={id} → Historial completadas
 *   GET    /api/deliveries/riders/inactive       → Repartidores inactivos
 *   GET    /api/deliveries/{id}                  → Detalle de entrega
 */
@WebServlet(name = "DeliveryServlet", urlPatterns = {"/api/deliveries", "/api/deliveries/*"})
public class DeliveryServlet extends HttpServlet {

    private DeliveryService deliveryService;

    @Override
    public void init() throws ServletException {
        this.deliveryService = new DeliveryService();
    }

    // ── POST /api/deliveries ──────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setupHeaders(resp);
        if (!isAuthorized(req, resp)) return;

        String body = JsonUtil.readBody(req);
        if (body == null || body.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo de la petición está vacío");
            return;
        }
        try {
            Delivery input = JsonUtil.GSON.fromJson(body, Delivery.class);
            DeliveryResponseDto created = deliveryService.createDelivery(input);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_CREATED, created);
        } catch (ApiException e) {
            JsonUtil.writeError(resp, e.getHttpStatus(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    // ── PUT /api/deliveries/{id}/assign  |  /status ───────────────────────────

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setupHeaders(resp);
        if (!isAuthorized(req, resp)) return;

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                "Se requiere /{delivery_id}/assign o /{delivery_id}/status");
            return;
        }

        String[] parts = pathInfo.split("/");
        if (parts.length < 3) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                "URL inválida. Formato: /{delivery_id}/{accion}");
            return;
        }

        String deliveryId = parts[1];
        String action = parts[2];
        String body = JsonUtil.readBody(req);

        try {
            if ("assign".equalsIgnoreCase(action)) {
                handleAssign(resp, deliveryId, body);
            } else if ("status".equalsIgnoreCase(action)) {
                handleStatusUpdate(resp, deliveryId, body);
            } else {
                JsonUtil.writeError(resp, HttpServletResponse.SC_NOT_FOUND,
                    "Acción no reconocida: " + action);
            }
        } catch (ApiException e) {
            JsonUtil.writeError(resp, e.getHttpStatus(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    private void handleAssign(HttpServletResponse resp, String deliveryId, String body) throws IOException {
        if (body == null || body.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Se requiere {\"rider_id\": \"...\"}");
            return;
        }
        Map<?, ?> payload = JsonUtil.GSON.fromJson(body, Map.class);
        String riderId = (String) payload.get("rider_id");
        if (riderId == null || riderId.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "El campo rider_id es obligatorio");
            return;
        }
        DeliveryResponseDto updated = deliveryService.assignRider(deliveryId, riderId);
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, updated);
    }

    private void handleStatusUpdate(HttpServletResponse resp, String deliveryId, String body) throws IOException {
        if (body == null || body.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Se requiere {\"status\": \"...\"}");
            return;
        }
        Map<?, ?> payload = JsonUtil.GSON.fromJson(body, Map.class);
        String newStatus = (String) payload.get("status");
        if (newStatus == null || newStatus.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "El campo status es obligatorio");
            return;
        }
        DeliveryResponseDto updated = deliveryService.updateStatus(deliveryId, newStatus.toUpperCase());
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, updated);
    }

    // ── GET ───────────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setupHeaders(resp);
        if (!isAuthorized(req, resp)) return;

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                handleListByRider(req, resp);

            } else if (pathInfo.equals("/history")) {
                handleHistory(req, resp);

            } else if (pathInfo.equals("/riders/inactive")) {
                handleInactiveRiders(req, resp);

            } else {
                String deliveryId = pathInfo.substring(1);
                DeliveryResponseDto delivery = deliveryService.getDelivery(deliveryId);
                JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, delivery);
            }
        } catch (ApiException e) {
            JsonUtil.writeError(resp, e.getHttpStatus(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor");
        }
    }

    private void handleListByRider(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String riderId = req.getParameter("rider_id");
        if (riderId == null || riderId.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Parámetro rider_id es requerido");
            return;
        }
        List<Delivery> deliveries = deliveryService.getDeliveriesByRider(riderId);
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
            Map.of("rider_id", riderId, "total", deliveries.size(), "deliveries", deliveries));
    }

    private void handleHistory(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String riderId = req.getParameter("rider_id");
        if (riderId == null || riderId.isBlank()) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Parámetro rider_id es requerido");
            return;
        }
        List<Delivery> history = deliveryService.getCompletedByRider(riderId);
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
            Map.of("rider_id", riderId, "total_completed", history.size(), "history", history));
    }

    private void handleInactiveRiders(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int days = 7;
        String daysParam = req.getParameter("days");
        if (daysParam != null && !daysParam.isBlank()) {
            try { days = Integer.parseInt(daysParam); } catch (NumberFormatException ignored) {}
        }
        List<Rider> inactive = deliveryService.getInactiveRiders(days);
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
            Map.of("inactive_since_days", days, "total", inactive.size(), "riders", inactive));
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
    	setupHeaders(resp);
    	resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    	resp.setStatus(204);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void setupHeaders(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
    }

    private boolean isAuthorized(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Token ausente o inválido.");
            return false;
        }
        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            JsonUtil.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Firma JWT inválida o expirada.");
            return false;
        }
        return true;
    }
}
