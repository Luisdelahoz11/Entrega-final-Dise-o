package payment.client;

import payment.config.DatabaseConfig;

import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Cliente para interactuar de forma síncrona/asíncrona con el Rental Service.
 */
public class RentalClient {

    private String getRentalUrl() {
        return DatabaseConfig.getInstance().getProperty("services.rental.url", "http://localhost:8080/RentalService");
    }

    public void confirmarPago(String referencia) {
        String rentalId = referencia.replace("rnt_", "");
        llamarPatch(getRentalUrl() + "/api/rentals/" + rentalId + "/payment-confirmed");
    }

    public void notificarPagoFallido(String referencia) {
        String rentalId = referencia.replace("rnt_", "");
        llamarPatch(getRentalUrl() + "/api/rentals/" + rentalId + "/payment-failed");
    }

    private void llamarPatch(String urlStr) {
        // Ejecución en un hilo independiente para evitar demorar el HttpServletResponse
        new Thread(() -> {
            try {
                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PATCH");
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                conn.getResponseCode(); // Ejecuta la llamada
                conn.disconnect();
            } catch (Exception e) {
                System.err.println("Error notificando al Rental Service en: " + urlStr + " -> " + e.getMessage());
            }
        }).start();
    }
}
