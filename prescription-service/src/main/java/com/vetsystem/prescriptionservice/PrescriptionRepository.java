package com.vetsystem.prescriptionservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByPacienteId(Long pacienteId);
    List<Prescription> findByVeterinarioId(Long veterinarioId);
    List<Prescription> findByEstado(Prescription.Estado estado);
}
