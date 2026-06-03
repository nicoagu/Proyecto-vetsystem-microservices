package com.vetsystem.auditservice.dto;

import com.vetsystem.auditservice.AuditLog;
import java.time.LocalDateTime;

public record AuditLogResponseDTO(
    Long id,
    Long usuarioId,
    String accion,
    String entidad,
    Long entidadId,
    String detalle,
    String ip,
    LocalDateTime fechaHora,
    AuditLog.Resultado resultado
) {
    public static AuditLogResponseDTO from(AuditLog l) {
        return new AuditLogResponseDTO(l.getId(), l.getUsuarioId(), l.getAccion(),
            l.getEntidad(), l.getEntidadId(), l.getDetalle(), l.getIp(),
            l.getFechaHora(), l.getResultado());
    }
}
