package presentation;

import com.google.gson.JsonObject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.JwtUtil; // Cambiado para usar el nuevo JwtUtil local
import java.io.IOException;
import java.io.PrintWriter;

@WebFilter("/*")
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  httpReq  = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;

        // 1. Headers CORS
        httpResp.setHeader("Access-Control-Allow-Origin",  "*");
        httpResp.setHeader("Access-Control-Allow-Methods", "GET, POST, PATCH, DELETE, OPTIONS");
        httpResp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        if ("OPTIONS".equalsIgnoreCase(httpReq.getMethod())) {
            httpResp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        String method = httpReq.getMethod().toUpperCase();

        // 2. Rutas públicas (GET)
        if ("GET".equals(method)) {
            chain.doFilter(request, response);
            return;
        }

        // 3. Validación de Token para POST, PATCH, DELETE
        String authHeader = httpReq.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            escribirError(httpResp, 401, "Token de autorizacion requerido.");
            return;
        }

        String token = authHeader.substring(7);
        JsonObject userInfo = JwtUtil.decodeToken(token); // Validación local rápida

        if (userInfo == null) {
            escribirError(httpResp, 401, "Token invalido o expirado.");
            return;
        }

        // 4. Extraer Rol e ID (Tu lógica original)
        String rol = userInfo.has("role") ? userInfo.get("role").getAsString() : null;
        
        try {
            // Intentamos sacar el ID (en JWT suele venir como 'id' o 'sub')
            if (userInfo.has("id")) {
                httpReq.setAttribute("usuarioId", userInfo.get("id").getAsLong());
            }
            httpReq.setAttribute("usuarioRol", rol);
        } catch (Exception e) {
            httpReq.setAttribute("usuarioRol", rol);
        }

        // 5. Reglas de Autorización (Tu lógica original intacta)
        if ("POST".equals(method)) {
            if (!esAdminOArrendador(rol)) {
                escribirError(httpResp, 403, "Solo un ADMIN o ARRENDADOR puede registrar bicicletas.");
                return;
            }
        }

        if ("PATCH".equals(method)) {
            if (!esAdminOMecanico(rol)) {
                escribirError(httpResp, 403, "Solo un ADMIN o MECANICO puede cambiar el estado.");
                return;
            }
        }

        if ("DELETE".equals(method)) {
            if (!esAdmin(rol)) {
                escribirError(httpResp, 403, "Solo un ADMIN puede dar de baja una bicicleta.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    // --- Tus helpers originales ---
    private boolean esAdmin(String rol) {
        return rol != null && rol.equalsIgnoreCase("ADMIN");
    }

    private boolean esAdminOMecanico(String rol) {
        return rol != null && (rol.equalsIgnoreCase("ADMIN") || rol.equalsIgnoreCase("MECANICO"));
    }

    private boolean esAdminOArrendador(String rol) {
        return rol != null && (rol.equalsIgnoreCase("ADMIN") || rol.equalsIgnoreCase("ARRENDADOR"));
    }

    private void escribirError(HttpServletResponse resp, int codigo, String mensaje) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setStatus(codigo);
        resp.getWriter().print("{\"error\":true,\"mensaje\":\"" + mensaje + "\",\"codigo\":" + codigo + "}");
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}