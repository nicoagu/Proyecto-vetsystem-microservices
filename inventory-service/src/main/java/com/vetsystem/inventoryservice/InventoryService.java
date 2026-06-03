package com.vetsystem.inventoryservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);
    private final MedicamentoRepository repo;

    public InventoryService(MedicamentoRepository repo) { this.repo = repo; }

    public Medicamento create(Medicamento m) {
        log.info("Creando medicamento: {} | stock: {}", m.getNombre(), m.getStockActual());
        Medicamento saved = repo.save(m);
        log.info("Medicamento creado — id: {} | nombre: {}", saved.getId(), saved.getNombre());
        return saved;
    }

    public Medicamento getById(Long id) {
        log.debug("Buscando medicamento id: {}", id);
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Medicamento no encontrado — id: {}", id);
                    return new RuntimeException("Medicamento no encontrado: " + id);
                });
    }

    public List<Medicamento> getAll() { return repo.findByActivoTrue(); }

    public List<Medicamento> getStockBajo() {
        List<Medicamento> lista = repo.findStockBajo();
        if (!lista.isEmpty())
            log.warn("Alerta stock bajo — {} medicamento(s) por debajo del mínimo", lista.size());
        return lista;
    }

    public List<Medicamento> buscar(String nombre) {
        log.debug("Búsqueda de medicamento: '{}'", nombre);
        return repo.findByNombreContainingIgnoreCase(nombre);
    }

    public boolean isDisponible(Long id, Integer cantidad) {
        Medicamento m = getById(id);
        boolean ok = m.getStockActual() >= cantidad;
        log.debug("Disponibilidad medicamento id: {} | solicitado: {} | stock: {} → {}",
                id, cantidad, m.getStockActual(), ok ? "DISPONIBLE" : "INSUFICIENTE");
        return ok;
    }

    public Medicamento descontar(Long id, Integer cantidad) {
        Medicamento m = getById(id);
        if (m.getStockActual() < cantidad) {
            log.warn("Stock insuficiente al descontar — medicamento: {} | stock: {} | requerido: {}",
                    m.getNombre(), m.getStockActual(), cantidad);
            throw new RuntimeException("Stock insuficiente para: " + m.getNombre());
        }
        m.setStockActual(m.getStockActual() - cantidad);
        Medicamento saved = repo.save(m);
        log.info("Stock descontado — medicamento: {} | descontado: {} | stock restante: {}",
                m.getNombre(), cantidad, saved.getStockActual());
        if (saved.getStockActual() <= saved.getStockMinimo())
            log.warn("ALERTA: Stock bajo para {} — actual: {} | mínimo: {}",
                    saved.getNombre(), saved.getStockActual(), saved.getStockMinimo());
        return saved;
    }

    public Medicamento recargar(Long id, Integer cantidad) {
        Medicamento m = getById(id);
        int stockAnterior = m.getStockActual();
        m.setStockActual(m.getStockActual() + cantidad);
        Medicamento saved = repo.save(m);
        log.info("Stock recargado — medicamento: {} | anterior: {} | agregado: {} | nuevo: {}",
                m.getNombre(), stockAnterior, cantidad, saved.getStockActual());
        return saved;
    }

    public Medicamento update(Long id, Medicamento updated) {
        log.info("Actualizando medicamento id: {}", id);
        Medicamento m = getById(id);
        m.setNombre(updated.getNombre()); m.setDescripcion(updated.getDescripcion());
        m.setPrincipioActivo(updated.getPrincipioActivo()); m.setLaboratorio(updated.getLaboratorio());
        m.setStockMinimo(updated.getStockMinimo()); m.setPrecioUnitario(updated.getPrecioUnitario());
        m.setUnidadMedida(updated.getUnidadMedida()); m.setFechaVencimiento(updated.getFechaVencimiento());
        Medicamento saved = repo.save(m);
        log.info("Medicamento actualizado — id: {}", saved.getId());
        return saved;
    }

    public void delete(Long id) {
        log.info("Desactivando medicamento id: {}", id);
        Medicamento m = getById(id);
        m.setActivo(false);
        repo.save(m);
        log.info("Medicamento desactivado — id: {} | nombre: {}", id, m.getNombre());
    }
}
