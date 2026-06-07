package payment.presentation;

import payment.service.PaymentService;
import payment.util.JsonUtil;
import payment.util.SignatureUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet(name = "WebhookServlet", urlPatterns = {"/api/payments/webhook"})
public class WebhookServlet extends HttpServlet {

    private PaymentService paymentService;

    @Override
    public void init() throws ServletException {
        this.paymentService = new PaymentService();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        String bodyJson = readBody(req);
        String checksum = req.getHeader("x-event-checksum");

        // 1. Validar integridad de la firma provista por Wompi
        if (!SignatureUtil.verificarWebhook(bodyJson, checksum)) {
            System.err.println("Webhook rechazado: Firma HMAC inválida detectada.");
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.print(JsonUtil.errorJson("Firma criptográfica del webhook inválida o ausente."));
            return;
        }

        // 2. Procesar el evento de negocio
        String evento = JsonUtil.extractString(bodyJson, "event");
        if ("transaction.updated".equals(evento)) {
            // Buscamos los datos dentro de las propiedades anidadas de la transacción
            // de acuerdo con la fórmula provista por Wompi
            String wompiId = JsonUtil.extractString(bodyJson, "id");
            String status = JsonUtil.extractString(bodyJson, "status");
            String referencia = JsonUtil.extractString(bodyJson, "reference");

            try {
                paymentService.procesarCambioEstado(wompiId, status, referencia);
            } catch (Exception e) {
                System.err.println("Error procesando callback de webhook: " + e.getMessage());
            }
        }

        // 3. Siempre responder con un código HTTP 200 para mitigar reintentos redundantes de la pasarela
        resp.setStatus(HttpServletResponse.SC_OK);
        out.print(JsonUtil.successJson("Evento procesado con éxito."));
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, x-event-checksum");
        resp.setStatus(HttpServletResponse.SC_OK);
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
