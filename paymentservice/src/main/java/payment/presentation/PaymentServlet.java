package payment.presentation;

import payment.dto.ChargeRequestDto;
import payment.exception.ApiException;
import payment.model.Transaction;
import payment.service.PaymentService;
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

@WebServlet(name = "PaymentServlet", urlPatterns = {"/api/payments", "/api/payments/*"})
public class PaymentServlet extends HttpServlet {

    private PaymentService paymentService;

    @Override
    public void init() throws ServletException {
        this.paymentService = new PaymentService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        if (!isAuthorized(req, resp, out)) {
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("Falta especificar el recurso en la ruta."));
            return;
        }

        try {
            // GET /api/payments/transactions/client/{clientId}
            if (pathInfo.startsWith("/transactions/client/")) {
                String clientId = pathInfo.replaceAll("/transactions/client/", "");
                if (clientId.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("El clientId es obligatorio."));
                    return;
                }
                List<Transaction> txList = paymentService.historialPorCliente(clientId);
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(txList));
                return;
            }

            // GET /api/payments/transactions/{transactionId}
            if (pathInfo.startsWith("/transactions/")) {
                String idStr = pathInfo.replaceAll("/transactions/", "");
                if (idStr.matches("\\d+")) {
                    long id = Long.parseLong(idStr);
                    Transaction tx = paymentService.consultarTransaccion(String.valueOf(id));
                    if (tx == null) {
                        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        out.print(JsonUtil.errorJson("No se encontró la transacción con ID: " + id));
                    } else {
                        resp.setStatus(HttpServletResponse.SC_OK);
                        out.print(JsonUtil.toJson(tx));
                    }
                } else {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("ID de transacción no válido en la URL."));
                }
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Recurso no encontrado."));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno del servidor: " + e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        if (!isAuthorized(req, resp, out)) {
            return;
        }

        String pathInfo = req.getPathInfo();
        try {
            // POST /api/payments/charge
            if (pathInfo != null && pathInfo.equals("/charge")) {
                String body = readBody(req);
                ChargeRequestDto dto = JsonUtil.fromJson(body, ChargeRequestDto.class);

                if (dto == null || dto.getCardToken() == null || dto.getReferencia() == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Datos incompletos para procesar el cobro."));
                    return;
                }

                Transaction tx = paymentService.procesarCobro(
                    dto.getCardToken(),
                    dto.getClientEmail(),
                    dto.getClientId(),
                    dto.getMontoCOP(),
                    dto.getReferencia()
                );

                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.print(JsonUtil.toJson(tx));
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Ruta de acción no encontrada."));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error procesando cobro: " + e.getMessage()));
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
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS, PUT, DELETE");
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
            out.print(JsonUtil.errorJson("Acceso Denegado: Token de Autorización expirado o corrupto."));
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
