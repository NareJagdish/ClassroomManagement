package com.classroom.management.service;

import com.classroom.management.entity.PracticalSchedule;

import java.util.List;
import java.util.Optional;

public interface PracticalScheduleService {

    List<PracticalSchedule> getAllPracticalSchedules();

    Optional<PracticalSchedule> getPracticalScheduleById(
            Long practicalScheduleId
    );

    List<PracticalSchedule> getByPracticalAssignment(
            Long practicalAssignmentId
    );

    List<PracticalSchedule> getByLab(Long labId);

    List<PracticalSchedule> getByDayOfWeek(Integer dayOfWeek);

    PracticalSchedule savePracticalSchedule(
            PracticalSchedule practicalSchedule
    );

    void deletePracticalSchedule(Long practicalScheduleId);
}