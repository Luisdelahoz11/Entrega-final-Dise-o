package warehouse.service;

import java.net.URI;
import java.net.http.*;
import java.util.Properties;

public class AlertService {
    public void notificarAlertaStock(String partName, int currentStock, int minimumStock) {
        new Thread(() -> {
            try {
                Properties p = new Properties();
                p.load(getClass().getClassLoader().getResourceAsStream("config.properties"));
                String url = p.getProperty("notification.service.url") + "/api/notifications/send";

                String json = "{\"event\":\"STOCK_BAJO\",\"recipient\":\"ALMACEN\",\"message\":\"Repuesto "+partName+" bajo minimos.\"}";
                
                HttpClient.newBuilder().build().send(HttpRequest.newBuilder().uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build(), 
                    HttpResponse.BodyHandlers.ofString());
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
}