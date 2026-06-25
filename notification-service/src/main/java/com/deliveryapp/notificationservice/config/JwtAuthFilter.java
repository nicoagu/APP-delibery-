package com.deliveryapp.notificationservice.config;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.io.IOException;
import java.security.Key;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    @Value("${jwt.secret}")
    private String secret;

    private static final List<String> PUBLIC_PATHS = List.of(
        "/api/auth/",
        "/api/restaurants/exists/",
        "/api/menu/exists/",
        "/api/menu/disponible/",
        "/api/menu/descontar/",
        "/api/users/exists/",
        "/api/notifications",
        "/api/dispatch/internal",
        "/api/payments/internal"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        if (isPublicPath(path)) {
            log.debug("Ruta pública — {} {}", method, path);
            chain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Acceso sin token — {} {} | IP: {}", method, path, request.getRemoteAddr());
            sendUnauthorized(response, "Token requerido");
            return;
        }

        try {
            String token = authHeader.substring(7);
            Key key = Keys.hmacShaKeyFor(secret.getBytes());
            Claims claims = Jwts.parserBuilder().setSigningKey(key).build()
                    .parseClaimsJws(token).getBody();

            String email = claims.getSubject();
            String role = claims.get("role", String.class);
            request.setAttribute("userEmail", email);
            request.setAttribute("userRole", role);

            Object rawId = claims.get("userId");
            Long userId = null;
            if (rawId instanceof Long l) userId = l;
            else if (rawId instanceof Integer i) userId = i.longValue();
            else if (rawId != null) userId = Long.parseLong(rawId.toString());
            request.setAttribute("userId", userId);

            log.debug("Token válido — usuario: {} | rol: {} | {} {}", email, role, method, path);
            chain.doFilter(request, response);

        } catch (ExpiredJwtException e) {
            log.warn("Token expirado — {} {}", method, path);
            sendUnauthorized(response, "Token expirado. Inicia sesión nuevamente");
        } catch (JwtException e) {
            log.warn("Token inválido — {} {} | error: {}", method, path, e.getMessage());
            sendUnauthorized(response, "Token inválido");
        }
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private void sendUnauthorized(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
            "{\"status\":401,\"message\":\"" + msg + "\",\"timestamp\":\"" +
            java.time.LocalDateTime.now() + "\"}"
        );
    }
}
