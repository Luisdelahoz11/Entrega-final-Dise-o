package delivery.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utilidades JWT compartidas con el Auth Service.
 * Valida tokens firmados con HMAC-SHA256. El secreto debe coincidir con el de Auth.
 */
public class JwtUtil {

    private static final String SECRET_KEY = "mi_secreto_super_seguro_warehouse_2026";

    public static boolean isValid(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;
            String signatureInput = parts[0] + "." + parts[1];
            String expectedSig = sign(signatureInput, SECRET_KEY);
            if (!expectedSig.equals(parts[2])) return false;
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            Long exp = JsonUtil.extractLong(payload, "exp");
            if (exp != null && System.currentTimeMillis() / 1000 > exp) return false;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getSubject(String token) {
        try {
            String[] parts = token.split("\\.");
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            return JsonUtil.extractString(payload, "sub");
        } catch (Exception e) {
            return null;
        }
    }

    public static String extractRole(String token) {
        try {
            String[] parts = token.split("\\.");
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            return JsonUtil.extractString(payload, "role");
        } catch (Exception e) {
            return null;
        }
    }

    private static String sign(String data, String key) throws Exception {
        Mac hmac = Mac.getInstance("HmacSHA256");
        hmac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return Base64.getUrlEncoder().withoutPadding()
            .encodeToString(hmac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }
}
