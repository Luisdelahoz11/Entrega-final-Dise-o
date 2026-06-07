/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package payment.client;

import payment.config.DatabaseConfig;

import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Cliente para notificar al Reservation Service
 * cuando un pago de anticipo es aprobado o falla.
 */
public class ReservationClient {

    private String getReservationUrl() {
        return DatabaseConfig.getInstance().getProperty(
            "services.reservation.url", "http://localhost:8080/ReservationService"
        );
    }

    public void confirmarPagoReserva(String referencia) {
        String reservaId = referencia.replace("res_", "");
        llamarPatch(getReservationUrl() + "/api/reservations/" + reservaId + "/payment-confirmed");
    }

    public void notificarPagoFallidoReserva(String referencia) {
        String reservaId = referencia.replace("res_", "");
        llamarPatch(getReservationUrl() + "/api/reservations/" + reservaId + "/payment-failed");
    }

    private void llamarPatch(String urlStr) {
        new Thread(() -> {
            try {
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PATCH");
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                conn.getResponseCode();
                conn.disconnect();
            } catch (Exception e) {
                System.err.println("Error notificando al Reservation Service: "
                    + urlStr + " -> " + e.getMessage());
            }
        }).start();
    }
}