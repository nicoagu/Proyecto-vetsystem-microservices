package com.vetsystem.billingservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BillingService {

    private static final Logger log = LoggerFactory.getLogger(BillingService.class);
    private static final double PORCENTAJE_IVA = 0.19;
    private final FacturaRepository repo;

    public BillingService(FacturaRepository repo) { this.repo = repo; }

    public Factura create(Factura factura) {
        log.info("Creando factura — clienteId: {} | ítems: {}",
                factura.getClienteId(),
                factura.getItems() != null ? factura.getItems().size() : 0);

        factura.setNumeroFactura(generarNumero());

        if (factura.getItems() != null) {
            for (FacturaItem item : factura.getItems()) {
                item.setFactura(factura);
                item.calcular();
            }
            double subtotal = factura.getItems().stream()
                    .mapToDouble(FacturaItem::getSubtotal).sum();
            double iva   = Math.round(subtotal * PORCENTAJE_IVA * 100.0) / 100.0;
            double total = Math.round((subtotal + iva) * 100.0) / 100.0;
            factura.setSubtotal(subtotal);
            factura.setIva(iva);
            factura.setTotal(total);
            log.debug("Cálculo factura — subtotal: {} | IVA (19%): {} | total: {}",
                    subtotal, iva, total);
        }

        Factura saved = repo.save(factura);
        log.info("Factura creada — número: {} | total: ${}", saved.getNumeroFactura(), saved.getTotal());
        return saved;
    }

    private String generarNumero() {
        long count = repo.count() + 1;
        return String.format("FAC-%05d", count);
    }

    public Factura getById(Long id) {
        log.debug("Buscando factura id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Factura no encontrada — id: {}", id);
                    return new RuntimeException("Factura no encontrada: " + id);
                });
    }

    public List<Factura> getAll()                     { return repo.findAll(); }
    public List<Factura> getByCliente(Long clienteId) { return repo.findByClienteId(clienteId); }

    public Factura pagar(Long id, Factura.MetodoPago metodo) {
        log.info("Registrando pago — facturaId: {} | método: {}", id, metodo);
        Factura f = getById(id);
        if (f.getEstado() != Factura.Estado.PENDIENTE) {
            log.warn("Intento de pagar factura no pendiente — id: {} | estado: {}", id, f.getEstado());
            throw new RuntimeException("Solo se pueden pagar facturas en estado PENDIENTE");
        }
        f.setEstado(Factura.Estado.PAGADA);
        f.setMetodoPago(metodo);
        Factura saved = repo.save(f);
        log.info("Factura pagada — número: {} | método: {} | total: ${}",
                saved.getNumeroFactura(), metodo, saved.getTotal());
        return saved;
    }

    public Factura anular(Long id) {
        log.info("Anulando factura id: {}", id);
        Factura f = getById(id);
        if (f.getEstado() == Factura.Estado.PAGADA) {
            log.warn("Intento de anular factura ya pagada — id: {}", id);
            throw new RuntimeException("No se puede anular una factura ya pagada");
        }
        f.setEstado(Factura.Estado.ANULADA);
        Factura saved = repo.save(f);
        log.info("Factura anulada — número: {}", saved.getNumeroFactura());
        return saved;
    }
}
