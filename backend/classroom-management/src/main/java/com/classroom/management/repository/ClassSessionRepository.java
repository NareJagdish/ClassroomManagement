package com.classroom.management.repository;

import com.classroom.management.entity.ClassSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ClassSessionRepository
        extends JpaRepository<ClassSession, Long> {

    List<ClassSession> findByScheduleId(Long scheduleId);

    List<ClassSession> findBySessionDate(LocalDate sessionDate);

    List<ClassSession> findByClassroomIdAndSessionDate(
            Long classroomId,
            LocalDate sessionDate
    );

    @Query("""
        SELECT cs
        FROM ClassSession cs
        WHERE cs.sessionDate = :sessionDate
          AND cs.startTime < :endTime
          AND cs.endTime > :startTime
          AND cs.classroomId = :classroomId
          AND cs.status = 'SCHEDULED'
        """)
    List<ClassSession> findConflictingClassSessions(
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("classroomId") Long classroomId
    );
}