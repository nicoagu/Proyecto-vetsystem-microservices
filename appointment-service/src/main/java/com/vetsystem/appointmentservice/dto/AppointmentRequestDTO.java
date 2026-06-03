package com.vetsystem.appointmentservice.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record AppointmentRequestDTO(
    @NotNull(message = "pacienteId es obligatorio") Long pacienteId,
    @NotNull(message = "veterinarioId es obligatorio") Long veterinarioId,
    @NotNull(message = "clienteId es obligatorio") Long clienteId,
    @NotNull(message = "fechaHora es obligatoria")
    @Future(message = "La cita debe ser en el futuro")
    LocalDateTime fechaHora,
    @NotBlank(message = "El motivo es obligatorio") String motivo,
    String observaciones
) {}
