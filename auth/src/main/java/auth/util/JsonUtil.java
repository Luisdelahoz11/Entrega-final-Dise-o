package auth.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Utilitario de serialización y deserialización JSON para Auth Service.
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

    public static Long extractLong(String json, String key) {
        try {
            return gson.fromJson(json, com.google.gson.JsonObject.class)
                .get(key).getAsLong();
        } catch (Exception e) {
            String search = "\"" + key + "\"";
            int keyPos = json.indexOf(search);
            if (keyPos == -1) return null;
            int colon = json.indexOf(":", keyPos + search.length());
            if (colon == -1) return null;
            int start = colon + 1;
            while (start < json.length()) {
                char c = json.charAt(start);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '"') {
                    start++;
                } else {
                    break;
                }
            }
            if (start >= json.length()) return null;
            int end = start;
            while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) {
                end++;
            }
            String num = json.substring(start, end).trim();
            if (num.isEmpty()) return null;
            return Long.parseLong(num);
        }
    }
}
