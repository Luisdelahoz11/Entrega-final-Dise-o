package com.bikeshare.rental.util;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

public class DeliveryClient {
    private static final String URL = "http://localhost:8080/delivery/api/deliveries";
    private static final HttpClient client = HttpClient.newBuilder().build();

    public static void programarEntrega(int idAlquiler, int idCliente, String nombre, String direccion, String token) {
        try {
            String body = "{\"delivery_id\":\"" + idAlquiler + "\", \"bike_id\":\"N/A\", " +
                          "\"client\":{\"id\":\""+idCliente+"\",\"name\":\""+nombre+"\"}, " +
                          "\"destination\":{\"address\":\""+direccion+"\",\"lat\":0,\"lng\":0}}";
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            client.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) { System.err.println("Error llamando a Delivery: " + e.getMessage()); }
    }
}