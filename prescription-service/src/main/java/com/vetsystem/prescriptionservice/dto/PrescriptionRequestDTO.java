package com.vetsystem.prescriptionservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record PrescriptionRequestDTO(
    @NotNull(message = "pacienteId es obligatorio") Long pacienteId,
    @NotNull(message = "veterinarioId es obligatorio") Long veterinarioId,
    Long registroMedicoId,
    @Future(message = "La fecha de vencimiento debe ser futura") LocalDate fechaVencimiento,
    String instrucciones,
    @NotEmpty(message = "Debe incluir al menos un medicamento")
    @Valid List<PrescriptionItemRequestDTO> items
) {}
