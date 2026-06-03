package com.vetsystem.patientservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientService.class);
    private final PatientRepository repo;

    public PatientService(PatientRepository repo) { this.repo = repo; }

    public Patient create(Patient patient) {
        log.info("Registrando paciente: {} | especie: {} | propietarioId: {}",
                patient.getNombre(), patient.getEspecie(), patient.getPropietarioId());
        Patient saved = repo.save(patient);
        log.info("Paciente registrado — id: {} | nombre: {}", saved.getId(), saved.getNombre());
        return saved;
    }

    public Patient getById(Long id) {
        log.debug("Buscando paciente id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Paciente no encontrado — id: {}", id);
                    return new RuntimeException("Paciente no encontrado: " + id);
                });
    }

    public List<Patient> getAll() {
        log.debug("Listando pacientes activos");
        return repo.findByActivoTrue();
    }

    public List<Patient> getByPropietario(Long propietarioId) {
        log.debug("Buscando pacientes del propietario id: {}", propietarioId);
        return repo.findByPropietarioId(propietarioId);
    }

    public Patient update(Long id, Patient updated) {
        log.info("Actualizando paciente id: {}", id);
        Patient p = getById(id);
        p.setNombre(updated.getNombre()); p.setEspecie(updated.getEspecie());
        p.setRaza(updated.getRaza()); p.setSexo(updated.getSexo());
        p.setFechaNacimiento(updated.getFechaNacimiento()); p.setPesoKg(updated.getPesoKg());
        p.setColorPelaje(updated.getColorPelaje());
        Patient saved = repo.save(p);
        log.info("Paciente actualizado — id: {}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Eliminando (soft delete) paciente id: {}", id);
        Patient p = getById(id);
        p.setActivo(false);
        repo.save(p);
        log.info("Paciente desactivado — id: {}", id);
    }

    public boolean exists(Long id) {
        boolean exists = repo.existsById(id);
        log.debug("Verificación existencia paciente id: {} → {}", id, exists);
        return exists;
    }
}
