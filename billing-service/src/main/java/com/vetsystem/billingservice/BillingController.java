package com.vetsystem.billingservice;

import com.vetsystem.billingservice.config.RoleValidator;
import com.vetsystem.billingservice.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService service;

    public BillingController(BillingService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<FacturaResponseDTO> create(@RequestBody @Valid FacturaRequestDTO dto,
                                                      HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA");
        Factura factura = new Factura();
        factura.setClienteId(dto.clienteId());
        factura.setCitaId(dto.citaId());
        factura.setObservaciones(dto.observaciones());
        List<FacturaItem> items = dto.items().stream().map(i -> {
            FacturaItem fi = new FacturaItem();
            fi.setDescripcion(i.descripcion()); fi.setCantidad(i.cantidad());
            fi.setPrecioUnitario(i.precioUnitario()); fi.setTipo(i.tipo());
            return fi;
        }).collect(Collectors.toList());
        factura.setItems(items);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(FacturaResponseDTO.from(service.create(factura)));
    }

    @GetMapping
    public ResponseEntity<List<FacturaResponseDTO>> getAll(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA");
        return ResponseEntity.ok(service.getAll().stream().map(FacturaResponseDTO::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacturaResponseDTO> getById(@PathVariable Long id,
                                                       HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(FacturaResponseDTO.from(service.getById(id)));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<FacturaResponseDTO>> getByCliente(@PathVariable Long clienteId,
                                                                   HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA", "CLIENTE");
        return ResponseEntity.ok(service.getByCliente(clienteId).stream()
                .map(FacturaResponseDTO::from).toList());
    }

    @PatchMapping("/{id}/pagar")
    public ResponseEntity<FacturaResponseDTO> pagar(@PathVariable Long id,
                                                     @RequestParam Factura.MetodoPago metodo,
                                                     HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "RECEPCIONISTA");
        return ResponseEntity.ok(FacturaResponseDTO.from(service.pagar(id, metodo)));
    }

    @PatchMapping("/{id}/anular")
    public ResponseEntity<FacturaResponseDTO> anular(@PathVariable Long id,
                                                      HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(FacturaResponseDTO.from(service.anular(id)));
    }
}
