package com.classroom.management.controller;

import com.classroom.management.entity.AuditLog;
import com.classroom.management.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAllAuditLogs() {
        return ResponseEntity.ok(
                auditLogService.getAllAuditLogs()
        );
    }

    @GetMapping("/{auditId}")
    public ResponseEntity<AuditLog> getAuditLogById(
            @PathVariable Long auditId) {

        return auditLogService
                .getAuditLogById(auditId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AuditLog> createAuditLog(
            @RequestBody AuditLog auditLog) {

        AuditLog savedAuditLog =
                auditLogService.saveAuditLog(auditLog);

        return ResponseEntity.ok(savedAuditLog);
    }

    @DeleteMapping("/{auditId}")
    public ResponseEntity<Void> deleteAuditLog(
            @PathVariable Long auditId) {

        if (auditLogService
                .getAuditLogById(auditId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        auditLogService.deleteAuditLog(auditId);

        return ResponseEntity.noContent().build();
    }
}