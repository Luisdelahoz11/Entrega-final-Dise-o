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
import java.util.List;

@WebServlet("/api/mantenimientos")
public class ListarMantenimientosServlet extends HttpServlet {

    private final MantenimientoService svc = new MantenimientoService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String filtro = req.getParameter("resultado"); // opcional: Pendiente | En proceso | Finalizado
        try {
            List<MantenimientoResponse> lista = svc.listar(filtro);
            resp.getWriter().write(gson.toJson(lista));
        } catch (ServiceException e) {
            resp.setStatus(e.getCodigoHttp());
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}