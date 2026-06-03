package com.vetsystem.inventoryservice.dto;

import com.vetsystem.inventoryservice.Medicamento;
import java.time.LocalDate;

public record MedicamentoResponseDTO(
    Long id,
    String nombre,
    String descripcion,
    String principioActivo,
    String laboratorio,
    Integer stockActual,
    Integer stockMinimo,
    boolean stockBajo,
    Double precioUnitario,
    String unidadMedida,
    LocalDate fechaVencimiento
) {
    public static MedicamentoResponseDTO from(Medicamento m) {
        return new MedicamentoResponseDTO(m.getId(), m.getNombre(), m.getDescripcion(),
            m.getPrincipioActivo(), m.getLaboratorio(), m.getStockActual(), m.getStockMinimo(),
            m.getStockActual() <= m.getStockMinimo(),
            m.getPrecioUnitario(), m.getUnidadMedida(), m.getFechaVencimiento());
    }
}
