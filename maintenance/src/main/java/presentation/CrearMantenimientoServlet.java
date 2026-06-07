package presentation;

import exception.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.MantenimientoService;
import java.io.IOException;

@WebServlet("/api/mantenimientos/crear")
public class CrearMantenimientoServlet extends HttpServlet {

    private final MantenimientoService svc = new MantenimientoService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            MantenimientoRequest data = JsonUtil.readBody(req, MantenimientoRequest.class);
            if (data == null) {
                JsonUtil.writeError(resp, 400, "Cuerpo JSON requerido");
                return;
            }

            // Extraer token para pasarlo al bike-service
            String token = extraerToken(req);

            int id = svc.crear(data.idBicicleta, data.idEmpleado, data.observaciones, token);
            resp.setStatus(201);
            resp.getWriter().write("{\"idMantenimiento\":" + id + ",\"mensaje\":\"Mantenimiento creado\"}");
        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "Error interno: " + e.getMessage());
        }
    }

    private String extraerToken(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private static class MantenimientoRequest {
        int idBicicleta;
        int idEmpleado;
        String observaciones;
    }
}