package com.vetsystem.billingservice.dto;

import com.vetsystem.billingservice.FacturaItem;
import jakarta.validation.constraints.*;

public record FacturaItemDTO(
    @NotBlank String descripcion,
    @Positive Integer cantidad,
    @Positive Double precioUnitario,
    FacturaItem.TipoItem tipo
) {}
