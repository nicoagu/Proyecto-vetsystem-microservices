package com.vetsystem.medicalrecordservice.dto;

import com.vetsystem.medicalrecordservice.MedicalRecord;
import java.time.LocalDateTime;

public record MedicalRecordResponseDTO(
    Long id,
    Long pacienteId,
    Long veterinarioId,
    Long citaId,
    String sintomas,
    String diagnostico,
    String tratamiento,
    String observaciones,
    Double temperaturaCelsius,
    Double pesoKg,
    LocalDateTime fechaConsulta,
    MedicalRecord.TipoConsulta tipoConsulta
) {
    public static MedicalRecordResponseDTO from(MedicalRecord r) {
        return new MedicalRecordResponseDTO(
            r.getId(), r.getPacienteId(), r.getVeterinarioId(), r.getCitaId(),
            r.getSintomas(), r.getDiagnostico(), r.getTratamiento(), r.getObservaciones(),
            r.getTemperaturaCelsius(), r.getPesoKg(), r.getFechaConsulta(), r.getTipoConsulta()
        );
    }
}
