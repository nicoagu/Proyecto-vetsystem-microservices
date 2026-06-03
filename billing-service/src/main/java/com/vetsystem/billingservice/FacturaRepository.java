package com.vetsystem.billingservice;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FacturaRepository extends JpaRepository<Factura, Long> {
    List<Factura> findByClienteId(Long clienteId);
    List<Factura> findByEstado(Factura.Estado estado);
    Optional<Factura> findByNumeroFactura(String numero);
}
