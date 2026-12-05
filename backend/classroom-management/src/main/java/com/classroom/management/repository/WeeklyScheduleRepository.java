package com.classroom.management.repository;

import com.classroom.management.entity.WeeklySchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WeeklyScheduleRepository
        extends JpaRepository<WeeklySchedule, Long> {

    List<WeeklySchedule> findByAssignmentId(Long assignmentId);

    List<WeeklySchedule> findByClassroomId(Long classroomId);

    List<WeeklySchedule> findByDayOfWeek(Integer dayOfWeek);
}