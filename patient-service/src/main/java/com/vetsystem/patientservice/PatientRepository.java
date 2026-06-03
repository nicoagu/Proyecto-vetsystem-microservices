package com.vetsystem.patientservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByPropietarioId(Long propietarioId);
    List<Patient> findByEspecie(String especie);
    List<Patient> findByActivoTrue();
}
