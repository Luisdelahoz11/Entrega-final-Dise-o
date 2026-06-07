package Servlet;

import Service.ReviewService;
import Util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/api/novelties")
public class NoveltyServlet extends HttpServlet {

    private final ReviewService service =
            new ReviewService();

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

	resp.setHeader("Access-Control-Allow-Origin", "*"); 

        try {

            resp.setContentType("application/json");

            resp.getWriter().write(
                    JsonUtil.noveltiesToJson(
                            service.getNovelties()
                    )
            );

        } catch(Exception e){

            resp.sendError(500);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

	resp.setHeader("Access-Control-Allow-Origin", "*");

        try {

            String body =
                    req.getReader()
                            .lines()
                            .reduce("", String::concat);

            Long userId =
                    JsonUtil.extractLong(
                            body,
                            "userId"
                    );

            String role =
                    JsonUtil.extractString(
                            body,
                            "role"
                    );

            String title =
                    JsonUtil.extractString(
                            body,
                            "title"
                    );

            String description =
                    JsonUtil.extractString(
                            body,
                            "description"
                    );

            service.createNovelty(
                    userId,
                    role,
                    title,
                    description
            );

            resp.setContentType("application/json");

            resp.getWriter().write(
                    JsonUtil.successJson(
                            "Novedad creada"
                    )
            );

        } catch(Exception e){

            resp.sendError(500);
        }
    }
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setHeader("Access-Control-Allow-Origin",  "*");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setStatus(204);
    }


}
