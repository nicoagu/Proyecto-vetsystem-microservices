package com.vetsystem.appointmentservice.dto;

import com.vetsystem.appointmentservice.Appointment;
import java.time.LocalDateTime;

public record AppointmentResponseDTO(
    Long id,
    Long pacienteId,
    Long veterinarioId,
    Long clienteId,
    LocalDateTime fechaHora,
    String motivo,
    Appointment.Estado estado,
    String observaciones
) {
    public static AppointmentResponseDTO from(Appointment a) {
        return new AppointmentResponseDTO(a.getId(), a.getPacienteId(), a.getVeterinarioId(),
            a.getClienteId(), a.getFechaHora(), a.getMotivo(), a.getEstado(), a.getObservaciones());
    }
}
