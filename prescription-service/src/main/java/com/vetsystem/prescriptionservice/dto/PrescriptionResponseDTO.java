package com.vetsystem.prescriptionservice.dto;

import com.vetsystem.prescriptionservice.Prescription;
import java.time.LocalDate;
import java.util.List;

public record PrescriptionResponseDTO(
    Long id,
    Long pacienteId,
    Long veterinarioId,
    Long registroMedicoId,
    LocalDate fechaEmision,
    LocalDate fechaVencimiento,
    String instrucciones,
    Prescription.Estado estado,
    List<ItemDTO> items
) {
    public record ItemDTO(Long medicamentoId, String nombreMedicamento,
                          Integer cantidad, String dosis, Integer duracionDias) {}

    public static PrescriptionResponseDTO from(Prescription p) {
        List<ItemDTO> items = p.getItems() == null ? List.of() :
            p.getItems().stream().map(i -> new ItemDTO(
                i.getMedicamentoId(), i.getNombreMedicamento(),
                i.getCantidad(), i.getDosis(), i.getDuracionDias()
            )).toList();
        return new PrescriptionResponseDTO(p.getId(), p.getPacienteId(), p.getVeterinarioId(),
            p.getRegistroMedicoId(), p.getFechaEmision(), p.getFechaVencimiento(),
            p.getInstrucciones(), p.getEstado(), items);
    }
}
