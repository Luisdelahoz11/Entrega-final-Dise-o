package user.presentation;

import user.dto.UserDto;
import user.dto.InactiveMechanicDto;
import user.exception.ApiException;
import user.service.UserService;
import user.util.JsonUtil;
import user.model.User;
import user.factory.DaoFactory;
import java.sql.Timestamp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * Jakarta Servlet MVC Controller: UserServlet procesa consultas, filtros,
 * asignaciones, y CRUDs detallados con control robusto de errores de red en la
 * gestión de perfiles.
 */
@WebServlet(name = "UserServlet", urlPatterns = {"/api/users", "/api/users/*"})
public class UserServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo();

        try {
            // GET /api/users/inactive-mechanics?days=100
            if (pathInfo != null && pathInfo.equals("/inactive-mechanics")) {
                String daysParam = req.getParameter("days");
                int days = (daysParam != null) ? Integer.parseInt(daysParam) : 100;

                List<InactiveMechanicDto> mechanics = userService.listarMecanicosInactivos(days);

                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(mechanics));
                return;
            }

            // GET /api/users/{id}
            if (pathInfo != null && !pathInfo.equals("/")) {
                String idStr = pathInfo.substring(1);

                try {
                    long id = Long.parseLong(idStr);

                    UserDto dto = userService.obtenerPerfilPorId(id);

                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.toJson(dto));
                    return;

                } catch (NumberFormatException e) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("ID de usuario inválido."));
                    return;
                }
            }

            // CONSULTA POR EMAIL (Requerido por Auth Service)
            String emailFilter = req.getParameter("email");

            if (emailFilter != null && !emailFilter.trim().isEmpty()) {
                UserDto dto = userService.obtenerPerfilPorEmail(emailFilter);

                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(dto));
                return;
            }

            // GET /api/users o GET /api/users?role=MECANICO
            String roleFilter = req.getParameter("role");

            List<UserDto> users = userService.listarUsuariosPorRol(roleFilter);

            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.toJson(users));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error: " + e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        try {
            String body = readBody(req);
            UserDto dto = JsonUtil.fromJson(body, UserDto.class);

            if (dto == null || dto.getEmail() == null || dto.getName() == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorJson("Parámetros de perfil insuficientes."));
                return;
            }

            User newUser = new User();

            // 1. CORRECCIÓN CLAVE: Asignar el ID enviado desde el Auth Service
            newUser.setId(dto.getId());

            newUser.setName(dto.getName());
            newUser.setEmail(dto.getEmail());
            newUser.setRole(dto.getRole() != null ? dto.getRole() : "CLIENTE");
            newUser.setPhone(dto.getPhone());
            newUser.setAddress(dto.getAddress());
            newUser.setActive(true);

            Timestamp now = new Timestamp(System.currentTimeMillis());
            newUser.setLastActivity(now);
            newUser.setCreatedAt(now);

            // 2. CORRECCIÓN CLAVE: Usar save() para realizar un INSERT (en vez de update)
            boolean success = DaoFactory.getUserDao().save(newUser);

            if (!success) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(JsonUtil.errorJson("No fue posible crear el perfil."));
                return;
            }

            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.toJson(dto));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error registrando perfil: " + e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID requerido para desactivación segura."));
            return;
        }

        String idStr = pathInfo.substring(1);
        try {
            long id = Long.parseLong(idStr);
            userService.eliminarUsuario(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID inválido para borrado lógico."));
        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error borrando lógicamente el perfil: " + e.getMessage()));
        }
    }

    /**
     *
     * @param req
     * @param resp
     * @throws IOException
     */
    

    private void setupHeaders(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
    }

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID requerido para actualización."));
            return;
        }

        try {
            long id = Long.parseLong(pathInfo.substring(1));
            String body = readBody(req);
            UserDto dto = JsonUtil.fromJson(body, UserDto.class);
            UserDto updated = userService.actualizarPerfil(id, dto);
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.toJson(updated));
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("ID inválido."));
        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error actualizando perfil: " + e.getMessage()));
        }
    }
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        setupHeaders(resp);
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setStatus(HttpServletResponse.SC_OK);
    }
}
