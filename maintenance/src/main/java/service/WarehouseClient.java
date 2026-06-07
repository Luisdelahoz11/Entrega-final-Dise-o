package service;

import com.google.gson.Gson;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class WarehouseClient {

    public boolean solicitarRepuesto(int partId, int idEmpleado, int idMantenimiento, int cantidad, String token) {
        try {
            // Cargar configuración
            Properties props = new Properties();
            props.load(getClass().getClassLoader().getResourceAsStream("config.properties"));
            String baseUrl = props.getProperty("warehouse.service.url", "http://localhost:8080/warehouse");

            URL url = new URL(baseUrl + "/api/warehouse/orders/deliver");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + token); 
            conn.setDoOutput(true);

            Map<String, Object> body = new HashMap<>();
            body.put("partId", partId);
            body.put("mechanicId", String.valueOf(idEmpleado));
            body.put("maintenanceId", String.valueOf(idMantenimiento));
            body.put("quantity", cantidad);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(new Gson().toJson(body).getBytes(StandardCharsets.UTF_8));
            }

            return (conn.getResponseCode() == 200 || conn.getResponseCode() == 201);
        } catch (Exception e) {
            return false;
        }
    }
}