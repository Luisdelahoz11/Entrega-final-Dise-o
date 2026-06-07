package auth.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class JwtUtil {

    private static final String SECRET = "mi_secreto_super_seguro_warehouse_2026";
    private static final long EXPIRATION_MS = 86400000; // 24 horas

    /**
     * GENERAR TOKEN (Solo lo necesita el microservicio Auth)
     */
    public static String generateToken(String email, String role) {
        try {
            String header = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes());
            
            long now = System.currentTimeMillis() / 1000;
            long exp = now + (EXPIRATION_MS / 1000);
            
            String payloadJson = "{\"sub\":\"" + email + "\",\"role\":\"" + role + "\",\"iat\":" + now + ",\"exp\":" + exp + "}";
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
            
            String signature = sign(header + "." + payload, SECRET);
            
            return header + "." + payload + "." + signature;
        } catch (Exception e) {
            throw new RuntimeException("Error creando token", e);
        }
    }

    /**
     * VALIDAR TOKEN (Lo necesitan todos)
     */
    public static boolean isValid(String token) {
        if (token == null || !token.contains(".")) return false;
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            // Validar Firma
            if (!sign(parts[0] + "." + parts[1], SECRET).equals(parts[2])) return false;

            // Validar Expiración
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            String expStr = extractField(payload, "exp");
            if (expStr != null) {
                long exp = Long.parseLong(expStr);
                if ((System.currentTimeMillis() / 1000) > exp) return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obtener el Email (Subject)
     */
    public static String getSubject(String token) {
        try {
            String payload = new String(Base64.getUrlDecoder().decode(token.split("\\.")[1]), StandardCharsets.UTF_8);
            return extractField(payload, "sub");
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extraer cualquier campo del JSON manualmente
     */
    public static String extractField(String json, String key) {
        String search = "\"" + key + "\"";
        int keyPos = json.indexOf(search);
        if (keyPos == -1) return null;
        int colon = json.indexOf(":", keyPos + search.length());
        int start = colon + 1;
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '"')) start++;
        int end = start;
        while (end < json.length() && json.charAt(end) != '"' && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
        return json.substring(start, end).trim();
    }

    private static String sign(String data, String key) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA256");
        hmac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hmac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }
}