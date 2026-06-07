package user.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Utilidades para serialización/deserialización JSON usando Google Gson de forma desacoplada.
 */
public class JsonUtil {

    private static final Gson gson = new GsonBuilder()
        .setDateFormat("yyyy-MM-dd HH:mm:ss")
        .create();

    public static String toJson(Object obj) {
        if (obj == null) return "null";
        return gson.toJson(obj);
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    public static String errorJson(String message) {
        return "{\"error\":\"" + message + "\"}";
    }

    public static String successJson(String message) {
        return "{\"message\":\"" + message + "\"}";
    }

    public static String extractString(String json, String key) {
        try {
            return gson.fromJson(json, com.google.gson.JsonObject.class)
                .get(key).getAsString();
        } catch (Exception e) {
            String search = "\"" + key + "\"";
            int keyPos = json.indexOf(search);
            if (keyPos == -1) return null;
            int colon = json.indexOf(":", keyPos + search.length());
            if (colon == -1) return null;
            int quote = colon + 1;
            while (quote < json.length() && json.charAt(quote) != '"') quote++;
            if (quote >= json.length()) return null;
            int start = quote + 1;
            int end = json.indexOf("\"", start);
            if (end == -1) return null;
            return json.substring(start, end);
        }
    }
}
