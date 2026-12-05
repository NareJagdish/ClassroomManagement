package com.classroom.management.repository;

import com.classroom.management.entity.ClassSession;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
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

    boolean existsByScheduleIdAndSessionDate(
            Long scheduleId,
            LocalDate sessionDate
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE ClassSession cs
        SET cs.status = :cancelledStatus
        WHERE cs.scheduleId = :scheduleId
          AND cs.status = :scheduledStatus
        """)
    int cancelScheduledSessionsForSchedule(
            @Param("scheduleId") Long scheduleId,
            @Param("scheduledStatus") ClassSession.Status scheduledStatus,
            @Param("cancelledStatus") ClassSession.Status cancelledStatus
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE ClassSession cs
        SET cs.status = :cancelledStatus
        WHERE cs.status = :scheduledStatus
          AND NOT EXISTS (
              SELECT ws.scheduleId
              FROM WeeklySchedule ws
              WHERE ws.scheduleId = cs.scheduleId
          )
        """)
    int cancelScheduledSessionsWithoutSchedule(
            @Param("scheduledStatus") ClassSession.Status scheduledStatus,
            @Param("cancelledStatus") ClassSession.Status cancelledStatus
    );

    @Lock(LockModeType.PESSIMISTIC_READ)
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

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
        SELECT cs
        FROM ClassSession cs
        WHERE cs.sessionDate = :sessionDate
          AND cs.startTime < :endTime
          AND cs.endTime > :startTime
          AND cs.status = 'SCHEDULED'
          AND (:excludeSessionId IS NULL OR cs.sessionId <> :excludeSessionId)
          AND (
                (:classroomId IS NOT NULL AND cs.classroomId = :classroomId)
                OR EXISTS (
                    SELECT ta
                    FROM WeeklySchedule ws, TeachingAssignment ta
                    WHERE ws.scheduleId = cs.scheduleId
                      AND ta.assignmentId = ws.assignmentId
                      AND (
                            ta.staffId = :staffId
                            OR ta.programYearId = :programYearId
                          )
                )
              )
        """)
    List<ClassSession> findOverlappingScheduledSessions(
            @Param("sessionDate") LocalDate sessionDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("classroomId") Long classroomId,
            @Param("staffId") Long staffId,
            @Param("programYearId") Long programYearId,
            @Param("excludeSessionId") Long excludeSessionId
    );
}