package com.bikeshare.reservation.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utilidades para manejo de JSON en Servlets.
 */
public class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    /** Lee el body de la request como Map<String, Object> */
    public static Map<String, Object> readBody(HttpServletRequest req) throws IOException {
        String body = req.getReader().lines().collect(Collectors.joining());
        if (body == null || body.isBlank()) return new HashMap<>();
        return MAPPER.readValue(body, Map.class);
    }

    /** Escribe un objeto Java como JSON en la response */
    public static void writeJson(HttpServletResponse res, int status, Object data)
            throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        MAPPER.writeValue(res.getWriter(), data);
    }

    /** Escribe un mensaje de error como JSON */
    public static void writeError(HttpServletResponse res, int status, String message)
            throws IOException {
        Map<String, Object> error = new HashMap<>();
        error.put("error", true);
        error.put("message", message);
        error.put("status", status);
        writeJson(res, status, error);
    }

    /** Crea un mapa de respuesta exitosa */
    public static Map<String, Object> ok(String message, Object data) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("message", message);
        resp.put("data", data);
        return resp;
    }
}
