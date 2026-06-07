package payment.client;

import payment.config.DatabaseConfig;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Cliente de comunicación con el Notification Service para envíos de alertas
 * transaccionales.
 */
public class NotificationClient {

    private String getNotifUrl() {
        // Lee la URL de config.properties automáticamente
        return DatabaseConfig.getInstance().getProperty("notification.service.url", "http://localhost:8080/notification-servicew");
    }

    public void enviarConfirmacionPago(String email, long montoCOP) {
        String json = "{"
                + "\"event\":\"pago.aprobado\","
                + "\"to\":\"" + email + "\","
                + "\"channel\":[\"email\",\"push\"],"
                + "\"data\":{\"monto\":" + montoCOP + "}"
                + "}";
        enviarAsync(json);
    }

    public void enviarPagoFallido(String email) {
        String json = "{"
                + "\"event\":\"pago.fallido\","
                + "\"to\":\"" + email + "\","
                + "\"channel\":[\"email\",\"push\"],"
                + "\"data\":{\"message\":\"Tu pago no pudo procesarse\"}"
                + "}";
        enviarAsync(json);
    }

    private void enviarAsync(String json) {
        new Thread(() -> {
            try {
                // Se construye la URL completa
                URL url = new URL(getNotifUrl() + "/api/notifications/send");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                }
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception e) {
                System.err.println("Error en NotificationClient enviando notificación asíncrona: " + e.getMessage());
            }
        }).start();
    }
}
