package payment.client;

import payment.config.DatabaseConfig;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Cliente HTTP para interactuar directamente con la API REST de Wompi.
 */
public class WompiClient {

    private String getBaseUrl() {
        return DatabaseConfig.getInstance().getProperty("wompi.base.url", "https://sandbox.wompi.co/v1");
    }

    private String getPrivateKey() {
        return DatabaseConfig.getInstance().getProperty("wompi.private.key", "prv_test_dummy");
    }

    public String post(String endpoint, String jsonBody) throws Exception {
        URL url = new URL(getBaseUrl() + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + getPrivateKey());
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }

        int statusCode = conn.getResponseCode();
        try (InputStream is = statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            String respuesta = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            if (statusCode >= 400) {
                throw new RuntimeException("Wompi respondió con código de error " + statusCode + ": " + respuesta);
            }
            return respuesta;
        } finally {
            conn.disconnect();
        }
    }

    public String get(String endpoint) throws Exception {
        URL url = new URL(getBaseUrl() + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + getPrivateKey());
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);

        int statusCode = conn.getResponseCode();
        try (InputStream is = statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            String respuesta = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            if (statusCode >= 400) {
                throw new RuntimeException("Wompi respondió con error " + statusCode + ": " + respuesta);
            }
            return respuesta;
        } finally {
            conn.disconnect();
        }
    }

    public String getPublic(String endpoint) throws Exception {
        URL url = new URL(getBaseUrl() + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);

        int statusCode = conn.getResponseCode();
        try (InputStream is = statusCode >= 400 ? conn.getErrorStream() : conn.getInputStream()) {
            String respuesta = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            if (statusCode >= 400) {
                throw new RuntimeException("Wompi público respondió con error " + statusCode + ": " + respuesta);
            }
            return respuesta;
        } finally {
            conn.disconnect();
        }
    }
}
