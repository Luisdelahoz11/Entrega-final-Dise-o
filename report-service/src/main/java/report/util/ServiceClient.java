package report.util;

import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * Cliente HTTP genérico para consumir los otros microservicios.
 * Reemplaza al antiguo DeliveryClient — ahora cubre todos los MS.
 *
 * Las URLs base se leen de config.properties en el classpath.
 */
public class ServiceClient {

    // ── URLs base leídas de config.properties ─────────────────
    private static final Properties PROPS = loadProps();

    public static final String BIKE_SERVICE        = PROPS.getProperty("bike.service.url",        "http://localhost:8081/bike-service");
    public static final String RENTAL_SERVICE      = PROPS.getProperty("rental.service.url",      "http://localhost:8082/rental-service");
    public static final String MAINTENANCE_SERVICE = PROPS.getProperty("maintenance.service.url", "http://localhost:8083/maintenance-service");
    public static final String WAREHOUSE_SERVICE   = PROPS.getProperty("warehouse.service.url",   "http://localhost:8084/warehouse-service");
    public static final String REVIEW_SERVICE      = PROPS.getProperty("review.service.url",      "http://localhost:8085/review-service");
    public static final String DELIVERY_SERVICE    = PROPS.getProperty("delivery.service.url",    "http://localhost:8089/delivery-service");
    public static final String USER_SERVICE        = PROPS.getProperty("user.service.url",        "http://localhost:8087/user-service");

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private ServiceClient() {}

    // ── GET que devuelve la lista dentro de la clave "data" ────

    public static List<Map<String, Object>> getList(String url)
            throws IOException, InterruptedException {
        String body = getRaw(url);
        Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> root = JsonUtil.GSON.fromJson(body, mapType);
        Object data = root.get("data");
        if (data == null) return List.of();
        Type listType = new TypeToken<List<Map<String, Object>>>() {}.getType();
        return JsonUtil.GSON.fromJson(JsonUtil.GSON.toJson(data), listType);
    }

    // ── GET que devuelve el Map raíz completo ──────────────────

    public static Map<String, Object> getMap(String url)
            throws IOException, InterruptedException {
        String body = getRaw(url);
        Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
        return JsonUtil.GSON.fromJson(body, mapType);
    }

    // ── HTTP GET base ──────────────────────────────────────────

    private static String getRaw(String url) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(10))
                .build();
        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException("El servicio en " + url +
                " respondió con código " + resp.statusCode());
        }
        return resp.body();
    }

    // ── Helpers de URL ─────────────────────────────────────────

    /** Construye query string: buildQuery("from","2026-01-01","to","2026-05-01") */
    public static String buildQuery(String... kvPairs) {
        StringBuilder sb = new StringBuilder("?");
        for (int i = 0; i < kvPairs.length - 1; i += 2) {
            if (kvPairs[i + 1] != null && !kvPairs[i + 1].isBlank()) {
                if (sb.length() > 1) sb.append("&");
                sb.append(kvPairs[i]).append("=").append(kvPairs[i + 1]);
            }
        }
        return sb.toString();
    }

    // ── Config loader ──────────────────────────────────────────

    private static Properties loadProps() {
        Properties p = new Properties();
        try (InputStream in = ServiceClient.class
                .getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) p.load(in);
        } catch (Exception ignored) {}
        return p;
    }
}