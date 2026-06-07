package report.presentation;

import report.exception.ApiException;
import report.model.DateRangeParams;
import report.service.ReportService;
import report.util.JsonUtil;
import report.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "ReportServlet", urlPatterns = "/api/reports/*")
public class ReportServlet extends HttpServlet {

    private ReportService reportService;

    @Override
    public void init() throws ServletException {
        this.reportService = new ReportService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // CORRECCIÓN 1: Usar setupHeaders
        setupHeaders(resp);

        // Validar Token
        if (!isAuthorized(req, resp)) return;

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            JsonUtil.writeError(resp, 400, "Especifique un reporte: bike-demand, active-owners, etc.");
            return;
        }

        // Obtener rango de fechas de la URL (?from=YYYY-MM-DD&to=YYYY-MM-DD)
        DateRangeParams range;
        try {
            range = DateRangeParams.parse(req.getParameter("from"), req.getParameter("to"));
        } catch (Exception e) {
            JsonUtil.writeError(resp, 400, "Error en fechas: " + e.getMessage());
            return;
        }

        String reportType = pathInfo.substring(1);

        try {
            // CORRECCIÓN 2: Usar reportService y los métodos correctos
            Map<String, Object> result = switch (reportType) {
                case "bike-demand"           -> reportService.getBikeDemandReport(range);
                case "active-owners"         -> reportService.getActiveOwnersReport(range);
                case "mechanic-productivity" -> reportService.getMechanicProductivityReport(range);
                case "active-clients"        -> reportService.getActiveClientsReport(range);
                case "inventory"             -> reportService.getInventoryReport(range);
                case "reviews"               -> reportService.getReviewsReport(range);
                default -> null;
            };

            if (result == null) {
                JsonUtil.writeError(resp, 404, "Tipo de reporte no encontrado.");
            } else {
                JsonUtil.writeJson(resp, 200, result);
            }

        } catch (ApiException e) {
            JsonUtil.writeError(resp, e.getHttpStatus(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "Error interno: " + e.getMessage());
        }
    }

    private void setupHeaders(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private boolean isAuthorized(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            JsonUtil.writeError(resp, 401, "Token ausente.");
            return false;
        }
        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            JsonUtil.writeError(resp, 401, "Token invalido o expirado.");
            return false;
        }
        return true;
    }
    
    @Override
protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
        throws IOException {
    setupHeaders(resp);
    resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204
}
}