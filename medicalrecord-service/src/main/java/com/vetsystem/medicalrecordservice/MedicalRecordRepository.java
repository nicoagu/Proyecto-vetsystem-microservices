package com.vetsystem.medicalrecordservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {
    List<MedicalRecord> findByPacienteIdOrderByFechaConsultaDesc(Long pacienteId);
    List<MedicalRecord> findByVeterinarioId(Long veterinarioId);
    List<MedicalRecord> findByCitaId(Long citaId);
}
