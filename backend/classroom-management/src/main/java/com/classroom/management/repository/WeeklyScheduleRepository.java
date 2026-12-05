package com.classroom.management.repository;

import com.classroom.management.entity.WeeklySchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalTime;

public interface WeeklyScheduleRepository
        extends JpaRepository<WeeklySchedule, Long> {

    List<WeeklySchedule> findByAssignmentId(Long assignmentId);

    List<WeeklySchedule> findByClassroomId(Long classroomId);

    List<WeeklySchedule> findByDayOfWeek(Integer dayOfWeek);

    @Query("""
        SELECT ws
        FROM WeeklySchedule ws
        WHERE ws.dayOfWeek = :dayOfWeek
          AND ws.startTime < :endTime
          AND ws.endTime > :startTime
          AND (:excludeScheduleId IS NULL OR ws.scheduleId <> :excludeScheduleId)
          AND EXISTS (
                SELECT ta
                FROM TeachingAssignment ta
                WHERE ta.assignmentId = ws.assignmentId
                  AND ta.semesterId = :semesterId
                  AND (
                        ws.classroomId = :classroomId
                        OR ta.staffId = :staffId
                        OR ta.programYearId = :programYearId
                      )
              )
        """)
    List<WeeklySchedule> findConflictingSchedules(
            @Param("dayOfWeek") Integer dayOfWeek,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("classroomId") Long classroomId,
            @Param("staffId") Long staffId,
            @Param("programYearId") Long programYearId,
            @Param("semesterId") Long semesterId,
            @Param("excludeScheduleId") Long excludeScheduleId
    );
}