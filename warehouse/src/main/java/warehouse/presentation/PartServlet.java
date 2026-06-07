package warehouse.presentation;

import warehouse.exception.ApiException;
import warehouse.model.Part;
import warehouse.dto.PartResponseDto;
import warehouse.dto.PartRequestDto;
import warehouse.service.PartService;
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
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servlet que procesa consultas, listados y solicitudes de nuevos repuestos en
 * Apache Tomcat utilizando Jakarta Servlets 6.0+.
 */
@WebServlet("/api/warehouse/parts/*")
public class PartServlet extends HttpServlet {

    private PartService partService;

    @Override
    public void init() throws ServletException {
        this.partService = new PartService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setupHeaders(response);
        PrintWriter out = response.getWriter();

        // 1. Validar Token JWT
        if (!isAuthorized(request, response, out)) {
            return;
        }

        String pathInfo = request.getPathInfo();

        try {
            // GET /api/warehouse/parts o GET /api/warehouse/parts/ (Listar Todos)
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Part> parts = partService.listarTodos();
                List<PartResponseDto> dtos = parts.stream()
                        .map(PartResponseDto::from)
                        .collect(Collectors.toList());
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(dtos));
                return;
            }
            // --- NUEVO: Endpoint para report-service ---
            if ("/demand".equals(pathInfo)) {
                String from = request.getParameter("from");
                String to = request.getParameter("to");
                // Llama al servicio (Debes implementar getPartsDemand en PartService)
                List<java.util.Map<String, Object>> demandData = partService.getPartsDemand(from, to);
                out.print(JsonUtil.toJson(Map.of("data", demandData)));
                return;
            }

            // GET /api/warehouse/parts/search?query=cadena
            if (pathInfo.equals("/search")) {
                String query = request.getParameter("query");
                if (query == null || query.trim().isEmpty()) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("El parámetro 'query' es obligatorio en la consulta."));
                    return;
                }
                List<Part> parts = partService.buscar(query);
                List<PartResponseDto> dtos = parts.stream()
                        .map(PartResponseDto::from)
                        .collect(Collectors.toList());
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(dtos));
                return;
            }

            // GET /api/warehouse/parts/{id}
            String idStr = pathInfo.substring(1);
            if (idStr.matches("\\d+")) {
                long id = Long.parseLong(idStr);
                Part part = partService.obtenerPorId(id);
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(PartResponseDto.from(part)));
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorJson("El formato o parámetro ID especificado no es válido."));
            }

        } catch (ApiException e) {
            response.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno del servidor: " + e.getMessage()));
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
            // POST /api/warehouse/parts/request-new
            if (pathInfo != null && pathInfo.equals("/request-new")) {
                String body = readBody(request);
                PartRequestDto dto = JsonUtil.fromJson(body, PartRequestDto.class);

                if (dto == null || dto.getName() == null || dto.getName().isEmpty()) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("El campo de nombre del repuesto es obligatorio."));
                    return;
                }

                partService.solicitarNuevoRepuesto(dto.getName(), dto.getDescription(), dto.getCategory());
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(JsonUtil.successJson("Solicitud de nuevo repuesto registrada exitosamente por canal Tomcat."));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(JsonUtil.errorJson("Ruta Post de repuesto inválida."));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error procesando solicitud de repuesto: " + e.getMessage()));
        }
    }

    private void setupHeaders(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private boolean isAuthorized(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token JWT ausente o sin formato Bearer."));
            return false;
        }
        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token JWT inválido, adulterado o expirado."));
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
