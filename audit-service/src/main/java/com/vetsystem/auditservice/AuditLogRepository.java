package com.vetsystem.auditservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUsuarioId(Long usuarioId);
    List<AuditLog> findByEntidad(String entidad);
    List<AuditLog> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
    List<AuditLog> findByAccion(String accion);
}
