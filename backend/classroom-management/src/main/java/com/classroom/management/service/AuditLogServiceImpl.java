package com.classroom.management.service;

import com.classroom.management.entity.AuditLog;
import com.classroom.management.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public Optional<AuditLog> getAuditLogById(Long auditId) {
        return auditLogRepository.findById(auditId);
    }

    @Override
    public List<AuditLog> getAuditLogsByStaff(Long staffId) {
        return auditLogRepository.findByStaffId(staffId);
    }

    @Override
    public List<AuditLog> getAuditLogsByAction(String action) {
        return auditLogRepository.findByAction(action);
    }

    @Override
    public List<AuditLog> getAuditLogsByDateRange(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        return auditLogRepository.findByCreatedAtBetween(
                startDateTime,
                endDateTime
        );
    }

    @Override
    public AuditLog saveAuditLog(AuditLog auditLog) {
        return auditLogRepository.save(auditLog);
    }

    @Override
    public AuditLog recordEvent(
            Long staffId,
            String action,
            String entityType,
            Long entityId,
            String description) {
        return saveAuditLog(AuditLog.builder()
                .staffId(staffId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .build());
    }

    @Override
    public void deleteAuditLog(Long auditId) {
        auditLogRepository.deleteById(auditId);
    }
}