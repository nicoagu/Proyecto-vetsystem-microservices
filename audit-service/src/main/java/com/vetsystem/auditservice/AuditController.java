package com.vetsystem.auditservice;

import com.vetsystem.auditservice.config.RoleValidator;
import com.vetsystem.auditservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService service;

    public AuditController(AuditService service) { this.service = service; }

    // Endpoint interno — llamado por cualquier microservicio
    @PostMapping
    public ResponseEntity<AuditLogResponseDTO> registrar(@RequestBody @Valid AuditLogRequestDTO dto) {
        AuditLog log = new AuditLog();
        log.setUsuarioId(dto.usuarioId()); log.setAccion(dto.accion());
        log.setEntidad(dto.entidad()); log.setEntidadId(dto.entidadId());
        log.setDetalle(dto.detalle()); log.setIp(dto.ip());
        if (dto.resultado() != null) log.setResultado(dto.resultado());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AuditLogResponseDTO.from(service.registrar(log)));
    }

    @GetMapping
    public ResponseEntity<List<AuditLogResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(AuditLogResponseDTO::from).toList());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<AuditLogResponseDTO>> getByUsuario(@PathVariable Long usuarioId,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getByUsuario(usuarioId).stream()
                .map(AuditLogResponseDTO::from).toList());
    }

    @GetMapping("/entidad/{entidad}")
    public ResponseEntity<List<AuditLogResponseDTO>> getByEntidad(@PathVariable String entidad,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getByEntidad(entidad).stream()
                .map(AuditLogResponseDTO::from).toList());
    }

    @GetMapping("/accion/{accion}")
    public ResponseEntity<List<AuditLogResponseDTO>> getByAccion(@PathVariable String accion,
                                                                   HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getByAccion(accion).stream()
                .map(AuditLogResponseDTO::from).toList());
    }

    @GetMapping("/rango")
    public ResponseEntity<List<AuditLogResponseDTO>> getByRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin,
            HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getByRangoFechas(inicio, fin).stream()
                .map(AuditLogResponseDTO::from).toList());
    }
}
