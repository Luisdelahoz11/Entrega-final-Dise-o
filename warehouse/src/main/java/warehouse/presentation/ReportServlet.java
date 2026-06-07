package warehouse.presentation;

import warehouse.model.Part;
import warehouse.model.PartOrder;
import warehouse.repository.PartOrderDao;
import warehouse.repository.PartDao;
import warehouse.factory.DaoFactory;
import warehouse.util.JsonUtil;
import warehouse.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet para consultar reportes e insights de inventario y demanda en Apache Tomcat.
 * Solo ADMIN y ALMACEN poseen permisos de acceso para consultar reportes.
 */
@WebServlet("/api/warehouse/reports/*")
public class ReportServlet extends HttpServlet {

    private PartDao partDao;
    private PartOrderDao orderDao;

    @Override
    public void init() throws ServletException {
        this.partDao = DaoFactory.getPartDao();
        this.orderDao = DaoFactory.getPartOrderDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        setupHeaders(response);
        PrintWriter out = response.getWriter();

        // 1. Validar Token JWT
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token JWT ausente."));
            return;
        }

        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token de autenticación inválido."));
            return;
        }

        // 2. Control sutil de Rol autorizado en la capa de presentación
        String role = JwtUtil.extractRole(token);
        if (!"ADMIN".equals(role) && !"ALMACEN".equals(role)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(JsonUtil.errorJson("Permisos Insuficientes: Se requiere rol de ADMIN o ALMACEN para reportes."));
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // GET /api/warehouse/reports/demand?from=2026-01-01&to=2026-05-31
            if (pathInfo != null && pathInfo.endsWith("/demand")) {
                handleDemandReport(request, response, out);
                return;
            }

            // GET /api/warehouse/reports/low-stock
            if (pathInfo != null && pathInfo.endsWith("/low-stock")) {
                handleLowStockReport(response, out);
                return;
            }

            // GET /api/warehouse/reports/summary?from=2026-01-01&to=2026-05-31 (or orders/summary)
            if (pathInfo != null && (pathInfo.endsWith("/summary") || pathInfo.contains("/orders/summary"))) {
                handleOrdersSummary(request, response, out);
                return;
            }

            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Tipo de reporte no reconocido."));

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Fallo al generar el reporte solicitado: " + e.getMessage()));
        }
    }

    private void handleDemandReport(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws Exception {
        String from = request.getParameter("from");
        String to = request.getParameter("to");

        if (from == null || to == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("Los parámetros 'from' y 'to' son obligatorios para este reporte."));
            return;
        }

        List<PartOrder> orders = orderDao.findByPeriod(from, to);

        // Agrupar por ID de pieza y acumular demanda
        Map<Long, Long> demanda = new LinkedHashMap<>();
        for (PartOrder o : orders) {
            demanda.put(o.getPartId(), demanda.getOrDefault(o.getPartId(), 0L) + o.getQuantity());
        }

        // Ordenar demanda de mayor a menor
        List<Map.Entry<Long, Long>> list = new ArrayList<>(demanda.entrySet());
        list.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        StringBuilder sb = new StringBuilder();
        sb.append("{\"period\":{\"from\":\"").append(from).append("\",\"to\":\"").append(to).append("\"},\"data\":[");

        boolean first = true;
        for (Map.Entry<Long, Long> entry : list) {
            if (!first) sb.append(",");
            Part p = partDao.findById(entry.getKey());
            String partName = p != null ? p.getName() : "Pieza Desconocida";
            sb.append("{\"partId\":").append(entry.getKey())
              .append(",\"partName\":\"").append(partName.replace("\"", "\\\"")).append("\"")
              .append(",\"totalOrdered\":").append(entry.getValue()).append("}");
            first = false;
        }
        sb.append("]}");

        response.setStatus(HttpServletResponse.SC_OK);
        out.print(sb.toString());
    }

    private void handleLowStockReport(HttpServletResponse response, PrintWriter out) throws Exception {
        List<Part> all = partDao.findAll();
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Part p : all) {
            if (p.getCurrentStock() <= p.getMinimumStock()) {
                if (!first) sb.append(",");
                sb.append("{")
                  .append("\"id\":").append(p.getId()).append(",")
                  .append("\"name\":\"").append(p.getName().replace("\"", "\\\"")).append("\",")
                  .append("\"code\":\"").append(p.getCode()).append("\",")
                  .append("\"currentStock\":").append(p.getCurrentStock()).append(",")
                  .append("\"minimumStock\":").append(p.getMinimumStock()).append(",")
                  .append("\"deficit\":").append(Math.max(0, p.getMinimumStock() - p.getCurrentStock()))
                  .append("}");
                first = false;
            }
        }
        sb.append("]");
        response.setStatus(HttpServletResponse.SC_OK);
        out.print(sb.toString());
    }

    private void handleOrdersSummary(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws Exception {
        String from = request.getParameter("from");
        String to = request.getParameter("to");

        if (from == null || to == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("Los parámetros 'from' y 'to' son obligatorios para el reporte consolidado."));
            return;
        }

        List<PartOrder> orders = orderDao.findByPeriod(from, to);

        // Agrupar cantidades entregadas por mecánico
        Map<String, Integer> porMecanico = new LinkedHashMap<>();
        for (PartOrder o : orders) {
            porMecanico.put(o.getMechanicId(), porMecanico.getOrDefault(o.getMechanicId(), 0) + o.getQuantity());
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\"period\":{\"from\":\"").append(from).append("\",\"to\":\"").append(to).append("\"},\"data\":[");

        boolean first = true;
        for (Map.Entry<String, Integer> e : porMecanico.entrySet()) {
            if (!first) sb.append(",");
            sb.append("{\"mechanicId\":\"").append(e.getKey()).append("\"")
              .append(",\"totalPartsReceived\":").append(e.getValue()).append("}");
            first = false;
        }
        sb.append("]}");

        response.setStatus(HttpServletResponse.SC_OK);
        out.print(sb.toString());
    }

    private void setupHeaders(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
}
