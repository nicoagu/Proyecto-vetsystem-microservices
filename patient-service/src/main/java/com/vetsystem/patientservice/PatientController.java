package com.vetsystem.patientservice;

import com.vetsystem.patientservice.config.RoleValidator;
import com.vetsystem.patientservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<PatientResponseDTO> create(@RequestBody @Valid PatientRequestDTO dto,
                                                      HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "VETERINARIO");
        Patient p = toEntity(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PatientResponseDTO.from(service.create(p)));
    }

    @GetMapping
    public ResponseEntity<List<PatientResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(service.getAll().stream().map(PatientResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> getById(@PathVariable Long id,
                                                       HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(PatientResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<List<PatientResponseDTO>> getByPropietario(@PathVariable Long propietarioId,
                                                                       HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.getByPropietario(propietarioId).stream()
                .map(PatientResponseDTO::from).toList());
    }

    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> exists(@PathVariable Long id) {
        // Endpoint interno para inter-service communication, no requiere rol
        return ResponseEntity.ok(service.exists(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PatientResponseDTO> update(@PathVariable Long id,
                                                      @RequestBody @Valid PatientRequestDTO dto,
                                                      HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(PatientResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Patient toEntity(PatientRequestDTO dto) {
        Patient p = new Patient();
        p.setNombre(dto.nombre()); p.setEspecie(dto.especie()); p.setRaza(dto.raza());
        p.setSexo(dto.sexo()); p.setFechaNacimiento(dto.fechaNacimiento());
        p.setPesoKg(dto.pesoKg()); p.setColorPelaje(dto.colorPelaje());
        p.setPropietarioId(dto.propietarioId());
        return p;
    }
}
