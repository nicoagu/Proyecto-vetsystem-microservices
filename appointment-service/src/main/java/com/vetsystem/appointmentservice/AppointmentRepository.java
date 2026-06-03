package com.vetsystem.appointmentservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByVeterinarioId(Long veterinarioId);
    List<Appointment> findByClienteId(Long clienteId);
    List<Appointment> findByPacienteId(Long pacienteId);
    List<Appointment> findByEstado(Appointment.Estado estado);

    @Query("SELECT a FROM Appointment a WHERE a.veterinarioId = :vetId AND a.fechaHora BETWEEN :inicio AND :fin AND a.estado != 'CANCELADA'")
    List<Appointment> findByVeterinarioAndRango(Long vetId, LocalDateTime inicio, LocalDateTime fin);
}
