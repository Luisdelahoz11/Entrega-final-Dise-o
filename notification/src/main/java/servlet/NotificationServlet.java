package servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.NotificationService;
import util.JsonUtil;

import java.io.IOException;

@WebServlet("/api/notifications/*")
public class NotificationServlet extends HttpServlet {

    private final NotificationService service =
            new NotificationService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {

            response.setStatus(200);

            response.getWriter().print(
                    JsonUtil.listNotificationsToJson(
                            service.getAll()
                    )
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(500);

            response.getWriter().print(
                    JsonUtil.errorJson(
                            "Error interno del servidor"
                    )
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        try {

            String path =
                    request.getPathInfo();

            if (
                    path == null ||
                    !path.equals("/send")
            ) {

                response.setStatus(404);

                response.getWriter().print(
                        JsonUtil.errorJson(
                                "Ruta no encontrada"
                        )
                );

                return;
            }

            String body =
                    request.getReader()
                           .lines()
                           .reduce(
                                   "",
                                   String::concat
                           );

            String event =
                    JsonUtil.extractString(
                            body,
                            "event"
                    );

            String recipient =
                    JsonUtil.extractString(
                            body,
                            "recipient"
                    );

            if (
                    event == null ||
                    event.isBlank() ||
                    recipient == null ||
                    recipient.isBlank()
            ) {

                response.setStatus(400);

                response.getWriter().print(
                        JsonUtil.errorJson(
                                "event y recipient son obligatorios"
                        )
                );

                return;
            }

            String message =
                    JsonUtil.extractString(
                            body,
                            "message"
                    );

            if (message == null) {
                message = "";
            }

            String channel =
                    JsonUtil.extractString(
                            body,
                            "channel"
                    );

            if (channel == null) {
                channel = "EMAIL";
            }

            service.sendNotification(
                    event,
                    recipient,
                    channel,
                    message
            );

            response.setStatus(201);

            response.getWriter().print(
                    JsonUtil.successJson(
                            "Notificación enviada"
                    )
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(500);

            response.getWriter().print(
                    JsonUtil.errorJson(
                            "Error interno del servidor"
                    )
            );
        }
    }

    @Override
    protected void doOptions(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        response.setHeader(
                "Access-Control-Allow-Origin",
                "*"
        );

        response.setHeader(
                "Access-Control-Allow-Headers",
                "Authorization, Content-Type"
        );

        response.setHeader(
                "Access-Control-Allow-Methods",
                "GET,POST,PUT,DELETE,OPTIONS"
        );

        response.setStatus(
                HttpServletResponse.SC_NO_CONTENT
        );
    }
}
