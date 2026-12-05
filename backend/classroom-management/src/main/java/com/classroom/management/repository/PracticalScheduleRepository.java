package com.classroom.management.repository;

import com.classroom.management.entity.PracticalSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PracticalScheduleRepository
        extends JpaRepository<PracticalSchedule, Long> {

    List<PracticalSchedule> findByPracticalAssignmentId(
            Long practicalAssignmentId
    );

    List<PracticalSchedule> findByLabId(Long labId);

    List<PracticalSchedule> findByDayOfWeek(Integer dayOfWeek);
}