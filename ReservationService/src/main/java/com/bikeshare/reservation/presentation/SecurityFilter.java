package com.bikeshare.reservation.presentation;
import com.bikeshare.reservation.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class SecurityFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(200);
            return;
        }

        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            if (!"GET".equalsIgnoreCase(req.getMethod())) {
                res.setStatus(401);
                res.getWriter().write("{\"error\":\"Token requerido\"}");
                return;
            }
        } else if (!JwtUtil.isValid(auth.substring(7))) {
            res.setStatus(401);
            res.getWriter().write("{\"error\":\"Token invalido o expirado\"}");
            return;
        }
        chain.doFilter(request, response);
    }
    @Override public void init(FilterConfig f) {}
    @Override public void destroy() {}
}