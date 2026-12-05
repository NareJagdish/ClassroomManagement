package com.classroom.management.repository;

import com.classroom.management.entity.PracticalSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface PracticalSessionRepository
        extends JpaRepository<PracticalSession, Long> {

    List<PracticalSession> findByPracticalScheduleId(
            Long practicalScheduleId
    );

    List<PracticalSession> findBySessionDate(
            LocalDate sessionDate
    );

    List<PracticalSession> findByLabIdAndSessionDate(
            Long labId,
            LocalDate sessionDate
    );

    @Query("""
        SELECT ps
        FROM PracticalSession ps
        WHERE ps.sessionDate = :sessionDate
          AND ps.startTime < :endTime
          AND ps.endTime > :startTime
          AND ps.labId = :labId
          AND ps.status = 'SCHEDULED'
        """)
    List<PracticalSession> findConflictingPracticalSessions(
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("labId") Long labId
    );
}