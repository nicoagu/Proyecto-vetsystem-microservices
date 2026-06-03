package com.vetsystem.appointmentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);
    private final AppointmentRepository repo;
    private final WebClient notificationClient;

    public AppointmentService(AppointmentRepository repo, WebClient.Builder builder) {
        this.repo = repo;
        this.notificationClient = builder.baseUrl("http://localhost:8089").build();
    }

    public Appointment create(Appointment appointment) {
        log.info("Creando cita — pacienteId: {} | vetId: {} | fecha: {}",
                appointment.getPacienteId(), appointment.getVeterinarioId(), appointment.getFechaHora());
        validarDisponibilidad(appointment.getVeterinarioId(), appointment.getFechaHora());
        Appointment saved = repo.save(appointment);
        log.info("Cita creada — id: {} | estado: {}", saved.getId(), saved.getEstado());
        notificarCita(saved, "NUEVA_CITA");
        return saved;
    }

    private void validarDisponibilidad(Long vetId, LocalDateTime fechaHora) {
        LocalDateTime inicio = fechaHora.minusMinutes(29);
        LocalDateTime fin    = fechaHora.plusMinutes(29);
        List<Appointment> conflictos = repo.findByVeterinarioAndRango(vetId, inicio, fin);
        if (!conflictos.isEmpty()) {
            log.warn("Conflicto de horario — vetId: {} | fecha: {}", vetId, fechaHora);
            throw new RuntimeException(
                "El veterinario ya tiene una cita en ese horario. Por favor elija otro.");
        }
    }

    private void notificarCita(Appointment a, String tipo) {
        log.debug("Enviando notificación tipo: {} para clienteId: {}", tipo, a.getClienteId());
        try {
            notificationClient.post()
                    .uri("/api/notifications")
                    .bodyValue(new NotificationRequest(
                            a.getClienteId(), tipo,
                            "Cita " + a.getEstado() + " para el " + a.getFechaHora()))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .onErrorResume(WebClientResponseException.class, e -> {
                        log.warn("Notification-service no disponible (HTTP {}): {}",
                                e.getStatusCode(), e.getMessage());
                        return Mono.empty();
                    })
                    .onErrorResume(e -> {
                        log.error("Error inesperado al notificar: {}", e.getMessage());
                        return Mono.empty();
                    })
                    .subscribe();
        } catch (Exception e) {
            log.error("Error al enviar notificación (no crítico): {}", e.getMessage());
        }
    }

    public Appointment getById(Long id) {
        log.debug("Buscando cita id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Cita no encontrada — id: {}", id);
                    return new RuntimeException("Cita no encontrada con ID: " + id);
                });
    }

    public List<Appointment> getAll() { return repo.findAll(); }
    public List<Appointment> getByVeterinario(Long vetId) { return repo.findByVeterinarioId(vetId); }
    public List<Appointment> getByCliente(Long clienteId) { return repo.findByClienteId(clienteId); }

    public Appointment cambiarEstado(Long id, Appointment.Estado nuevoEstado) {
        log.info("Cambiando estado cita id: {} → {}", id, nuevoEstado);
        Appointment a = getById(id);
        validarTransicion(a.getEstado(), nuevoEstado);
        a.setEstado(nuevoEstado);
        Appointment saved = repo.save(a);
        log.info("Estado actualizado — cita id: {} | estado: {}", saved.getId(), saved.getEstado());
        notificarCita(saved, "CAMBIO_ESTADO");
        return saved;
    }

    private void validarTransicion(Appointment.Estado actual, Appointment.Estado nuevo) {
        if (actual == Appointment.Estado.COMPLETADA) {
            log.warn("Intento de modificar cita completada");
            throw new RuntimeException("No se puede modificar una cita ya completada");
        }
        if (actual == Appointment.Estado.CANCELADA) {
            log.warn("Intento de reactivar cita cancelada");
            throw new RuntimeException("No se puede reactivar una cita cancelada");
        }
    }

    public Appointment update(Long id, Appointment updated) {
        log.info("Actualizando cita id: {}", id);
        Appointment a = getById(id);
        if (!a.getFechaHora().equals(updated.getFechaHora()))
            validarDisponibilidad(updated.getVeterinarioId(), updated.getFechaHora());
        a.setFechaHora(updated.getFechaHora());
        a.setMotivo(updated.getMotivo());
        a.setObservaciones(updated.getObservaciones());
        Appointment saved = repo.save(a);
        log.info("Cita actualizada — id: {}", saved.getId());
        return saved;
    }

    public record NotificationRequest(Long usuarioId, String tipo, String mensaje) {}
}
