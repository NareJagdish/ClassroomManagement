package com.classroom.management.repository;

import com.classroom.management.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByStaffId(Long staffId);

    List<AuditLog> findByAction(String action);

    List<AuditLog> findByCreatedAtBetween(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    );
}