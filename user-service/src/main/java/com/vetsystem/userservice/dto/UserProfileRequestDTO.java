package com.vetsystem.userservice.dto;

import com.vetsystem.userservice.UserProfile;
import jakarta.validation.constraints.*;

public record UserProfileRequestDTO(
    @NotNull(message = "authUserId es obligatorio") Long authUserId,
    @NotBlank(message = "Nombres son obligatorios") String nombres,
    @NotBlank(message = "Apellidos son obligatorios") String apellidos,
    @Pattern(regexp = "\\d{8,12}", message = "Teléfono debe tener 8-12 dígitos") String telefono,
    String direccion,
    @NotNull(message = "El rol es obligatorio") UserProfile.Role role,
    String especialidad
) {}
