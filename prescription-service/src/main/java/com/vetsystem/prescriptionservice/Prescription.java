package com.vetsystem.prescriptionservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "prescriptions")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "paciente_id", nullable = false)
    private Long pacienteId;

    @Column(name = "veterinario_id", nullable = false)
    private Long veterinarioId;

    @Column(name = "registro_id")
    private Long registroMedicoId;

    @NotNull
    private LocalDate fechaEmision = LocalDate.now();

    private LocalDate fechaVencimiento;

    private String instrucciones;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.ACTIVA;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "prescription")
    private List<PrescriptionItem> items;

    public enum Estado { ACTIVA, DISPENSADA, VENCIDA, CANCELADA }

    public Long getId() { return id; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public Long getVeterinarioId() { return veterinarioId; }
    public void setVeterinarioId(Long veterinarioId) { this.veterinarioId = veterinarioId; }
    public Long getRegistroMedicoId() { return registroMedicoId; }
    public void setRegistroMedicoId(Long registroMedicoId) { this.registroMedicoId = registroMedicoId; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate f) { this.fechaVencimiento = f; }
    public String getInstrucciones() { return instrucciones; }
    public void setInstrucciones(String instrucciones) { this.instrucciones = instrucciones; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public List<PrescriptionItem> getItems() { return items; }
    public void setItems(List<PrescriptionItem> items) { this.items = items; }
}
