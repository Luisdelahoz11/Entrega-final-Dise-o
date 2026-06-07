/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * ============================================================
 * JsonUtil.java - Utilidad para manejar JSON en los Servlets
 * ============================================================
 * Centraliza tres operaciones que necesitan TODOS los Servlets:
 *
 *   1. readBody()     → leer el JSON que llega en la petición
 *   2. writeResponse() → escribir un JSON de respuesta exitosa
 *   3. writeError()    → escribir un JSON de error estándar
 *
 * Formato de error estándar (siempre el mismo):
 * {
 *   "error": true,
 *   "mensaje": "La bicicleta no fue encontrada",
 *   "codigo": 404
 * }
 *
 * Así el front siempre sabe cómo manejar los errores.
 * ============================================================
 */
public class JsonUtil {

    /**
     * Objeto Gson que convierte Java ↔ JSON.
     * Lo hacemos público para que los Servlets también puedan usarlo.
     * setDateFormat: define cómo se verán las fechas en el JSON.
     */
    public static final Gson GSON = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            .serializeNulls() // Incluye campos null en el JSON (ej: direccionImagen: null)
            .create();

    /**
     * Lee el cuerpo JSON de una petición y lo convierte al tipo indicado.
     *
     * Ejemplo de uso:
     *   RegistrarBicicletaRequest body = JsonUtil.readBody(request, RegistrarBicicletaRequest.class);
     */
    public static <T> T readBody(HttpServletRequest request, Class<T> clazz) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea);
            }
        }
        String json = sb.toString().trim();

        // Si el body está vacío, Gson lanzaría error → mejor devolvemos null
        if (json.isEmpty()) {
            return null;
        }
        return GSON.fromJson(json, clazz);
    }

    /**
     * Escribe cualquier objeto Java como JSON en la respuesta HTTP.
     *
     * Ejemplo:
     *   JsonUtil.writeResponse(response, 200, listaDeBicicletas);
     *   JsonUtil.writeResponse(response, 201, bicicletaNueva);
     */
    public static void writeResponse(HttpServletResponse response,
                                     int statusCode,
                                     Object data) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(statusCode);

        try (PrintWriter out = response.getWriter()) {
            out.print(GSON.toJson(data));
            out.flush();
        }
    }

    /**
     * Escribe un JSON de error con formato estándar.
     *
     * Ejemplo de uso:
     *   JsonUtil.writeError(response, 404, "Bicicleta no encontrada");
     *
     * JSON resultante:
     * { "error": true, "mensaje": "Bicicleta no encontrada", "codigo": 404 }
     */
    public static void writeError(HttpServletResponse response,
                                  int statusCode,
                                  String mensaje) throws IOException {
        JsonObject errorJson = new JsonObject();
        errorJson.addProperty("error",   true);
        errorJson.addProperty("mensaje", mensaje);
        errorJson.addProperty("codigo",  statusCode);
        writeResponse(response, statusCode, errorJson);
    }
}
