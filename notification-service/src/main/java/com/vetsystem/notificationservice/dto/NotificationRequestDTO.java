package com.vetsystem.notificationservice.dto;

import com.vetsystem.notificationservice.Notification;
import jakarta.validation.constraints.*;

public record NotificationRequestDTO(
    @NotNull(message = "usuarioId es obligatorio") Long usuarioId,
    @NotBlank(message = "El tipo es obligatorio") String tipo,
    @NotBlank(message = "El mensaje es obligatorio") String mensaje,
    Notification.Canal canal
) {}
