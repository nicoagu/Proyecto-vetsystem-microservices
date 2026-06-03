package com.vetsystem.authservice.dto;

import com.vetsystem.authservice.User;
import jakarta.validation.constraints.*;

public record RegisterRequestDTO(
    @Email(message = "Email inválido")
    @NotBlank(message = "El email es obligatorio")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    String password,

    @NotNull(message = "El rol es obligatorio")
    User.Role role
) {}
