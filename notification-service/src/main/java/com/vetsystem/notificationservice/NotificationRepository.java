package com.vetsystem.notificationservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
    List<Notification> findByEstado(Notification.Estado estado);
    long countByUsuarioIdAndEstado(Long usuarioId, Notification.Estado estado);
}
