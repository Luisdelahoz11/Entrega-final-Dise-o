/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentation;

import com.google.gson.Gson;
import dto.MantenimientoResponse;
import exception.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.MantenimientoService;

import java.io.IOException;

@WebServlet("/api/mantenimientos/*")
public class DetalleMantenimientoServlet extends HttpServlet {

    private final MantenimientoService svc = new MantenimientoService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int id = Integer.parseInt(req.getPathInfo().replace("/", ""));
            MantenimientoResponse m = svc.buscarPorId(id);
            resp.getWriter().write(gson.toJson(m));
        } catch (NumberFormatException e) {
            resp.setStatus(400);
            resp.getWriter().write("{\"error\":\"ID inválido\"}");
        } catch (ServiceException e) {
            resp.setStatus(e.getCodigoHttp());
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
