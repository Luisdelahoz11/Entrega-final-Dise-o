/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.reservation.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class JwtUtil {

    private static final String SECRET = "mi_secreto_super_seguro_warehouse_2026";

    /**
     * Valida la firma del token y su expiración.
     */
    public static boolean isValid(String token) {
        if (token == null || token.isBlank()) return false;
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            // 1. Validar Firma (HMAC-SHA256)
            String signatureInput = parts[0] + "." + parts[1];
            Mac hmac = Mac.getInstance("HmacSHA256");
            hmac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expectedSig = Base64.getUrlEncoder().withoutPadding().encodeToString(hmac.doFinal(signatureInput.getBytes(StandardCharsets.UTF_8)));
            
            if (!expectedSig.equals(parts[2])) return false;

            // 2. Validar Expiración
            String payload = getPayload(token);
            String expStr = extractField(payload, "exp");
            if (expStr != null) {
                long exp = Long.parseLong(expStr);
                if (System.currentTimeMillis() / 1000 > exp) return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Extrae el ID del usuario (sub o userId) del token.
     */
    public static String extractUserId(String token) {
        String payload = getPayload(token);
        String userId = extractField(payload, "sub"); // El estándar JWT usa 'sub'
        if (userId == null) {
            userId = extractField(payload, "userId"); // Fallback por si usaste userId
        }
        return userId;
    }

    /**
     * Extrae el rol del usuario del token.
     */
    public static String extractRole(String token) {
        String payload = getPayload(token);
        return extractField(payload, "role");
    }

    /**
     * Método genérico para extraer cualquier campo del JSON del payload.
     * Funciona detectando las comillas y los dos puntos.
     */
    public static String extractField(String json, String key) {
        if (json == null) return null;
        String search = "\"" + key + "\"";
        int keyPos = json.indexOf(search);
        if (keyPos == -1) return null;

        int colonPos = json.indexOf(":", keyPos + search.length());
        if (colonPos == -1) return null;

        int start = colonPos + 1;
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '"')) {
            start++;
        }

        int end = start;
        // Si el valor es un string (termina en comilla) o un número (termina en coma o llave)
        while (end < json.length() && json.charAt(end) != '"' && json.charAt(end) != ',' && json.charAt(end) != '}') {
            end++;
        }

        return json.substring(start, end).trim();
    }

    /**
     * Obtiene el JSON del payload (bloque central del JWT).
     */
    private static String getPayload(String token) {
        try {
            String[] parts = token.split("\\.");
            return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Específicamente para bike-service que usa GSON para procesar el objeto completo.
     */
    public static com.google.gson.JsonObject decodeToken(String token) {
        try {
            if (!isValid(token)) return null;
            String payload = getPayload(token);
            return com.google.gson.JsonParser.parseString(payload).getAsJsonObject();
        } catch (Exception e) {
            return null;
        }
    }
}