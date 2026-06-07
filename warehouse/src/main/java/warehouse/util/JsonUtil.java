package warehouse.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Utilitario de serialización y deserialización JSON utilizando Gson.
 * Proporciona conversiones seguras y consistentes de modelos y DTOs para las respuestas REST del Servlet.
 */
public class JsonUtil {

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .create();

    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    public static String errorJson(String message) {
        return "{\"error\":\"" + message.replace("\"", "\\\"") + "\"}";
    }

    public static String successJson(String message) {
        return "{\"message\":\"" + message.replace("\"", "\\\"") + "\"}";
    }
}
