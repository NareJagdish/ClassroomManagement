package com.classroom.management.service;

import com.classroom.management.entity.AuditLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AuditLogService {

    List<AuditLog> getAllAuditLogs();

    Optional<AuditLog> getAuditLogById(Long auditId);

    List<AuditLog> getAuditLogsByStaff(Long staffId);

    List<AuditLog> getAuditLogsByAction(String action);

    List<AuditLog> getAuditLogsByDateRange(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    );

    AuditLog saveAuditLog(AuditLog auditLog);

    AuditLog recordEvent(
            Long staffId,
            String action,
            String entityType,
            Long entityId,
            String description);

    void deleteAuditLog(Long auditId);
}