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

public class JsonUtil {

    public static final Gson GSON =
            new GsonBuilder()
                    .setDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss"
                    )
                    .serializeNulls()
                    .create();

    public static <T> T readBody(
            HttpServletRequest request,
            Class<T> clazz)
            throws IOException {

        StringBuilder sb =
                new StringBuilder();

        try (BufferedReader reader =
                     request.getReader()) {

            String line;

            while ((line =
                    reader.readLine()) != null) {

                sb.append(line);
            }
        }

        String json =
                sb.toString().trim();

        if (json.isEmpty()) {
            return null;
        }

        return GSON.fromJson(
                json,
                clazz
        );
    }

    public static void writeResponse(
            HttpServletResponse response,
            int statusCode,
            Object data)
            throws IOException {

        response.setContentType(
                "application/json"
        );

        response.setCharacterEncoding(
                "UTF-8"
        );

        response.setStatus(statusCode);

        try (PrintWriter out =
                     response.getWriter()) {

            out.print(
                    GSON.toJson(data)
            );

            out.flush();
        }
    }

    public static void writeError(
            HttpServletResponse response,
            int statusCode,
            String mensaje)
            throws IOException {

        JsonObject error =
                new JsonObject();

        error.addProperty(
                "error",
                true
        );

        error.addProperty(
                "mensaje",
                mensaje
        );

        error.addProperty(
                "codigo",
                statusCode
        );

        writeResponse(
                response,
                statusCode,
                error
        );
    }
}