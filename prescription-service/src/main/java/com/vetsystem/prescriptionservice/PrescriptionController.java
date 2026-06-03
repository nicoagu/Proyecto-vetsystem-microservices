package com.vetsystem.prescriptionservice;

import com.vetsystem.prescriptionservice.config.RoleValidator;
import com.vetsystem.prescriptionservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService service;

    public PrescriptionController(PrescriptionService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<PrescriptionResponseDTO> create(@RequestBody @Valid PrescriptionRequestDTO dto,
                                                           HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        Prescription p = new Prescription();
        p.setPacienteId(dto.pacienteId()); p.setVeterinarioId(dto.veterinarioId());
        p.setRegistroMedicoId(dto.registroMedicoId()); p.setFechaVencimiento(dto.fechaVencimiento());
        p.setInstrucciones(dto.instrucciones());
        List<PrescriptionItem> items = dto.items().stream().map(i -> {
            PrescriptionItem item = new PrescriptionItem();
            item.setMedicamentoId(i.medicamentoId()); item.setNombreMedicamento(i.nombreMedicamento());
            item.setCantidad(i.cantidad()); item.setDosis(i.dosis()); item.setDuracionDias(i.duracionDias());
            return item;
        }).collect(Collectors.toList());
        p.setItems(items);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PrescriptionResponseDTO.from(service.create(p)));
    }

    @GetMapping
    public ResponseEntity<List<PrescriptionResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(service.getAll().stream().map(PrescriptionResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrescriptionResponseDTO> getById(@PathVariable Long id,
                                                            HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(PrescriptionResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<PrescriptionResponseDTO>> getByPaciente(@PathVariable Long pacienteId,
                                                                         HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.getByPaciente(pacienteId).stream()
                .map(PrescriptionResponseDTO::from).toList());
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PrescriptionResponseDTO> cancelar(@PathVariable Long id,
                                                             HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        return ResponseEntity.ok(PrescriptionResponseDTO.from(service.cancelar(id)));
    }
}
