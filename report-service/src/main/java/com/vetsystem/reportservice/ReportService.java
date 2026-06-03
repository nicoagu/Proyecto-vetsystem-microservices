package com.vetsystem.reportservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.*;

@Service
public class ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportService.class);
    private final ReportLogRepository logRepo;
    private final WebClient appointmentClient;
    private final WebClient billingClient;
    private final WebClient inventoryClient;

    public ReportService(ReportLogRepository logRepo, WebClient.Builder builder) {
        this.logRepo = logRepo;
        this.appointmentClient = builder.baseUrl("http://localhost:8084").build();
        this.billingClient     = builder.baseUrl("http://localhost:8088").build();
        this.inventoryClient   = builder.baseUrl("http://localhost:8087").build();
    }

    public Map<String, Object> reporteResumen(Long generadoPor) {
        log.info("Generando reporte resumen — solicitado por userId: {}", generadoPor);
        Map<String, Object> resumen = new LinkedHashMap<>();
        try {
            List<?> citas     = appointmentClient.get().uri("/api/appointments")
                    .retrieve().bodyToFlux(Object.class).collectList().block();
            List<?> facturas  = billingClient.get().uri("/api/billing")
                    .retrieve().bodyToFlux(Object.class).collectList().block();
            List<?> stockBajo = inventoryClient.get().uri("/api/inventory/stock-bajo")
                    .retrieve().bodyToFlux(Object.class).collectList().block();

            resumen.put("totalCitas",              citas     != null ? citas.size()     : 0);
            resumen.put("totalFacturas",           facturas  != null ? facturas.size()  : 0);
            resumen.put("medicamentosStockBajo",   stockBajo != null ? stockBajo.size() : 0);
            resumen.put("generadoEn", java.time.LocalDateTime.now().toString());

            log.info("Reporte resumen generado — citas: {} | facturas: {} | stockBajo: {}",
                    resumen.get("totalCitas"), resumen.get("totalFacturas"),
                    resumen.get("medicamentosStockBajo"));
        } catch (Exception e) {
            log.error("Error al generar reporte resumen: {}", e.getMessage());
            resumen.put("error", "No se pudieron obtener todos los datos");
        }
        registrarLog("RESUMEN_GENERAL", generadoPor, "{}");
        return resumen;
    }

    public Map<String, Object> reporteStockBajo(Long generadoPor) {
        log.info("Generando reporte stock bajo — solicitado por userId: {}", generadoPor);
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            List<?> items = inventoryClient.get().uri("/api/inventory/stock-bajo")
                    .retrieve().bodyToFlux(Object.class).collectList().block();
            result.put("medicamentosConStockBajo", items);
            result.put("total", items != null ? items.size() : 0);
            log.info("Reporte stock bajo — {} medicamentos encontrados", result.get("total"));
        } catch (Exception e) {
            log.error("Error al generar reporte stock bajo: {}", e.getMessage());
            result.put("error", "No se pudo obtener la información de inventario");
        }
        registrarLog("STOCK_BAJO", generadoPor, "{}");
        return result;
    }

    private void registrarLog(String tipo, Long usuario, String params) {
        ReportLog log2 = new ReportLog();
        log2.setTipoReporte(tipo); log2.setGeneradoPor(usuario); log2.setParametros(params);
        logRepo.save(log2);
        log.debug("Log de reporte registrado — tipo: {} | usuario: {}", tipo, usuario);
    }

    public List<ReportLog> getLogs() { return logRepo.findAll(); }
}
