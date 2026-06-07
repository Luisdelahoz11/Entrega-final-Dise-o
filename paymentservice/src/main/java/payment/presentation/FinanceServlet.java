package payment.presentation;

import payment.dto.LedgerRequestDto;
import payment.exception.ApiException;
import payment.model.OwnerBalance;
import payment.service.FinanceService;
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

@WebServlet(name = "FinanceServlet", urlPatterns = {"/api/payments/finance", "/api/payments/finance/*"})
public class FinanceServlet extends HttpServlet {

    private FinanceService financeService;

    @Override
    public void init() throws ServletException {
        this.financeService = new FinanceService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token de Autorización ausente."));
            return;
        }

        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token expirado o inválido."));
            return;
        }

        String role = JwtUtil.extractRole(token);
        String pathInfo = req.getPathInfo();

        try {
            // GET /api/payments/finance/summary?from=2026-01-01&to=2026-06-30
            if (pathInfo != null && pathInfo.equals("/summary")) {
                if (!"ADMIN".equals(role)) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    out.print(JsonUtil.errorJson("Restringido: Solo administradores pueden ver informes generales globales."));
                    return;
                }
                String from = req.getParameter("from");
                String to = req.getParameter("to");

                if (from == null || to == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Faltan parámetros 'from' o 'to' en la petición de resumen."));
                    return;
                }

                long ingresos = financeService.sumarIngresos(from, to);
                long egresos = financeService.sumarEgresos(from, to);

                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.financeReportJson(ingresos, egresos, from, to));
                return;
            }

            // GET /api/payments/finance/owner/{ownerId}/balance?from=&to=
            if (pathInfo != null && pathInfo.contains("/owner/")) {
                String[] segments = pathInfo.split("/");
                // segments: ["", "owner", "{ownerId}", "balance"]
                if (segments.length < 4) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Subruta de arrendador con parámetros de balance incompleta."));
                    return;
                }
                String ownerId = segments[2];
                String from = req.getParameter("from");
                String to = req.getParameter("to");

                OwnerBalance balance = financeService.balanceArrendador(ownerId, from, to);
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(balance));
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Acción de consulta financiera no reconocida."));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno consultando balance: " + e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Autenticación obligatoria."));
            return;
        }

        String token = authHeader.substring(7);
        if (!JwtUtil.isValid(token)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Acceso Denegado: Token expirado o corrupto."));
            return;
        }

        String role = JwtUtil.extractRole(token);
        String pathInfo = req.getPathInfo();

        try {
            // POST /api/payments/finance/ledger
            if (pathInfo != null && pathInfo.equals("/ledger")) {
                if (!"ADMIN".equals(role)) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    out.print(JsonUtil.errorJson("Restringido: Solo administradores pueden registrar movimientos manuales."));
                    return;
                }

                String body = readBody(req);
                LedgerRequestDto dto = JsonUtil.fromJson(body, LedgerRequestDto.class);

                if (dto == null || dto.getType() == null || dto.getReference() == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Carga incompleta para registrar en el libro mayor."));
                    return;
                }

                financeService.registrarMovimiento(
                    dto.getType(),
                    dto.getReference(),
                    dto.getAmountCOP(),
                    dto.getDescription(),
                    dto.getOwnerId()
                );

                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.print(JsonUtil.successJson("Movimiento contable registrado y balances actualizados de forma exitosa."));
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Acción de inserción contable no disponible."));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno persistiendo entrada contable: " + e.getMessage()));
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
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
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
