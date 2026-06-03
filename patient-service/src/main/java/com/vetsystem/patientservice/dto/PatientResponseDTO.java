package com.vetsystem.patientservice.dto;

import com.vetsystem.patientservice.Patient;
import java.time.LocalDate;

public record PatientResponseDTO(
    Long id,
    String nombre,
    String especie,
    String raza,
    Patient.Sexo sexo,
    LocalDate fechaNacimiento,
    Double pesoKg,
    String colorPelaje,
    Long propietarioId,
    boolean activo
) {
    public static PatientResponseDTO from(Patient p) {
        return new PatientResponseDTO(p.getId(), p.getNombre(), p.getEspecie(),
            p.getRaza(), p.getSexo(), p.getFechaNacimiento(), p.getPesoKg(),
            p.getColorPelaje(), p.getPropietarioId(), p.isActivo());
    }
}
