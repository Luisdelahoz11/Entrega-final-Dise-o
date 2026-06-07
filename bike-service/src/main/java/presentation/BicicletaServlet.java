/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package presentation;

import dto.BicicletaResponse;
import dto.CambiarEstadoRequest;
import dto.RegistrarBicicletaRequest;
import exception.ServiceException;
import model.Bicicleta;
import service.BicicletaService;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * ============================================================
 * BicicletaServlet.java - Capa de Presentación (Bike Service)
 * ============================================================
 * Este Servlet es el punto de entrada de TODAS las peticiones
 * HTTP del Bike Service. Funciona igual que los Servlets del
 * prototipo, pero en lugar de redirigir a una página JSP,
 * devuelve JSON.
 *
 * RUTAS DISPONIBLES:
 * ──────────────────────────────────────────────────────────
 *  GET    /bike-service/bikes
 *         → Lista todas las bicicletas
 *         → Filtros opcionales en la URL:
 *           ?tipo=montana
 *           ?estadoOperativo=Disponible
 *           ?estadoVinculativo=Aceptada
 *           (se pueden combinar: ?tipo=urbana&estadoOperativo=Disponible)
 *
 *  GET    /bike-service/bikes/disponibles
 *         → Lista solo las bicis disponibles para alquilar
 *         → Filtro opcional: ?tipo=electrica
 *
 *  GET    /bike-service/bikes/inspeccion
 *         → Lista bicis pendientes de revisión técnico-mecánica
 *         → La usan los mecánicos en su panel
 *
 *  GET    /bike-service/bikes/{id}
 *         → Detalle de una bicicleta específica
 *
 *  GET    /bike-service/bikes/{id}/ubicacion
 *         → Ubicación de la bici (para el Delivery Service)
 *
 *  POST   /bike-service/bikes
 *         → Registrar una bicicleta nueva
 *         → Body JSON: { color, modelo, tipo, idEstacion, direccionImagen, creadoPor }
 *
 *  PATCH  /bike-service/bikes/{id}/status
 *         → Cambiar estado operativo
 *         → Body JSON: { "nuevoEstado": "En mantenimiento", "actualizadoPor": 3 }
 *
 *  PATCH  /bike-service/bikes/{id}/vinculativo
 *         → Cambiar estado vinculativo (aceptar/rechazar bici de arrendador)
 *         → Body JSON: { "nuevoEstado": "Aceptada", "actualizadoPor": 1 }
 *
 *  DELETE /bike-service/bikes/{id}?actualizadoPor=1
 *         → Dar de baja una bicicleta (cambia estado a 'Retirada')
 * ──────────────────────────────────────────────────────────
 *
 * NOTA PARA EL EQUIPO:
 *   Aquí iría el filtro JWT del Auth Service cuando esté listo.
 *   Por ahora los endpoints son abiertos.
 * ============================================================
 */
@WebServlet("/bikes/*")
public class BicicletaServlet extends HttpServlet {

    private final BicicletaService service = new BicicletaService();

    // ════════════════════════════════════════════════════════════════════════
    //  GET — Listar, buscar o consultar ubicación
    // ════════════════════════════════════════════════════════════════════════
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        // pathInfo contiene lo que viene después de /bikes
        // Ejemplos:
        //   GET /bikes            → pathInfo = null o "/"
        //   GET /bikes/disponibles → pathInfo = "/disponibles"
        //   GET /bikes/5          → pathInfo = "/5"
        //   GET /bikes/5/ubicacion → pathInfo = "/5/ubicacion"
        String path = req.getPathInfo();

