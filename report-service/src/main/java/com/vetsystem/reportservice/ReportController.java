package com.vetsystem.reportservice;

import com.vetsystem.reportservice.config.RoleValidator;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) { this.service = service; }

    @GetMapping("/resumen")
    public ResponseEntity<Map<String, Object>> resumen(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        Long userId = extractUserId(request);
        return ResponseEntity.ok(service.reporteResumen(userId));
    }

    @GetMapping("/stock-bajo")
    public ResponseEntity<Map<String, Object>> stockBajo(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN", "VETERINARIO");
        Long userId = extractUserId(request);
        return ResponseEntity.ok(service.reporteStockBajo(userId));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<ReportLog>> getLogs(HttpServletRequest request) {
        RoleValidator.require(request, "ADMIN");
        return ResponseEntity.ok(service.getLogs());
    }

    private Long extractUserId(HttpServletRequest request) {
        Object raw = request.getAttribute("userId");
        if (raw == null) return 0L;
        if (raw instanceof Long l) return l;
        if (raw instanceof Integer i) return i.longValue();
        return Long.parseLong(raw.toString());
    }
}
