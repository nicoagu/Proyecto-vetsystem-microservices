package com.vetsystem.billingservice.dto;

import com.vetsystem.billingservice.Factura;
import java.time.LocalDateTime;
import java.util.List;

public record FacturaResponseDTO(
    Long id,
    String numeroFactura,
    Long clienteId,
    Long citaId,
    LocalDateTime fechaEmision,
    Factura.Estado estado,
    Factura.MetodoPago metodoPago,
    Double subtotal,
    Double iva,
    Double total,
    String observaciones
) {
    public static FacturaResponseDTO from(Factura f) {
        return new FacturaResponseDTO(f.getId(), f.getNumeroFactura(), f.getClienteId(),
            f.getCitaId(), f.getFechaEmision(), f.getEstado(), f.getMetodoPago(),
            f.getSubtotal(), f.getIva(), f.getTotal(), f.getObservaciones());
    }
}
