package com.vetsystem.inventoryservice;

import com.vetsystem.inventoryservice.config.RoleValidator;
import com.vetsystem.inventoryservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<MedicamentoResponseDTO> create(@RequestBody @Valid MedicamentoRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MedicamentoResponseDTO.from(service.create(toEntity(dto))));
    }

    @GetMapping
    public ResponseEntity<List<MedicamentoResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(service.getAll().stream().map(MedicamentoResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicamentoResponseDTO> getById(@PathVariable Long id,
                                                           HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(MedicamentoResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/stock-bajo")
    public ResponseEntity<List<MedicamentoResponseDTO>> getStockBajo(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        return ResponseEntity.ok(service.getStockBajo().stream().map(MedicamentoResponseDTO::from).toList());
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<MedicamentoResponseDTO>> buscar(@RequestParam String nombre,
                                                                HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO", "RECEPCIONISTA");
        return ResponseEntity.ok(service.buscar(nombre).stream().map(MedicamentoResponseDTO::from).toList());
    }

    // Endpoints internos usados por prescription-service — sin validación de rol
    @GetMapping("/{id}/disponible")
    public ResponseEntity<Boolean> isDisponible(@PathVariable Long id, @RequestParam Integer cantidad) {
        return ResponseEntity.ok(service.isDisponible(id, cantidad));
    }

    @PatchMapping("/{id}/descontar")
    public ResponseEntity<MedicamentoResponseDTO> descontar(@PathVariable Long id,
                                                             @RequestParam Integer cantidad) {
        return ResponseEntity.ok(MedicamentoResponseDTO.from(service.descontar(id, cantidad)));
    }

    @PatchMapping("/{id}/recargar")
    public ResponseEntity<MedicamentoResponseDTO> recargar(@PathVariable Long id,
                                                            @RequestParam Integer cantidad,
                                                            HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(MedicamentoResponseDTO.from(service.recargar(id, cantidad)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MedicamentoResponseDTO> update(@PathVariable Long id,
                                                          @RequestBody @Valid MedicamentoRequestDTO dto,
                                                          HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(MedicamentoResponseDTO.from(service.update(id, toEntity(dto))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Medicamento toEntity(MedicamentoRequestDTO dto) {
        Medicamento m = new Medicamento();
        m.setNombre(dto.nombre()); m.setDescripcion(dto.descripcion());
        m.setPrincipioActivo(dto.principioActivo()); m.setLaboratorio(dto.laboratorio());
        m.setStockActual(dto.stockActual() != null ? dto.stockActual() : 0);
        m.setStockMinimo(dto.stockMinimo() != null ? dto.stockMinimo() : 5);
        m.setPrecioUnitario(dto.precioUnitario()); m.setUnidadMedida(dto.unidadMedida());
        m.setFechaVencimiento(dto.fechaVencimiento());
        return m;
    }
}
