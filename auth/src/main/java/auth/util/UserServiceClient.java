package auth.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Properties;

public class UserServiceClient {
    private static final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private static String getUrl() {
        try {
            Properties p = new Properties();
            p.load(UserServiceClient.class.getClassLoader().getResourceAsStream("config.properties"));
            return p.getProperty("user.service.url") + "/api/users";
        } catch (Exception e) {
            return "http://localhost:8080/user/api/users";
        }
    }

    public static boolean registrarPerfilUsuario(long id, String name, String email, String role) {
        try {
            String json = new com.google.gson.Gson().toJson(new UserProfilePayload(id, name, email, role));
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(getUrl()))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
            return http.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 201;
        } catch (Exception e) { return false; }
    }

    public static String obtenerPerfilPorEmail(String email) {
        try {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(getUrl() + "?email=" + email)).GET().build();
            HttpResponse<String> resp = http.send(request, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200 ? resp.body() : null;
        } catch (Exception e) { return null; }
    }

    private static class UserProfilePayload {
        long id; String name, email, role; boolean active = true;
        UserProfilePayload(long i, String n, String e, String r) { id=i; name=n; email=e; role=r; }
    }
}