package com.vetsystem.medicalrecordservice.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Utilidad para verificar roles desde el token JWT ya procesado por JwtAuthFilter.
 * Uso en controllers: RoleValidator.require(request, "ADMIN", "VETERINARIO");
 */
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
}
