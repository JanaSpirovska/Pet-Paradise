package com.example.PetParadise.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Attach CORS headers early so 401/403 responses can still be read by Angular
        String origin = request.getHeader("Origin");
        if (origin != null) {
            response.setHeader("Access-Control-Allow-Origin", origin);
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, X-API-Key");
            response.setHeader("Access-Control-Allow-Credentials", "true");
        }

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        String path = request.getRequestURI();
        if (path.startsWith("/api/auth")
                || path.startsWith("/h2-console")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/webjars")
                || path.equals("/error")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\":\"Missing or invalid Authorization header\"}");
            return;
        }

        try {
            Claims claims = jwtUtil.parseToken(authHeader.substring(7));
<<<<<<< HEAD
=======
            // Safely convert Integer or Long claim to Long
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
            Number rawId = claims.get("customerId", Number.class);
            Long customerId = rawId != null ? rawId.longValue() : null;

            request.setAttribute("customerId", customerId);
            request.setAttribute("role", claims.get("role", String.class));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\":\"Invalid or expired token\"}");
            return;
        }

        // Enforce STAFF-only endpoints
        String role = (String) request.getAttribute("role");
<<<<<<< HEAD
        String method = request.getMethod();
        boolean isStaffOnlyOrderRoute =
                ("GET".equalsIgnoreCase(method) && "/orders".equals(path)) ||
                        ("PUT".equalsIgnoreCase(method) && path.startsWith("/orders/") && path.endsWith("/ship"));

        if ((path.startsWith("/report") || path.startsWith("/api/audit") || isStaffOnlyOrderRoute)
                && !"STAFF".equals(role)) {
=======
        if ((path.startsWith("/report") || path.startsWith("/api/audit")) && !"STAFF".equals(role)) {
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write("{\"message\":\"Staff role required\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
