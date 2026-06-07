package presentation;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
// Importa tu clase JwtUtil (asumiendo que está en el paquete util o service)
import service.JwtUtil; 

@WebFilter("/*")
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpResp = (HttpServletResponse) response;

        // 1. Configurar Headers CORS
        httpResp.setHeader("Access-Control-Allow-Origin", "*");
        httpResp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        httpResp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        // 2. Manejar Preflight (OPTIONS)
        if ("OPTIONS".equalsIgnoreCase(httpReq.getMethod())) {
            httpResp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // 3. Lógica de Seguridad JWT
        String authHeader = httpReq.getHeader("Authorization");
        
        // Permitimos GET sin token (para listar), pero pedimos token para POST, PUT, DELETE
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (!"GET".equalsIgnoreCase(httpReq.getMethod())) {
                enviarError(httpResp, 401, "Token de autorizacion requerido");
                return;
            }
        } else {
            String token = authHeader.substring(7);
            if (!JwtUtil.isValid(token)) {
                enviarError(httpResp, 401, "Token invalido o expirado");
                return;
            }
        }

        // 4. CONTINUAR (Solo una vez!)
        chain.doFilter(request, response);
    }

    private void enviarError(HttpServletResponse resp, int code, String mensaje) throws IOException {
        resp.setStatus(code);
        resp.setContentType("application/json");
        resp.getWriter().write("{\"error\":\"" + mensaje + "\"}");
    }

    @Override public void init(FilterConfig filterConfig) {}
    @Override public void destroy() {}
}