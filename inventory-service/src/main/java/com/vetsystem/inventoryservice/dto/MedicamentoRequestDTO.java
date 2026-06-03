package com.vetsystem.inventoryservice.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MedicamentoRequestDTO(
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    String descripcion,
    @NotBlank(message = "El principio activo es obligatorio") String principioActivo,
    String laboratorio,
    @Min(value = 0, message = "Stock no puede ser negativo") Integer stockActual,
    @Min(value = 0, message = "Stock mínimo no puede ser negativo") Integer stockMinimo,
    @Positive(message = "El precio debe ser positivo") Double precioUnitario,
    String unidadMedida,
    LocalDate fechaVencimiento
) {}
