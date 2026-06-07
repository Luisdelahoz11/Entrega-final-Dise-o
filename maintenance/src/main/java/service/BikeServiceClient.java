package service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.*;
import java.util.Properties;

public class BikeServiceClient {
    private static final HttpClient http = HttpClient.newBuilder().build();
    private static final Gson GSON = new Gson();

    private static String getUrl() {
        try {
            Properties p = new Properties();
            p.load(BikeServiceClient.class.getClassLoader().getResourceAsStream("config.properties"));
            return p.getProperty("bike.service.url", "http://localhost:8080/bike-service") + "/bikes/";
        } catch (Exception e) {
            return "http://localhost:8080/bike-service/bikes/";
        }
    }

    public static JsonObject obtenerBicicleta(int id) {
        try {
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(getUrl() + id)).GET().build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            return res.statusCode() == 200 ? GSON.fromJson(res.body(), JsonObject.class) : null;
        } catch (Exception e) { return null; }
    }

    public static boolean cambiarEstadoOperativo(int id, String estado, String token) {
        try {
            String body = "{\"nuevoEstado\":\"" + estado + "\"}";
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(getUrl() + id + "/status"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body)).build();
            return http.send(req, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
        } catch (Exception e) { return false; }
    }
}