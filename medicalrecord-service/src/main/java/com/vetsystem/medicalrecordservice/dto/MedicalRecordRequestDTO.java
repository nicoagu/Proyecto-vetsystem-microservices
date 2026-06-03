package com.vetsystem.medicalrecordservice.dto;

import com.vetsystem.medicalrecordservice.MedicalRecord;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record MedicalRecordRequestDTO(
    @NotNull(message = "pacienteId es obligatorio") Long pacienteId,
    @NotNull(message = "veterinarioId es obligatorio") Long veterinarioId,
    Long citaId,
    @NotBlank(message = "Los síntomas son obligatorios") String sintomas,
    @NotBlank(message = "El diagnóstico es obligatorio") String diagnostico,
    String tratamiento,
    String observaciones,
    @DecimalMin(value = "35.0", message = "Temperatura mínima 35°C")
    @DecimalMax(value = "42.0", message = "Temperatura máxima 42°C")
    Double temperaturaCelsius,
    @Positive(message = "El peso debe ser positivo") Double pesoKg,
    MedicalRecord.TipoConsulta tipoConsulta
) {}
