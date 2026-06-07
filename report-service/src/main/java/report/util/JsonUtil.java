package report.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

public class JsonUtil {

    public static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .create();

    private JsonUtil() {}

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
