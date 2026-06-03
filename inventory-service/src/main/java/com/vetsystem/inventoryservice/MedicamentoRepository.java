package com.vetsystem.inventoryservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {
    List<Medicamento> findByActivoTrue();

    @Query("SELECT m FROM Medicamento m WHERE m.stockActual <= m.stockMinimo AND m.activo = true")
    List<Medicamento> findStockBajo();

    List<Medicamento> findByNombreContainingIgnoreCase(String nombre);
}
