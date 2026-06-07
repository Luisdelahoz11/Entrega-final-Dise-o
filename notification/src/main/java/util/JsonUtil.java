package util;

import java.util.List;
import model.Notification;
import model.Alert;

public class JsonUtil {

    // ==========================
    // SERIALIZAR NOTIFICATION
    // ==========================

    public static String toJson(Notification n) {

        return "{"
                + "\"id\":" + n.getId() + ","
                + "\"event\":\"" + n.getEvent() + "\","
                + "\"recipient\":\"" + n.getRecipient() + "\","
                + "\"channel\":\"" + n.getChannel() + "\","
                + "\"message\":\"" + n.getMessage() + "\","
                + "\"status\":\"" + n.getStatus() + "\","
                + "\"createdAt\":\"" + n.getCreatedAt() + "\""
                + "}";
    }

    // ==========================
    // SERIALIZAR ALERT
    // ==========================

    public static String toJson(Alert a) {

        return "{"
                + "\"id\":" + a.getId() + ","
                + "\"title\":\"" + a.getTitle() + "\","
                + "\"message\":\"" + a.getMessage() + "\","
                + "\"type\":\"" + a.getType() + "\","
                + "\"status\":\"" + a.getStatus() + "\","
                + "\"createdAt\":\"" + a.getCreatedAt() + "\""
                + "}";
    }

    // ==========================
    // LISTA DE NOTIFICACIONES
    // ==========================

    public static String listNotificationsToJson(
            List<Notification> list) {

        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++) {

            sb.append(toJson(list.get(i)));

            if (i < list.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");

        return sb.toString();
    }

    // ==========================
    // LISTA DE ALERTAS
    // ==========================

    public static String listAlertsToJson(
            List<Alert> list) {

        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++) {

            sb.append(toJson(list.get(i)));

            if (i < list.size() - 1) {
                sb.append(",");
            }
        }

        sb.append("]");

        return sb.toString();
    }

    // ==========================
    // EXTRACT STRING
    // ==========================

    public static String extractString(String json, String key) {
    // Antes: busca solo "key":"
    String search = "\"" + key + "\":\"";
        // Después: busca "key" : " tolerando espacios opcionales

    
    // Y usar regex en vez de indexOf:
    java.util.regex.Pattern p = java.util.regex.Pattern.compile(
        "\"" + key + "\"\\s*:\\s*\"(.*?)\"");
    java.util.regex.Matcher m = p.matcher(json);
    if (!m.find()) return null;
    return m.group(1);
}

    // ==========================
    // EXTRACT LONG
    // ==========================

    public static Long extractLong(
            String json,
            String key) {

        String search = "\"" + key + "\":";

        int start = json.indexOf(search);

        if (start == -1) {
            return null;
        }

        start += search.length();

        int end = start;

        while (end < json.length()
                && Character.isDigit(json.charAt(end))) {

            end++;
        }

        return Long.parseLong(
                json.substring(start, end)
        );
    }

    // ==========================
    // RESPUESTAS
    // ==========================

    public static String errorJson(
            String message) {

        return "{\"error\":\""
                + message
                + "\"}";
    }

    public static String successJson(
            String message) {

        return "{\"message\":\""
                + message
                + "\"}";
    }
}
