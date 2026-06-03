package com.vetsystem.prescriptionservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.util.List;

@Service
public class PrescriptionService {

    private static final Logger log = LoggerFactory.getLogger(PrescriptionService.class);
    private final PrescriptionRepository repo;
    private final WebClient inventoryClient;

    public PrescriptionService(PrescriptionRepository repo, WebClient.Builder builder) {
        this.repo = repo;
        this.inventoryClient = builder.baseUrl("http://localhost:8087").build();
    }

    public Prescription create(Prescription prescription) {
        log.info("Creando prescripción — pacienteId: {} | vetId: {} | ítems: {}",
                prescription.getPacienteId(), prescription.getVeterinarioId(),
                prescription.getItems() != null ? prescription.getItems().size() : 0);

        if (prescription.getItems() != null) {
            for (PrescriptionItem item : prescription.getItems()) {
                item.setPrescription(prescription);
                verificarYDescontarStock(item);
            }
        }
        Prescription saved = repo.save(prescription);
        log.info("Prescripción creada — id: {} | estado: {}", saved.getId(), saved.getEstado());
        return saved;
    }

    private void verificarYDescontarStock(PrescriptionItem item) {
        log.debug("Verificando stock — medicamentoId: {} | cantidad: {}",
                item.getMedicamentoId(), item.getCantidad());
        try {
            Boolean disponible = inventoryClient.get()
                    .uri("/api/inventory/" + item.getMedicamentoId()
                            + "/disponible?cantidad=" + item.getCantidad())
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .onErrorReturn(WebClientResponseException.class, false)
                    .onErrorReturn(Exception.class, false)
                    .block();

            if (!Boolean.TRUE.equals(disponible)) {
                log.warn("Stock insuficiente — medicamento: {} | cantidad requerida: {}",
                        item.getNombreMedicamento(), item.getCantidad());
                throw new RuntimeException("Stock insuficiente o medicamento no encontrado: "
                        + item.getNombreMedicamento());
            }

            inventoryClient.patch()
                    .uri("/api/inventory/" + item.getMedicamentoId()
                            + "/descontar?cantidad=" + item.getCantidad())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .onErrorResume(e -> {
                        log.error("Error al descontar stock medicamento {}: {}",
                                item.getMedicamentoId(), e.getMessage());
                        return Mono.empty();
                    })
                    .block();

            log.info("Stock descontado — medicamento: {} | cantidad: {}",
                    item.getNombreMedicamento(), item.getCantidad());

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Inventory-service no disponible al verificar medicamento {}: {}",
                    item.getMedicamentoId(), e.getMessage());
        }
    }

    public Prescription getById(Long id) {
        log.debug("Buscando prescripción id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Prescripción no encontrada — id: {}", id);
                    return new RuntimeException("Prescripción no encontrada: " + id);
                });
    }

    public List<Prescription> getByPaciente(Long pacienteId) {
        log.debug("Buscando prescripciones paciente id: {}", pacienteId);
        return repo.findByPacienteId(pacienteId);
    }

    public List<Prescription> getAll() { return repo.findAll(); }

    public Prescription cancelar(Long id) {
        log.info("Cancelando prescripción id: {}", id);
        Prescription p = getById(id);
        if (p.getEstado() == Prescription.Estado.DISPENSADA) {
            log.warn("Intento de cancelar prescripción dispensada — id: {}", id);
            throw new RuntimeException("No se puede cancelar una prescripción ya dispensada");
        }
        if (p.getEstado() == Prescription.Estado.CANCELADA) {
            log.warn("Prescripción ya cancelada — id: {}", id);
            throw new RuntimeException("La prescripción ya está cancelada");
        }
        p.setEstado(Prescription.Estado.CANCELADA);
        Prescription saved = repo.save(p);
        log.info("Prescripción cancelada — id: {}", saved.getId());
        return saved;
    }
}
