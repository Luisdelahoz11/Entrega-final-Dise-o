package presentation;

import exception.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.MantenimientoService;
import java.io.IOException;

@WebServlet("/api/mantenimientos/terminar")
public class TerminarMantenimientoServlet extends HttpServlet {

    private final MantenimientoService svc = new MantenimientoService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            TerminarRequest data = JsonUtil.readBody(req, TerminarRequest.class);
            if (data == null) {
                JsonUtil.writeError(resp, 400, "Cuerpo JSON requerido");
                return;
            }

            // Extraer token para pasarlo al bike-service
            String token = extraerToken(req);

            svc.terminar(data.idMantenimiento, data.idEmpleado, data.observaciones, token);
            resp.getWriter().write("{\"mensaje\":\"Mantenimiento finalizado correctamente\"}");
        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "Error: " + e.getMessage());
        }
    }

    private String extraerToken(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private static class TerminarRequest {
        int idMantenimiento;
        int idEmpleado;
        String observaciones;
    }
}