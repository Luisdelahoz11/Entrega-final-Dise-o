package presentation;

import exception.ServiceException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.MantenimientoService;
import java.io.IOException;

@WebServlet("/api/mantenimientos/agregar-repuesto")
public class AgregarRepuestoServlet extends HttpServlet {

    private final MantenimientoService svc = new MantenimientoService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        
        // 1. Obtener el Token del header (para pasárselo al almacén)
        String authHeader = req.getHeader("Authorization");
        String token = (authHeader != null && authHeader.startsWith("Bearer ")) 
                       ? authHeader.substring(7) : null;

        try {
            // 2. Leer el JSON del cuerpo
            RepuestoRequest data = JsonUtil.readBody(req, RepuestoRequest.class);
            
            if (data == null) {
                JsonUtil.writeError(resp, 400, "Datos insuficientes");
                return;
            }

            // 3. Llamar al servicio (que a su vez llama al WarehouseClient)
            svc.agregarRepuesto(
                data.idMantenimiento, 
                data.idEmpleado, 
                data.idRepuesto, 
                data.cantidad, 
                token
            );

            resp.getWriter().write("{\"mensaje\":\"Repuesto solicitado y descontado del inventario\"}");
            
        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (Exception e) {
            JsonUtil.writeError(resp, 500, "Error: " + e.getMessage());
        }
    }

    private static class RepuestoRequest {
        int idMantenimiento;
        int idEmpleado;
        int idRepuesto;
        int cantidad;
    }
}