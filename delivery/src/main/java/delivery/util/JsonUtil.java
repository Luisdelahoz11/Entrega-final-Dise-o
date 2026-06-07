package delivery.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

public class JsonUtil {

    public static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .create();

    private JsonUtil() {}

    public static String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    public static void writeJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.print(GSON.toJson(data));
        }
    }

    public static void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        writeJson(resp, status, Map.of("error", message, "status", status));
    }

    public static String toJson(Object obj) { return GSON.toJson(obj); }

    public static <T> T fromJson(String json, Class<T> clazz) { return GSON.fromJson(json, clazz); }

    public static String errorJson(String message) {
        return "{\"error\":\"" + message + "\"}";
    }

    public static String extractString(String json, String key) {
        try {
            return GSON.fromJson(json, com.google.gson.JsonObject.class).get(key).getAsString();
        } catch (Exception e) {
            return null;
        }
    }

    public static Long extractLong(String json, String key) {
        try {
            return GSON.fromJson(json, com.google.gson.JsonObject.class).get(key).getAsLong();
        } catch (Exception e) {
            return null;
        }
    }
}
