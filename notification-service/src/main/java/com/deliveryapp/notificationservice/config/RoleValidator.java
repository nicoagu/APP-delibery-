package com.deliveryapp.notificationservice.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RoleValidator {

    private RoleValidator() {}

    public static void require(HttpServletRequest request, String... roles) {
        String userRole = (String) request.getAttribute("userRole");
        if (userRole == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sin autenticación");
        for (String role : roles) {
            if (role.equalsIgnoreCase(userRole)) return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
            "Acceso denegado. Rol requerido: " + String.join(" o ", roles)
            + ". Tu rol: " + userRole);
    }

    public static Long extractUserId(HttpServletRequest request) {
        Object raw = request.getAttribute("userId");
        if (raw == null) return null;
        if (raw instanceof Long l) return l;
        if (raw instanceof Integer i) return i.longValue();
        return Long.parseLong(raw.toString());
    }
}
