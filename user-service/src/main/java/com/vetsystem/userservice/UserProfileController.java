package com.vetsystem.userservice;

import com.vetsystem.userservice.config.RoleValidator;
import com.vetsystem.userservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserProfileService service;

    public UserProfileController(UserProfileService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<UserProfileResponseDTO> create(@RequestBody @Valid UserProfileRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserProfileResponseDTO.from(service.create(toEntity(dto))));
    }

    @GetMapping
    public ResponseEntity<List<UserProfileResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getAll().stream().map(UserProfileResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponseDTO> getById(@PathVariable Long id,
                                                           HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/auth/{authUserId}")
    public ResponseEntity<UserProfileResponseDTO> getByAuthUserId(@PathVariable Long authUserId,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.getByAuthUserId(authUserId)));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserProfileResponseDTO>> getByRole(@PathVariable UserProfile.Role role,
                                                                    HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA");
        return ResponseEntity.ok(service.getByRole(role).stream()
                .map(UserProfileResponseDTO::from).toList());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserProfileResponseDTO> update(@PathVariable Long id,
                                                          @RequestBody @Valid UserProfileRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(UserProfileResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private UserProfile toEntity(UserProfileRequestDTO dto) {
        UserProfile p = new UserProfile();
        p.setAuthUserId(dto.authUserId()); p.setNombres(dto.nombres());
        p.setApellidos(dto.apellidos()); p.setTelefono(dto.telefono());
        p.setDireccion(dto.direccion()); p.setRole(dto.role());
        p.setEspecialidad(dto.especialidad());
        return p;
    }
}
