package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.AlertService;
import util.JsonUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/alerts/*")
public class AlertServlet extends HttpServlet {

    private final AlertService service =
            new AlertService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {

            String json =
                    JsonUtil.listAlertsToJson(
                            service.getAll()
                    );

            response.setStatus(200);

            PrintWriter out =
                    response.getWriter();

            out.print(json);

        } catch (Exception e) {

            response.setStatus(500);

            response.getWriter().print(
                    JsonUtil.errorJson(
                            "Error interno"
                    )
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

	response.setHeader("Access-Control-Allow-Origin", "*");
        String path =
                request.getPathInfo();

        if (path == null ||
            !path.equals("/create")) {

            response.setStatus(404);

            response.getWriter().print(
                    JsonUtil.errorJson(
                            "Ruta no encontrada"
                    )
            );

            return;
        }

        try {

            String body =
                    request.getReader()
                           .lines()
                           .reduce(
                                   "",
                                   String::concat
                           );

            String title =
                    JsonUtil.extractString(
                            body,
                            "title"
                    );

            String message =
                    JsonUtil.extractString(
                            body,
                            "message"
                    );

            String type =
                    JsonUtil.extractString(
                            body,
                            "type"
                    );

            if (
                    title == null ||
                    type == null
            ) {

                response.setStatus(400);

                response.getWriter().print(
                        JsonUtil.errorJson(
                                "title y type son obligatorios"
                        )
                );

                return;
            }

            service.createAlert(
                    title,
                    message,
                    type
            );

            response.setStatus(201);

            response.getWriter().print(
                    JsonUtil.successJson(
                            "Alerta creada"
                    )
            );

        } catch (Exception e) {

            response.setStatus(500);

            response.getWriter().print(
                    JsonUtil.errorJson(
                            "Error interno"
                    )
            );
        }
    }

    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

 	response.setHeader("Access-Control-Allow-Origin", "*");

        try {

            String path =
                    request.getPathInfo();

            if (
                    path != null &&
                    path.startsWith("/resolve/")
            ) {

                String[] parts =
                        path.split("/");

                long id =
                        Long.parseLong(
                                parts[2]
                        );

                boolean updated =
                        service.resolveAlert(id);

                if (updated) {

                    response.setStatus(200);

                    response.getWriter().print(
                            JsonUtil.successJson(
                                    "Alerta resuelta"
                            )
                    );

                } else {

                    response.setStatus(404);

                    response.getWriter().print(
                            JsonUtil.errorJson(
                                    "Alerta no encontrada"
                            )
                    );
                }

                return;
            }

            response.setStatus(404);

        } catch (Exception e) {

            response.setStatus(500);

            response.getWriter().print(
                    JsonUtil.errorJson(
                            "Error interno"
                    )
            );
        }
    }
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setHeader("Access-Control-Allow-Origin",  "*");
        response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setStatus(204);
    }

}
