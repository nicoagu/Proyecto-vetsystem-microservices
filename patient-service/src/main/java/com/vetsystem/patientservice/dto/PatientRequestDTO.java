package com.vetsystem.patientservice.dto;

import com.vetsystem.patientservice.Patient;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record PatientRequestDTO(
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    @NotBlank(message = "La especie es obligatoria") String especie,
    String raza,
    Patient.Sexo sexo,
    LocalDate fechaNacimiento,
    @Positive(message = "El peso debe ser positivo") Double pesoKg,
    String colorPelaje,
    @NotNull(message = "El propietarioId es obligatorio") Long propietarioId
) {}
