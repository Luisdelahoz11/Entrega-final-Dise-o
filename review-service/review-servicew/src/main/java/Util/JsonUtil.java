package Util;

import java.util.List;
import Model.Review;
import Model.Novelty;
import java.util.Map;

public class JsonUtil {

    public static String toJson(
            Review r) {

        return "{"
                + "\"id\":\"" + r.getId() + "\","
                + "\"userId\":" + r.getUserId() + ","
                + "\"type\":\"" + r.getType() + "\","
                + "\"rating\":" + r.getRating() + ","
                + "\"comment\":\"" + r.getComment() + "\","
                + "\"createdAt\":\"" + r.getCreatedAt() + "\""
                + "}";
    }

    public static String reviewsToJson(
            List<Review> list) {

        StringBuilder sb
                = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++) {

            sb.append(
                    toJson(list.get(i))
            );

            if (i < list.size() - 1) {

                sb.append(",");
            }
        }

        sb.append("]");

        return sb.toString();
    }

    public static String toJson(
            Novelty n) {

        return "{"
                + "\"id\":\"" + n.getId() + "\","
                + "\"userId\":" + n.getUserId() + ","
                + "\"role\":\"" + n.getRole() + "\","
                + "\"title\":\"" + n.getTitle() + "\","
                + "\"description\":\"" + n.getDescription() + "\","
                + "\"status\":\"" + n.getStatus() + "\","
                + "\"createdAt\":\"" + n.getCreatedAt() + "\""
                + "}";
    }

    public static String noveltiesToJson(
            List<Novelty> list) {

        StringBuilder sb
                = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++) {

            sb.append(
                    toJson(list.get(i))
            );

            if (i < list.size() - 1) {

                sb.append(",");
            }
        }

        sb.append("]");

        return sb.toString();
    }

    public static String extractString(
            String json,
            String key) {

        String search
                = "\"" + key + "\":\"";

        int start
                = json.indexOf(search);

        if (start == -1) {

            return null;
        }

        start += search.length();

        int end
                = json.indexOf(
                        "\"",
                        start
                );

        return json.substring(
                start,
                end
        );
    }

    public static Long extractLong(
            String json,
            String key) {

        String search
                = "\"" + key + "\":";

        int start
                = json.indexOf(search);

        if (start == -1) {

            return null;
        }

        start += search.length();

        int end = start;

        while (end < json.length()
                && Character.isDigit(
                        json.charAt(end)
                )) {

            end++;
        }

        return Long.parseLong(
                json.substring(
                        start,
                        end
                )
        );
    }

    public static Integer extractInt(
            String json,
            String key) {

        Long value
                = extractLong(
                        json,
                        key
                );

        if (value == null) {

            return null;
        }

        return value.intValue();
    }

    public static String successJson(
            String message) {

        return "{\"message\":\""
                + message
                + "\"}";
    }

    public static String errorJson(
            String message) {

        return "{\"error\":\""
                + message
                + "\"}";
    }

    public static String listToJson(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> map = list.get(i);
            sb.append("{");
            int count = 0;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                sb.append("\"").append(entry.getKey()).append("\":");
                if (entry.getValue() instanceof String) {
                    sb.append("\"").append(entry.getValue()).append("\"");
                } else {
                    sb.append(entry.getValue());
                }
                if (++count < map.size()) {
                    sb.append(",");
                }
            }
            sb.append("}");
            if (i < list.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
