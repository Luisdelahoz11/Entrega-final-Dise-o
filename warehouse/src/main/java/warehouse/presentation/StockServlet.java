package warehouse.presentation;

import warehouse.exception.ApiException;
import warehouse.model.StockAlert;
import warehouse.dto.StockAlertResponseDto;
import warehouse.dto.UpdateStockDto;
import warehouse.service.StockService;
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

@WebServlet("/api/warehouse/stock/*")
public class StockServlet extends HttpServlet {

    private StockService stockService;

    @Override
    public void init() throws ServletException {
        this.stockService = new StockService();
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

    // ── NUEVO: responde el preflight OPTIONS ──────────────────
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        setupHeaders(response);
        response.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setupHeaders(response);
        PrintWriter out = response.getWriter();

        if (!isAuthorized(request, response, out)) return;

        String pathInfo = request.getPathInfo();

        try {
            // GET /api/warehouse/stock/alerts
            if (pathInfo != null && pathInfo.equals("/alerts")) {
                List<StockAlert> alerts = stockService.listarAlertasPendientes();
                List<StockAlertResponseDto> dtos = alerts.stream()
                        .map(StockAlertResponseDto::from)
                        .collect(Collectors.toList());
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(dtos));
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorJson("Ruta incorrecta en consulta de stock. El formato correcto es /alerts."));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error consultando alertas de stock: " + e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setupHeaders(response);
        PrintWriter out = response.getWriter();

        if (!isAuthorized(request, response, out)) return;

        String pathInfo = request.getPathInfo();

        try {
            // PUT /api/warehouse/stock/{partId}/update
            if (pathInfo != null && pathInfo.contains("/update")) {
                String[] segments = pathInfo.split("/");
                if (segments.length >= 3) {
                    long partId = Long.parseLong(segments[1]);
                    String body = readBody(request);
                    UpdateStockDto dto = JsonUtil.fromJson(body, UpdateStockDto.class);

                    if (dto == null) {
                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        out.print(JsonUtil.errorJson("El payload enviado en la actualización de stock no es válido."));
                        return;
                    }

                    stockService.actualizarStock(partId, dto.getNewQuantity());
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.successJson("Stock modificado y guardado para el repuesto asignado."));
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Faltó especificar el ID de repuesto. Formato requerido: /{id}/update"));
                }
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(JsonUtil.errorJson("Ruta PUT no admitida."));
            }
        } catch (ApiException e) {
            response.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno procesando stock: " + e.getMessage()));
        }
    }

    protected void doPatch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setupHeaders(response);
        PrintWriter out = response.getWriter();

        if (!isAuthorized(request, response, out)) return;

        String pathInfo = request.getPathInfo();

        try {
            // PATCH /api/warehouse/stock/alerts/{id}/resolve
            if (pathInfo != null && pathInfo.startsWith("/alerts/") && pathInfo.endsWith("/resolve")) {
                String[] segments = pathInfo.split("/");
                if (segments.length >= 4) {
                    long alertId = Long.parseLong(segments[2]);
                    stockService.resolverAlerta(alertId);
                    response.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.successJson("Alerta de stock mínimo resuelta y archivada."));
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Especifique un ID de alerta de stock válido."));
                }
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(JsonUtil.errorJson("La acción PATCH solicitada no es adecuada."));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno al resolver alerta de stock: " + e.getMessage()));
        }
    }

    private void setupHeaders(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, PUT, PATCH, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private boolean isAuthorized(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token JWT ausente."));
            return false;
        }
        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token JWT inválido o expirado."));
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
