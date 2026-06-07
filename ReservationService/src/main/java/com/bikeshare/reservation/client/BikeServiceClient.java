/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bikeshare.reservation.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class BikeServiceClient {

    private static final String BIKE_SERVICE_URL = "http://localhost:8080/bike-service";
    private static final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Verifica que la bici existe Y está disponible para reservar.
     * Lanza IllegalArgumentException con mensaje claro si no pasa la validación.
     */
    public void verificarDisponibilidadParaReserva(int idBicicleta) {
        JsonNode bici = obtenerBicicleta(idBicicleta);

        String estadoOperativo   = bici.path("estadoOperativo").asText();
        String estadoVinculativo = bici.path("estadoVinculativo").asText();

        if (!"Disponible".equals(estadoOperativo)) {
            throw new IllegalArgumentException(
                "La bicicleta no está disponible. Estado actual: " + estadoOperativo
            );
        }
        if (!"Aceptada".equals(estadoVinculativo)) {
            throw new IllegalArgumentException(
                "La bicicleta no está habilitada en el sistema. Estado vinculativo: " + estadoVinculativo
            );
        }
    }

    /**
     * Llama GET /bikes/{id} y retorna el nodo JSON de la bicicleta.
     * Lanza IllegalArgumentException si no existe (404) o si Bike Service no responde.
     */
    private JsonNode obtenerBicicleta(int idBicicleta) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BIKE_SERVICE_URL + "/bikes/" + idBicicleta))
                    .GET()
                    .timeout(Duration.ofSeconds(5))
                    .build();

            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                throw new IllegalArgumentException(
                    "La bicicleta con id " + idBicicleta + " no existe"
                );
            }
            if (response.statusCode() != 200) {
                throw new IllegalStateException(
                    "Bike Service respondió con estado inesperado: " + response.statusCode()
                );
            }

            return mapper.readTree(response.body());

        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e; // las relanzamos tal cual
        } catch (Exception e) {
            throw new IllegalStateException(
                "No se pudo conectar con Bike Service: " + e.getMessage()
            );
        }
    }
}