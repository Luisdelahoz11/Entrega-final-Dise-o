package warehouse.presentation;

import warehouse.exception.ApiException;
import warehouse.model.PartOrder;
import warehouse.dto.OrderDeliveryDto;
import warehouse.service.OrderService;
import warehouse.util.JsonUtil;
import warehouse.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servlet encargado de la gestión de pedidos y entregas de repuestos para el Taller de Mecánicos.
 */
@WebServlet("/api/warehouse/orders/*")
public class OrderServlet extends HttpServlet {

    private OrderService orderService;

    @Override
    public void init() throws ServletException {
        this.orderService = new OrderService();
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String method = request.getMethod();
        if (method.equalsIgnoreCase("PATCH")) {
            doPatch(request, response);
        } else {
            super.service(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        setupHeaders(response);
        PrintWriter out = response.getWriter();

        if (!isAuthorized(request, response, out)) {
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // GET /api/warehouse/orders/mechanic/{mechanicId}
            if (pathInfo != null && pathInfo.contains("/mechanic/")) {
                String[] segments = pathInfo.split("/");
                // pathInfo viene como /mechanic/{mechanicId} -> ["", "mechanic", "{mechanicId}"]
                if (segments.length >= 3) {
                    String mechanicId = segments[2];
                    List<PartOrder> orders = orderService.historialPorMecanico(mechanicId);
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.toJson(orders));
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Especifique un ID de mecánico válido."));
                }
                return;
            }

            // GET /api/warehouse/orders (Filtro por status opcional)
            if (pathInfo == null || pathInfo.equals("/")) {
                String status = request.getParameter("status");
                List<PartOrder> orders = orderService.listar(status);
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(orders));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(JsonUtil.errorJson("Recurso consultado no válido."));
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error listando órdenes: " + e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        setupHeaders(response);
        PrintWriter out = response.getWriter();

        if (!isAuthorized(request, response, out)) {
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // POST /api/warehouse/orders/deliver
            if (pathInfo != null && pathInfo.equals("/deliver")) {
                String body = readBody(request);
                OrderDeliveryDto dto = JsonUtil.fromJson(body, OrderDeliveryDto.class);

                if (dto == null || dto.getPartId() <= 0 || dto.getQuantity() <= 0) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("El ID de repuesto y la cantidad solicitada son campos obligatorios."));
                    return;
                }

                PartOrder order = orderService.registrarEntrega(
                    dto.getPartId(),
                    dto.getMechanicId(),
                    dto.getMaintenanceId(),
                    dto.getQuantity()
                );
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(JsonUtil.toJson(order));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(JsonUtil.errorJson("Ruta de entrega POST incorrecta."));
            }
        } catch (ApiException e) {
            response.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error registrando entrega: " + e.getMessage()));
        }
    }

    protected void doPatch(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        setupHeaders(response);
        PrintWriter out = response.getWriter();

        if (!isAuthorized(request, response, out)) {
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // PATCH /api/warehouse/orders/{id}/confirm
            if (pathInfo != null && pathInfo.endsWith("/confirm")) {
                String[] segments = pathInfo.split("/");
                // pathInfo viene como /{id}/confirm -> ["", "{id}", "confirm"]
                if (segments.length >= 3) {
                    long orderId = Long.parseLong(segments[1]);
                    orderService.confirmarPedido(orderId);
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.successJson("Entrega de repuesto confirmada por el mecánico encargado."));
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Asigne un ID de orden en el formato correcto: /{id}/confirm"));
                }
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(JsonUtil.errorJson("Acción PATCH no soportada."));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error confirmando orden: " + e.getMessage()));
        }
    }

    private void setupHeaders(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PATCH, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private boolean isAuthorized(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Token faltante."));
            return false;
        }
        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Token expirado o corrupto."));
            return false;
        }
        return true;
    }

    private String readBody(HttpServletRequest request) throws IOException {
        try (BufferedReader reader = request.getReader()) {
            return reader.lines().collect(Collectors.joining(System.lineSeparator()));
        }
    }
}
