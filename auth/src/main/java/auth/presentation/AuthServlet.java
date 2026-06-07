package auth.presentation;

import auth.dto.UserLoginRequestDto;
import auth.dto.UserRegisterRequestDto;
import auth.dto.UserResponseDto;
import auth.exception.ApiException;
import auth.service.AuthService;
import auth.util.JsonUtil;
import auth.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Jakarta Servlet MVC Controller: AuthServlet procesa peticiones de seguridad central.
 * Gestiona registros de usuarios, validaciones de correos, login y firmas JWT.
 */
@WebServlet(name = "AuthServlet", urlPatterns = {"/api/auth", "/api/auth/*"})
public class AuthServlet extends HttpServlet {

    private AuthService authService;

    @Override
    public void init() throws ServletException {
        this.authService = new AuthService();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo();
        try {
            // POST /api/auth/register
            if (pathInfo != null && pathInfo.equals("/register")) {
                String body = readBody(req);
                UserRegisterRequestDto dto = JsonUtil.fromJson(body, UserRegisterRequestDto.class);

                if (dto == null || dto.getEmail() == null || dto.getPassword() == null || dto.getName() == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Parámetros incompletos de registro."));
                    return;
                }

                UserResponseDto userCreated = authService.registrarUsuario(dto);
                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.print(JsonUtil.toJson(userCreated));
                return;
            }

            // POST /api/auth/login
            if (pathInfo != null && pathInfo.equals("/login")) {
                String body = readBody(req);
                UserLoginRequestDto dto = JsonUtil.fromJson(body, UserLoginRequestDto.class);

                if (dto == null || dto.getEmail() == null || dto.getPassword() == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.print(JsonUtil.errorJson("Email y contraseña requeridos."));
                    return;
                }

                UserResponseDto authUser = authService.iniciarSesion(dto);
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.toJson(authUser));
                return;
            }

            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print(JsonUtil.errorJson("Recurso de autenticación no encontrado."));

        } catch (ApiException e) {
            resp.setStatus(e.getHttpStatus());
            out.print(JsonUtil.errorJson(e.getMessage()));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno del servidor de autenticación: " + e.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupHeaders(resp);
        PrintWriter out = resp.getWriter();

        String pathInfo = req.getPathInfo();
        try {
            // GET /api/auth/validate
            if (pathInfo != null && pathInfo.equals("/validate")) {
                String authHeader = req.getHeader("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    out.print(JsonUtil.errorJson("Token ausente o inválido por cabecera."));
                    return;
                }
                
                String token = authHeader.substring(7);
                if (JwtUtil.isValid(token)) {
                    String userEmail = JwtUtil.getSubject(token);
                    UserResponseDto userDto = authService.obtenerPerfilPorEmail(userEmail);
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.toJson(userDto));
                } else {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    out.print(JsonUtil.errorJson("Firma JWT inválida o expirada."));
                }
                return;
            }

            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(JsonUtil.errorJson("Consulta de autenticación inválida."));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(JsonUtil.errorJson("Error interno de autenticación: " + e.getMessage()));
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        setupHeaders(resp);
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setHeader("Access-Control-Max-Age", "3600");
        resp.setStatus(204);
    }

    private void setupHeaders(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
    }

    private String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }
}
