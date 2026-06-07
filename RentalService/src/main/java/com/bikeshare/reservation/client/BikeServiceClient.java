
package com.bikeshare.reservation.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 *
 * @author bnuevo
 */
public class BikeServiceClient {

    private static final String BIKE_SERVICE_URL = "http://localhost:8080/bike-service";
    private static final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /**
     * Cambia el estado operativo de una bicicleta.
     * Estados válidos: "Disponible", "Ocupada", "En mantenimiento", "Retirada"
     */
    public void cambiarEstado(int idBicicleta, String nuevoEstado, int actualizadoPor) {
        try {
            String body = "{\"nuevoEstado\":\"" + nuevoEstado + "\","
                        + "\"actualizadoPor\":" + actualizadoPor + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BIKE_SERVICE_URL + "/bikes/" + idBicicleta + "/status"))
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(body))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .build();

            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.err.println("[BikeServiceClient] WARN: no se pudo cambiar estado de bici "
                        + idBicicleta + " → " + nuevoEstado
                        + " | HTTP " + response.statusCode()
                        + " | " + response.body());
            }

        } catch (Exception e) {
            // Logueamos pero no rompemos el flujo del alquiler
            System.err.println("[BikeServiceClient] ERROR conectando a Bike Service: " + e.getMessage());
        }
    }
}
