package com.vetsystem.auditservice.dto;

import com.vetsystem.auditservice.AuditLog;
import jakarta.validation.constraints.NotBlank;

public record AuditLogRequestDTO(
    Long usuarioId,
    @NotBlank(message = "La acción es obligatoria") String accion,
    @NotBlank(message = "La entidad es obligatoria") String entidad,
    Long entidadId,
    String detalle,
    String ip,
    AuditLog.Resultado resultado
) {}
