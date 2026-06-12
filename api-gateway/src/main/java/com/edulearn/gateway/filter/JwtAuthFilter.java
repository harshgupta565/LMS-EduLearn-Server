package com.edulearn.gateway.filter;

import com.edulearn.gateway.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    // Paths that don't require a token
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/courses",
            "/api/progress/certificates/verify",
            "/actuator/health",
            "/actuator/info"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // CORS preflight — OPTIONS requests carry no JWT. Let them through
        // so the CorsFilter can respond with the correct headers.
        if ("OPTIONS".equalsIgnoreCase(method) ) {
            filterChain.doFilter(request, response);
            return;
        }

        // Allow public paths through without a token
        if (isPublicPath(path, method)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Missing or invalid Authorization header\"}");
            return;
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.validateToken(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Invalid or expired token\"}");
            return;
        }

        // Token is valid — forward the request with the Authorization header intact
        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String path, String method) {
        // Swagger / OpenAPI endpoints are always public
        if (path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.contains("/v3/api-docs") ||
                path.startsWith("/swagger-resources") ||
                path.startsWith("/webjars")) {
            return true;
        }

        // Public GET paths — browsing courses, lessons, previews, certificate verify
        if ("GET".equals(method)) {
            if (path.startsWith("/api/courses")) return true;
            if (path.startsWith("/api/lessons")) return true;
            if (path.startsWith("/api/progress/certificates/verify")) return true;
        }

        // Auth endpoints always public
        if (path.startsWith("/api/auth/register")) return true;
        if (path.startsWith("/api/auth/login")) return true;

        // Actuator
        if (path.startsWith("/actuator/health")) return true;
        if (path.startsWith("/actuator/info")) return true;

        return false;
    }
}