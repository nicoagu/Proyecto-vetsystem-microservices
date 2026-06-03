package com.vetsystem.billingservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record FacturaRequestDTO(
    @NotNull(message = "clienteId es obligatorio") Long clienteId,
    Long citaId,
    String observaciones,
    @NotEmpty(message = "Debe incluir al menos un ítem")
    @Valid List<FacturaItemDTO> items
) {}
