package com.vetsystem.medicalrecordservice;

import com.vetsystem.medicalrecordservice.config.RoleValidator;
import com.vetsystem.medicalrecordservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/records")
public class MedicalRecordController {

    private final MedicalRecordService service;

    public MedicalRecordController(MedicalRecordService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<MedicalRecordResponseDTO> create(@RequestBody @Valid MedicalRecordRequestDTO dto,
                                                            HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        MedicalRecord r = toEntity(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MedicalRecordResponseDTO.from(service.create(r)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecordResponseDTO> getById(@PathVariable Long id,
                                                             HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(MedicalRecordResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>> getByPaciente(@PathVariable Long pacienteId,
                                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.getByPaciente(pacienteId).stream()
                .map(MedicalRecordResponseDTO::from).toList());
    }

    @GetMapping("/veterinario/{vetId}")
    public ResponseEntity<List<MedicalRecordResponseDTO>> getByVeterinario(@PathVariable Long vetId,
                                                                             HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        return ResponseEntity.ok(service.getByVeterinario(vetId).stream()
                .map(MedicalRecordResponseDTO::from).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicalRecordResponseDTO> update(@PathVariable Long id,
                                                            @RequestBody @Valid MedicalRecordRequestDTO dto,
                                                            HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        return ResponseEntity.ok(MedicalRecordResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private MedicalRecord toEntity(MedicalRecordRequestDTO dto) {
        MedicalRecord r = new MedicalRecord();
        r.setPacienteId(dto.pacienteId()); r.setVeterinarioId(dto.veterinarioId());
        r.setCitaId(dto.citaId()); r.setSintomas(dto.sintomas());
        r.setDiagnostico(dto.diagnostico()); r.setTratamiento(dto.tratamiento());
        r.setObservaciones(dto.observaciones()); r.setTemperaturaCelsius(dto.temperaturaCelsius());
        r.setPesoKg(dto.pesoKg()); r.setTipoConsulta(dto.tipoConsulta());
        return r;
    }
}
