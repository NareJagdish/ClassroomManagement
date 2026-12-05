package com.classroom.management.repository;

import com.classroom.management.entity.PracticalSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalTime;

public interface PracticalScheduleRepository
        extends JpaRepository<PracticalSchedule, Long> {

    List<PracticalSchedule> findByPracticalAssignmentId(
            Long practicalAssignmentId
    );

    List<PracticalSchedule> findByLabId(Long labId);

    List<PracticalSchedule> findByDayOfWeek(Integer dayOfWeek);

    @Query("""
        SELECT ps
        FROM PracticalSchedule ps
        WHERE ps.dayOfWeek = :dayOfWeek
          AND ps.startTime < :endTime
          AND ps.endTime > :startTime
          AND (:excludeScheduleId IS NULL
                OR ps.practicalScheduleId <> :excludeScheduleId)
          AND EXISTS (
                SELECT pa
                FROM PracticalAssignment pa
                WHERE pa.practicalAssignmentId = ps.practicalAssignmentId
                  AND pa.semesterId = :semesterId
                  AND (
                        (:labId IS NOT NULL AND ps.labId = :labId)
                        OR pa.staffId = :staffId
                        OR pa.programYearId = :programYearId
                      )
              )
        """)
    List<PracticalSchedule> findConflictingSchedules(
            @Param("dayOfWeek") Integer dayOfWeek,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("labId") Long labId,
            @Param("staffId") Long staffId,
            @Param("programYearId") Long programYearId,
            @Param("semesterId") Long semesterId,
            @Param("excludeScheduleId") Long excludeScheduleId
    );
}