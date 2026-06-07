package Client;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class NotificationClient {

    public void send(
            String event,
            String recipient,
            String message) {

        try {

            URL url = new URL(
                "http://localhost:8080/notification-servicew/api/notifications/send"
            );

            HttpURLConnection conn =
                    (HttpURLConnection)
                            url.openConnection();

            conn.setRequestMethod("POST");

            conn.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            conn.setDoOutput(true);

            String json =
                    "{"
                    + "\"event\":\"" + event + "\","
                    + "\"recipient\":\"" + recipient + "\","
                    + "\"channel\":\"EMAIL\","
                    + "\"message\":\"" + message + "\""
                    + "}";

            try (
                    OutputStream os =
                            conn.getOutputStream()
            ) {

                os.write(
                        json.getBytes()
                );
            }

            conn.getResponseCode();

        } catch (Exception e) {

            System.out.println(
                    "No se pudo enviar notificación"
            );
        }
    }
}

