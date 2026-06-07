package Servlet;

import Service.ReviewService;
import Util.JsonUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/reviews")
public class ReviewServlet extends HttpServlet {

    private final ReviewService service
            = new ReviewService();

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp)
            throws ServletException, IOException {

	resp.setHeader("Access-Control-Allow-Origin", "*");
        String pathInfo = req.getPathInfo();

        try {

            resp.setContentType("application/json");

            if ("/avg-by-bike".equals(pathInfo)) {
                List<Map<String, Object>> stats = service.getAverageRatings();
                // CORRECCIÓN: Usar listToJson en lugar de reviewsToJson
                resp.getWriter().write(JsonUtil.listToJson(stats));
                return;
            }

            resp.getWriter().write(JsonUtil.reviewsToJson(service.getReviews()));

        } catch (Exception e) {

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

            String body
                    = req.getReader()
                            .lines()
                            .reduce("", String::concat);

            Long userId
                    = JsonUtil.extractLong(
                            body,
                            "userId"
                    );

            String type
                    = JsonUtil.extractString(
                            body,
                            "type"
                    );

            Integer rating
                    = JsonUtil.extractInt(
                            body,
                            "rating"
                    );

            String comment
                    = JsonUtil.extractString(
                            body,
                            "comment"
                    );
            // 1. Extraer el bikeId del cuerpo del JSON
            Integer bikeId = JsonUtil.extractInt(body, "bikeId");
            if (bikeId == null) {
                bikeId = 0; // Valor por defecto si no viene
            }

// 2. CORRECCIÓN: Pasar el bikeId al service
            service.createReview(
                    userId,
                    bikeId, // <--- Pasar el nuevo parámetro
                    type,
                    rating,
                    comment
            );
            resp.setContentType("application/json");

            resp.getWriter().write(
                    JsonUtil.successJson(
                            "Review creada"
                    )
            );

        } catch (Exception e) {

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