        try {
            // GET /bikes o GET /bikes/
            if (path == null || path.equals("/")) {
                String tipo              = req.getParameter("tipo");
                String estadoOperativo   = req.getParameter("estadoOperativo");
                String estadoVinculativo = req.getParameter("estadoVinculativo");

                List<BicicletaResponse> lista = service.listar(tipo, estadoOperativo, estadoVinculativo);

                JsonObject envelope = new JsonObject();
                envelope.add("data",  JsonUtil.GSON.toJsonTree(lista));
                envelope.addProperty("total", lista.size());
                JsonUtil.writeResponse(resp, 200, envelope);
                return;
            }

            // GET /bikes/disponibles
            if (path.equalsIgnoreCase("/disponibles")) {
                String tipo = req.getParameter("tipo");
                List<BicicletaResponse> lista = service.listarDisponibles(tipo);

                JsonObject envelope = new JsonObject();
                envelope.add("data",  JsonUtil.GSON.toJsonTree(lista));
                envelope.addProperty("total", lista.size());
                JsonUtil.writeResponse(resp, 200, envelope);
                return;
            }

            // GET /bikes/inspeccion
            if (path.equalsIgnoreCase("/inspeccion")) {
                List<BicicletaResponse> lista = service.listarPendientesInspeccion();

                JsonObject envelope = new JsonObject();
                envelope.add("data",  JsonUtil.GSON.toJsonTree(lista));
                envelope.addProperty("total", lista.size());
                JsonUtil.writeResponse(resp, 200, envelope);
                return;
            }

            // GET /bikes/{id} o GET /bikes/{id}/ubicacion
            String[] partes = path.split("/");

            if (partes.length < 2 || partes[1].isBlank()) {
                JsonUtil.writeError(resp, 400, "Ruta inválida");
                return;
            }

            int id;
            try {
                id = Integer.parseInt(partes[1]);
            } catch (NumberFormatException e) {
                JsonUtil.writeError(resp, 400, "El id debe ser un número entero. Recibido: '" + partes[1] + "'");
                return;
            }

            if (partes.length == 3 && partes[2].equalsIgnoreCase("ubicacion")) {
                BicicletaResponse bici = service.obtenerUbicacion(id);
                JsonUtil.writeResponse(resp, 200, bici);
            } else {
                BicicletaResponse bici = service.buscarPorId(id);
                JsonUtil.writeResponse(resp, 200, bici);
            }

        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (SQLException e) {
            System.err.println("[BicicletaServlet GET] Error SQL: " + e.getMessage());
            JsonUtil.writeError(resp, 500, "Error interno del servidor.");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // POST — registrar bicicleta nueva
    // creado_por viene del token JWT (puesto en el request por CorsFilter)
    // ════════════════════════════════════════════════════════════════════════
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            RegistrarBicicletaRequest body = JsonUtil.readBody(req, RegistrarBicicletaRequest.class);

            if (body == null) {
                JsonUtil.writeError(resp, 400,
                    "El cuerpo está vacío. Envía: { \"color\":\"...\", \"modelo\":\"...\", \"tipo\":\"...\", \"idEstacion\":N }");
                return;
            }

            // Tomamos creado_por del token (más seguro que recibirlo del cliente)
            Integer creadoPor = extraerUsuarioId(req);
            body.setCreadoPor(creadoPor);

            Bicicleta nueva = service.registrar(body);
            JsonUtil.writeResponse(resp, 201, nueva);

        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (SQLException e) {
            System.err.println("[BicicletaServlet POST] Error SQL: " + e.getMessage());
            JsonUtil.writeError(resp, 500, "Error interno del servidor.");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // PATCH — cambiar estado operativo o vinculativo
    // actualizado_por viene del token JWT
    // ════════════════════════════════════════════════════════════════════════
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("PATCH".equalsIgnoreCase(req.getMethod())) {
            doPatch(req, resp);
        } else {
            super.service(req, resp);
        }
    }

    protected void doPatch(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            JsonUtil.writeError(resp, 400, "Ruta PATCH inválida. Usa: PATCH /bikes/{id}/status o /bikes/{id}/vinculativo");
            return;
        }

        try {
            String[] partes = path.split("/");

            if (partes.length < 3) {
                JsonUtil.writeError(resp, 400, "Ruta incompleta. Usa: /bikes/{id}/status o /bikes/{id}/vinculativo");
                return;
            }

            int id;
            try {
                id = Integer.parseInt(partes[1]);
            } catch (NumberFormatException e) {
                JsonUtil.writeError(resp, 400, "El id debe ser un número entero");
                return;
            }

            CambiarEstadoRequest body = JsonUtil.readBody(req, CambiarEstadoRequest.class);

            if (body == null) {
                JsonUtil.writeError(resp, 400, "El cuerpo está vacío. Envía: { \"nuevoEstado\": \"...\" }");
                return;
            }

            // actualizado_por viene del token, no del cliente
            Integer actualizadoPor = extraerUsuarioId(req);
            body.setActualizadoPor(actualizadoPor);

            String accion = partes[2].toLowerCase();

            switch (accion) {
                case "status":
                    service.cambiarEstadoOperativo(id, body);
                    JsonUtil.writeResponse(resp, 200, respuestaOk("Estado operativo actualizado correctamente"));
                    break;

                case "vinculativo":
                    service.cambiarEstadoVinculativo(id, body);
                    JsonUtil.writeResponse(resp, 200, respuestaOk("Estado vinculativo actualizado correctamente"));
                    break;

                default:
                    JsonUtil.writeError(resp, 400,
                        "Acción '" + partes[2] + "' desconocida. Usa 'status' o 'vinculativo'");
            }

        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (SQLException e) {
            System.err.println("[BicicletaServlet PATCH] Error SQL: " + e.getMessage());
            JsonUtil.writeError(resp, 500, "Error interno del servidor.");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // DELETE — dar de baja una bicicleta
    // actualizado_por viene del token JWT
    // ════════════════════════════════════════════════════════════════════════
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            JsonUtil.writeError(resp, 400, "Falta el id. Usa: DELETE /bikes/{id}");
            return;
        }

        try {
            String idStr = path.replace("/", "").trim();
            int id;
            try {
                id = Integer.parseInt(idStr);
            } catch (NumberFormatException e) {
                JsonUtil.writeError(resp, 400, "El id debe ser un número entero");
                return;
            }

            // actualizado_por viene del token
            Integer actualizadoPor = extraerUsuarioId(req);

            service.darDeBaja(id, actualizadoPor);
            JsonUtil.writeResponse(resp, 200,
                respuestaOk("Bicicleta " + id + " dada de baja correctamente"));

        } catch (ServiceException e) {
            JsonUtil.writeError(resp, e.getCodigoHttp(), e.getMessage());
        } catch (SQLException e) {
            System.err.println("[BicicletaServlet DELETE] Error SQL: " + e.getMessage());
            JsonUtil.writeError(resp, 500, "Error interno del servidor.");
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Helper: extrae el ID del usuario desde el atributo puesto por CorsFilter
    // Retorna null si no está disponible (GETs públicos no lo tendrán)
    // ════════════════════════════════════════════════════════════════════════
    private Integer extraerUsuarioId(HttpServletRequest req) {
        try {
            Object attr = req.getAttribute("usuarioId");
            if (attr == null) return null;
            return ((Long) attr).intValue();
        } catch (Exception e) {
            return null;
        }
    }

    private JsonObject respuestaOk(String mensaje) {
        JsonObject obj = new JsonObject();
        obj.addProperty("ok",      true);
        obj.addProperty("mensaje", mensaje);
        return obj;
    }
}