package payment.util;

import payment.config.DatabaseConfig;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Utilidades para firma digital y validación del checksum de transacciones de Wompi.
 */
public class SignatureUtil {

    private static String getIntegritySecret() {
        return DatabaseConfig.getInstance().getProperty("wompi.integrity.secret", "secret_integrity_test");
    }

    private static String getEventsSecret() {
        return DatabaseConfig.getInstance().getProperty("wompi.events.secret", "secret_events_test");
    }

    /**
     * Fórmula: SHA-256( referencia + montoEnCentavos + 'COP' + secreto )
     */
    public static String generarFirmaTransaccion(String referencia, long montoEnCentavos) {
        try {
            String cadena = referencia + montoEnCentavos + "COP" + getIntegritySecret();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(cadena.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error fatal generando firma criptográfica.", e);
        }
    }

    /**
     * Fórmula: HMAC-SHA256( cuerpoJson, eventsSecret )
     */
    public static boolean verificarWebhook(String bodyJson, String checksumRecibido) {
        if (checksumRecibido == null || checksumRecibido.isBlank()) return false;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(
                getEventsSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"
            ));
            byte[] hash = mac.doFinal(bodyJson.getBytes(StandardCharsets.UTF_8));
            String calculado = bytesToHex(hash);
            return calculado.equalsIgnoreCase(checksumRecibido);
        } catch (Exception e) {
            return false;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
