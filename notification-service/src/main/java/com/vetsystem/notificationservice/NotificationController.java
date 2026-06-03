package com.vetsystem.notificationservice;

import com.vetsystem.notificationservice.config.RoleValidator;
import com.vetsystem.notificationservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    // Endpoint interno — llamado por appointment-service, sin validación de rol
    @PostMapping
    public ResponseEntity<NotificationResponseDTO> create(@RequestBody @Valid NotificationRequestDTO dto) {
        Notification n = new Notification();
        n.setUsuarioId(dto.usuarioId()); n.setTipo(dto.tipo()); n.setMensaje(dto.mensaje());
        if (dto.canal() != null) n.setCanal(dto.canal());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NotificationResponseDTO.from(service.create(n)));
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(NotificationResponseDTO::from).toList());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<NotificationResponseDTO>> getByUsuario(@PathVariable Long usuarioId,
                                                                        HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.getByUsuario(usuarioId).stream()
                .map(NotificationResponseDTO::from).toList());
    }

    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public ResponseEntity<Long> countNoLeidas(@PathVariable Long usuarioId,
                                               HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.countNoLeidas(usuarioId));
    }

    @PatchMapping("/{id}/leida")
    public ResponseEntity<NotificationResponseDTO> marcarLeida(@PathVariable Long id,
                                                                HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(NotificationResponseDTO.from(service.marcarLeida(id)));
    }
}
