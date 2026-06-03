package com.vetsystem.auditservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) { this.repo = repo; }

    public AuditLog registrar(AuditLog auditLog) {
        log.info("Registrando auditoría — acción: {} | entidad: {} | entidadId: {} | usuario: {}",
                auditLog.getAccion(), auditLog.getEntidad(),
                auditLog.getEntidadId(), auditLog.getUsuarioId());
        AuditLog saved = repo.save(auditLog);
        if (saved.getResultado() == AuditLog.Resultado.FALLIDO)
            log.warn("Acción FALLIDA registrada — acción: {} | entidad: {} | detalle: {}",
                    saved.getAccion(), saved.getEntidad(), saved.getDetalle());
        return saved;
    }

    public List<AuditLog> getAll()                  { return repo.findAll(); }
    public List<AuditLog> getByUsuario(Long id)     { return repo.findByUsuarioId(id); }
    public List<AuditLog> getByEntidad(String e)    { return repo.findByEntidad(e); }
    public List<AuditLog> getByAccion(String a)     { return repo.findByAccion(a); }
    public List<AuditLog> getByRangoFechas(LocalDateTime i, LocalDateTime f) {
        return repo.findByFechaHoraBetween(i, f);
    }
}
