package payment.client;

import payment.config.DatabaseConfig;
import payment.util.JsonUtil;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Cliente síncrono para consumir datos del User Service (Nombres, emails, roles).
 */
public class UserClient {

    private String getUserUrl() {
        return DatabaseConfig.getInstance().getProperty("services.user.url", "http://localhost:8080/user");
    }

    public String obtenerEmail(String userId) {
        try {
            String respuesta = get("/api/users/" + userId);
            return JsonUtil.extractString(respuesta, "email");
        } catch (Exception e) {
            System.err.println("UserClient.obtenerEmail error: " + e.getMessage());
            return null;
        }
    }

    public String obtenerNombre(String userId) {
        try {
            String respuesta = get("/api/users/" + userId);
            return JsonUtil.extractString(respuesta, "full_name");
        } catch (Exception e) {
            System.err.println("UserClient.obtenerNombre error: " + e.getMessage());
            return null;
        }
    }

    public String obtenerPerfil(String userId) {
        try {
            return get("/api/users/" + userId);
        } catch (Exception e) {
            System.err.println("UserClient.obtenerPerfil error: " + e.getMessage());
            return null;
        }
    }

    private String get(String endpoint) throws Exception {
        URL url = new URL(getUserUrl() + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        int status = conn.getResponseCode();
        try (InputStream is = status >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            if (status >= 400) {
                throw new RuntimeException("User Service respondió " + status + ": " + body);
            }
            return body;
        } finally {
            conn.disconnect();
        }
    }
}
