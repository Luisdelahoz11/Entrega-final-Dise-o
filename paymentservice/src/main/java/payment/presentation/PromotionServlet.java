package payment.presentation;

import payment.dto.PromotionRequestDto;
import payment.exception.ApiException;
import payment.model.Promotion;
import payment.service.PromotionService;
import payment.util.JsonUtil;
import payment.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name = "PromotionServlet", urlPatterns = {"/api/payments/promotions", "/api/payments/promotions/*"})
public class PromotionServlet extends HttpServlet {

    private PromotionService promotionService;

    @Override
    public void init() throws ServletException {
        this.promotionService = new PromotionService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        if (!isAuthorized(req, resp, out)) {
            return;
        }

        String pathInfo = req.getPathInfo();

        try {
            // GET /api/payments/promotions/active
            if (pathInfo != null && pathInfo.equals("/active")) {
                List<Promotion> activas = promotionService.listarActivas();
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(activas));
                return;
            }

            // GET /api/payments/promotions/apply?clientId=usr_xyz&montoCOP=45000
            if (pathInfo != null && pathInfo.equals("/apply")) {
                String clientId = req.getParameter("clientId");
                String montoStr = req.getParameter("montoCOP");

                if (clientId == null || montoStr == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Parámetros 'clientId' y 'montoCOP' requeridos."));
                    return;
                }

                long monto = Long.parseLong(montoStr);
                Promotion promo = promotionService.encontrarAplicable(clientId, monto);

                resp.setStatus(HttpServletResponse.SC_OK);
                if (promo == null) {
                    out.print("null");
                } else {
                    out.print(JsonUtil.toJson(promo));
                }
                return;
            }

            // GET /api/payments/promotions (Lista completa para ADMIN)
            if (pathInfo == null || pathInfo.equals("/")) {
                String authHeader = req.getHeader("Authorization");
                String role = JwtUtil.extractRole(authHeader.substring(7));
                if (!"ADMIN".equals(role)) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    out.print(JsonUtil.errorJson("Restringido: Permisos de Administrador insuficientes."));
                    return;
                }
                List<Promotion> todas = promotionService.listarTodas();
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(todas));
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Acción de promoción no reconocida."));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno procesando promoción: " + e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        if (!isAuthorized(req, resp, out)) {
            return;
        }

        String authHeader = req.getHeader("Authorization");
        String role = JwtUtil.extractRole(authHeader.substring(7));
        if (!"ADMIN".equals(role)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(JsonUtil.errorJson("Acción restringida: Permisos de Administrador insuficientes."));
            return;
        }

        try {
            // POST /api/payments/promotions
            String body = readBody(req);
            PromotionRequestDto dto = JsonUtil.fromJson(body, PromotionRequestDto.class);

            if (dto == null || dto.getCode() == null || dto.getDiscount() <= 0) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorJson("Carga incompleta o porcentaje de descuento inconsistente."));
                return;
            }

            Promotion creada = promotionService.crear(
                dto.getCode(),
                dto.getDescription(),
                dto.getDiscount(),
                dto.getMinAmount(),
                dto.getMinRentals(),
                dto.getValidFrom(),
                dto.getValidUntil()
            );

            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.toJson(creada));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno creando promoción: " + e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        if (!isAuthorized(req, resp, out)) {
            return;
        }

        String authHeader = req.getHeader("Authorization");
        String role = JwtUtil.extractRole(authHeader.substring(7));
        if (!"ADMIN".equals(role)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(JsonUtil.errorJson("Acción restringida: Permisos de Administrador insuficientes."));
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID de promoción no especificado en la ruta."));
            return;
        }

        String idStr = pathInfo.replaceAll("/", "");
        if (!idStr.matches("\\d+")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID de promoción con sintaxis incorrecta."));
            return;
        }

        try {
            long id = Long.parseLong(idStr);
            String body = readBody(req);
            PromotionRequestDto dto = JsonUtil.fromJson(body, PromotionRequestDto.class);

            if (dto == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorJson("Petición de actualización vacía o inválida."));
                return;
            }

            Promotion editada = promotionService.editar(
                id,
                dto.getDescription(),
                dto.getDiscount(),
                dto.getValidUntil()
            );

            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.toJson(editada));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno actualizando promoción: " + e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        if (!isAuthorized(req, resp, out)) {
            return;
        }

        String authHeader = req.getHeader("Authorization");
        String role = JwtUtil.extractRole(authHeader.substring(7));
        if (!"ADMIN".equals(role)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            out.print(JsonUtil.errorJson("Acción restringida: Permisos de Administrador insuficientes."));
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID no especificado en la ruta."));
            return;
        }

        String idStr = pathInfo.replaceAll("/", "");
        if (!idStr.matches("\\d+")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID con sintaxis numérica incorrecta."));
            return;
        }

        try {
            long id = Long.parseLong(idStr);
            promotionService.eliminar(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204 No Content
        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno eliminando promoción: " + e.getMessage()));
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private void setupHeaders(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private boolean isAuthorized(HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token de Autorización ausente."));
            return false;
        }
        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token de Autorización vencido o corrupto."));
            return false;
        }
        return true;
    }

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
