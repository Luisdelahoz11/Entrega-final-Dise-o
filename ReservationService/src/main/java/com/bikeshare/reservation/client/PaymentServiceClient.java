
package com.bikeshare.reservation.client;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Cliente para llamar al Payment Service
 * cuando una reserva requiere anticipo.
 */
public class PaymentServiceClient {

    private static final String PAYMENT_URL =
        "http://localhost:8080/paymentService/api/payments/charge";

    private static final String PAYMENT_TOKEN =
        "service-internal-token"; // mismo secret que use Auth Service

    /**
     * Solicita el cobro de un anticipo al Payment Service.
     * referencia debe tener formato "res_{idReserva}"
     */
    public void cobrarAnticipo(String cardToken, String clientEmail,
                                String clientId, long montoCOP,
                                String referencia) {

        new Thread(() -> {
            try {
                String body = "{"
                    + "\"cardToken\":\"" + cardToken + "\","
                    + "\"clientEmail\":\"" + clientEmail + "\","
                    + "\"clientId\":\"" + clientId + "\","
                    + "\"montoCOP\":" + montoCOP + ","
                    + "\"referencia\":\"" + referencia + "\""
                    + "}";

                URL url = new URL(PAYMENT_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + PAYMENT_TOKEN);
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                if (code != 201) {
                    System.err.println("Payment Service respondió: " + code
                        + " para referencia: " + referencia);
                }
                conn.disconnect();
            } catch (Exception e) {
                System.err.println("Error llamando al Payment Service: " + e.getMessage());
            }
        }).start();
    }
}