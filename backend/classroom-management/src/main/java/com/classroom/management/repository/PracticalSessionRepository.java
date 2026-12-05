package com.classroom.management.repository;

import com.classroom.management.entity.PracticalSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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

    boolean existsByPracticalScheduleIdAndSessionDate(
            Long practicalScheduleId,
            LocalDate sessionDate
    );

    @Lock(LockModeType.PESSIMISTIC_READ)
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

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
        SELECT ps
        FROM PracticalSession ps
        WHERE ps.sessionDate = :sessionDate
          AND ps.startTime < :endTime
          AND ps.endTime > :startTime
          AND ps.status = 'SCHEDULED'
          AND (:excludeSessionId IS NULL OR ps.practicalSessionId <> :excludeSessionId)
          AND (
                (:labId IS NOT NULL AND ps.labId = :labId)
                OR EXISTS (
                    SELECT pa
                    FROM PracticalSchedule psch, PracticalAssignment pa
                    WHERE psch.practicalScheduleId = ps.practicalScheduleId
                      AND pa.practicalAssignmentId = psch.practicalAssignmentId
                      AND (
                            pa.staffId = :staffId
                            OR pa.programYearId = :programYearId
                          )
                )
              )
        """)
    List<PracticalSession> findOverlappingScheduledSessions(
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("labId") Long labId,
            @Param("staffId") Long staffId,
            @Param("programYearId") Long programYearId,
            @Param("excludeSessionId") Long excludeSessionId
    );
}