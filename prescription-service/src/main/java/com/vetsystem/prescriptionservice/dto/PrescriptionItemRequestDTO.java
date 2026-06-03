package com.vetsystem.prescriptionservice.dto;

import jakarta.validation.constraints.*;

public record PrescriptionItemRequestDTO(
    @NotNull(message = "medicamentoId es obligatorio") Long medicamentoId,
    @NotBlank(message = "El nombre del medicamento es obligatorio") String nombreMedicamento,
    @Positive(message = "La cantidad debe ser positiva") Integer cantidad,
    @NotBlank(message = "La dosis es obligatoria") String dosis,
    @Positive(message = "La duración debe ser positiva") Integer duracionDias
) {}
