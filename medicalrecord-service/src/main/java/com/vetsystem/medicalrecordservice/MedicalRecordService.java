package com.vetsystem.medicalrecordservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.List;

@Service
public class MedicalRecordService {

    private static final Logger log = LoggerFactory.getLogger(MedicalRecordService.class);
    private final MedicalRecordRepository repo;
    private final WebClient patientClient;

    public MedicalRecordService(MedicalRecordRepository repo, WebClient.Builder builder) {
        this.repo = repo;
        this.patientClient = builder.baseUrl("http://localhost:8083").build();
    }

    public MedicalRecord create(MedicalRecord record) {
        log.info("Creando registro médico — pacienteId: {} | vetId: {} | tipo: {}",
                record.getPacienteId(), record.getVeterinarioId(), record.getTipoConsulta());
        verificarPacienteExiste(record.getPacienteId());
        MedicalRecord saved = repo.save(record);
        log.info("Registro médico creado — id: {} | diagnóstico: {}",
                saved.getId(), saved.getDiagnostico());
        return saved;
    }

    private void verificarPacienteExiste(Long pacienteId) {
        try {
            Boolean exists = patientClient.get()
                    .uri("/api/patients/exists/" + pacienteId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .onErrorReturn(WebClientResponseException.class, false)
                    .onErrorReturn(Exception.class, false)
                    .block();
            if (!Boolean.TRUE.equals(exists)) {
                log.warn("Paciente no encontrado en patient-service — id: {}", pacienteId);
                throw new RuntimeException("Paciente no encontrado con ID: " + pacienteId);
            }
            log.debug("Paciente verificado exitosamente — id: {}", pacienteId);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Patient-service no disponible al verificar paciente {}: {}",
                    pacienteId, e.getMessage());
        }
    }

    public MedicalRecord getById(Long id) {
        log.debug("Buscando registro médico id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Registro médico no encontrado — id: {}", id);
                    return new RuntimeException("Registro médico no encontrado: " + id);
                });
    }

    public List<MedicalRecord> getByPaciente(Long pacienteId) {
        log.debug("Buscando historial del paciente id: {}", pacienteId);
        return repo.findByPacienteIdOrderByFechaConsultaDesc(pacienteId);
    }

    public List<MedicalRecord> getByVeterinario(Long veterinarioId) {
        log.debug("Buscando registros del veterinario id: {}", veterinarioId);
        return repo.findByVeterinarioId(veterinarioId);
    }

    public MedicalRecord update(Long id, MedicalRecord updated) {
        log.info("Actualizando registro médico id: {}", id);
        MedicalRecord r = getById(id);
        r.setSintomas(updated.getSintomas()); r.setDiagnostico(updated.getDiagnostico());
        r.setTratamiento(updated.getTratamiento()); r.setObservaciones(updated.getObservaciones());
        r.setTemperaturaCelsius(updated.getTemperaturaCelsius()); r.setPesoKg(updated.getPesoKg());
        r.setTipoConsulta(updated.getTipoConsulta());
        MedicalRecord saved = repo.save(r);
        log.info("Registro médico actualizado — id: {}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Eliminando registro médico id: {}", id);
        if (!repo.existsById(id)) {
            log.warn("Intento de eliminar registro inexistente — id: {}", id);
            throw new RuntimeException("Registro no encontrado: " + id);
        }
        repo.deleteById(id);
        log.info("Registro médico eliminado — id: {}", id);
    }
}
