package presentation;

import com.google.gson.Gson;
import exception.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Novedad;
import service.MantenimientoService;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/novedades")
public class NovedadesServlet extends HttpServlet {

    private final MantenimientoService svc = new MantenimientoService();
    private final Gson gson = new Gson();

    // GET sigue usando Query Params (Es lo estándar para búsquedas)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String idStr = req.getParameter("idUsuario");
            if (idStr == null) {
                JsonUtil.writeError(resp, 400, "Falta idUsuario en la URL");
                return;
            }
            int idUsuario = Integer.parseInt(idStr);
            List<Novedad> lista = svc.listarNovedades(idUsuario);
            resp.getWriter().write(gson.toJson(lista));
        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        }
    }

    // POST - Crear Novedad (JSON)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            NovedadRequest data = JsonUtil.readBody(req, NovedadRequest.class);
            int id = svc.crearNovedad(data.idUsuario, data.titulo, data.descripcion);
            resp.setStatus(201);
            resp.getWriter().write("{\"idNovedad\":" + id + ",\"mensaje\":\"Novedad creada\"}");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 400, "Error en los datos");
        }
    }

    // PUT - Editar Novedad (JSON)
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            NovedadRequest data = JsonUtil.readBody(req, NovedadRequest.class);
            svc.editarNovedad(data.idNovedad, data.idUsuario, data.titulo, data.descripcion);
            resp.getWriter().write("{\"mensaje\":\"Novedad actualizada\"}");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 400, "Error al actualizar");
        }
    }

    // DELETE sigue usando Query Params (Es lo estándar para borrar)
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            int idNovedad = Integer.parseInt(req.getParameter("idNovedad"));
            int idUsuario = Integer.parseInt(req.getParameter("idUsuario"));
            svc.eliminarNovedad(idNovedad, idUsuario);
            resp.getWriter().write("{\"mensaje\":\"Novedad eliminada\"}");
        } catch (Exception e) {
            JsonUtil.writeError(resp, 400, "Parámetros inválidos");
        }
    }

    private static class NovedadRequest {

        int idNovedad; // solo para PUT
        int idUsuario;
        String titulo;
        String descripcion;
    }
}
