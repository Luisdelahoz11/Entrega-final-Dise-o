package util;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStreamReader;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Cliente HTTP que valida tokens JWT contra el Auth Service.
 * El bike-service llama a este cliente antes de procesar
 * cualquier endpoint protegido.
 */
public class AuthServiceClient {

    private static final String AUTH_VALIDATE_URL =
        "http://localhost:8080/auth/api/auth/validate";
    private static final Gson GSON = new Gson();

    /**
     * Valida el token JWT contra el auth-service.
     * Retorna el UserResponseDto como JsonObject si el token es válido,
     * o null si es inválido/expirado.
     */
    public static JsonObject validarToken(String token) {
        try {
            URL url = new URL(AUTH_VALIDATE_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Authorization", "Bearer " + token);
            con.setConnectTimeout(3000);
            con.setReadTimeout(3000);

            if (con.getResponseCode() == 200) {
                return GSON.fromJson(
                    new InputStreamReader(con.getInputStream()),
                    JsonObject.class
                );
            }
        } catch (Exception e) {
            System.err.println("[AuthServiceClient] No se pudo contactar auth-service: " + e.getMessage());
        }
        return null;
    }

    /**
     * Extrae el rol del JsonObject retornado por validarToken().
     */
    public static String extraerRol(JsonObject userInfo) {
        try {
            return userInfo.get("role").getAsString();
        } catch (Exception e) {
            return null;
        }
    }
}