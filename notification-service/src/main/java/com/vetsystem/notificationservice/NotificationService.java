package com.vetsystem.notificationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) { this.repo = repo; }

    public Notification create(Notification notification) {
        log.info("Creando notificación — usuarioId: {} | tipo: {}",
                notification.getUsuarioId(), notification.getTipo());
        Notification saved = repo.save(notification);
        saved.setEstado(Notification.Estado.ENVIADA);
        saved.setFechaEnvio(LocalDateTime.now());
        saved = repo.save(saved);
        log.info("Notificación enviada — id: {} | canal: {}", saved.getId(), saved.getCanal());
        return saved;
    }

    public List<Notification> getByUsuario(Long usuarioId) {
        log.debug("Listando notificaciones de usuarioId: {}", usuarioId);
        return repo.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    public long countNoLeidas(Long usuarioId) {
        long count = repo.countByUsuarioIdAndEstado(usuarioId, Notification.Estado.ENVIADA);
        log.debug("Notificaciones no leídas para usuarioId: {} → {}", usuarioId, count);
        return count;
    }

    public Notification marcarLeida(Long id) {
        log.info("Marcando notificación como leída — id: {}", id);
        Notification n = repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Notificación no encontrada — id: {}", id);
                    return new RuntimeException("Notificación no encontrada: " + id);
                });
        n.setEstado(Notification.Estado.LEIDA);
        return repo.save(n);
    }

    public List<Notification> getAll() { return repo.findAll(); }
}
