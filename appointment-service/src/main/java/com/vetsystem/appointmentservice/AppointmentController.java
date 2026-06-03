package com.vetsystem.appointmentservice;

import com.vetsystem.appointmentservice.config.RoleValidator;
import com.vetsystem.appointmentservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<AppointmentResponseDTO> create(@RequestBody @Valid AppointmentRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "CLIENTE");
        Appointment a = new Appointment();
        a.setPacienteId(dto.pacienteId()); a.setVeterinarioId(dto.veterinarioId());
        a.setClienteId(dto.clienteId()); a.setFechaHora(dto.fechaHora());
        a.setMotivo(dto.motivo()); a.setObservaciones(dto.observaciones());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(AppointmentResponseDTO.from(service.create(a)));
    }

    @GetMapping
    public ResponseEntity<List<AppointmentResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "VETERINARIO");
        return ResponseEntity.ok(service.getAll().stream().map(AppointmentResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> getById(@PathVariable Long id,
                                                           HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "VETERINARIO", "CLIENTE");
        return ResponseEntity.ok(AppointmentResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/veterinario/{vetId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getByVeterinario(@PathVariable Long vetId,
                                                                           HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(service.getByVeterinario(vetId).stream()
                .map(AppointmentResponseDTO::from).toList());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<AppointmentResponseDTO>> getByCliente(@PathVariable Long clienteId,
                                                                       HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.getByCliente(clienteId).stream()
                .map(AppointmentResponseDTO::from).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponseDTO> update(@PathVariable Long id,
                                                          @RequestBody @Valid AppointmentRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA");
        Appointment a = new Appointment();
        a.setFechaHora(dto.fechaHora()); a.setMotivo(dto.motivo());
        a.setVeterinarioId(dto.veterinarioId()); a.setObservaciones(dto.observaciones());
        return ResponseEntity.ok(AppointmentResponseDTO.from(service.update(id, a)));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<AppointmentResponseDTO> cambiarEstado(@PathVariable Long id,
                                                                  @RequestParam Appointment.Estado estado,
                                                                  HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "VETERINARIO");
        return ResponseEntity.ok(AppointmentResponseDTO.from(service.cambiarEstado(id, estado)));
    }
}
