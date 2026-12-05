package com.classroom.management.service;

import com.classroom.management.entity.WeeklySchedule;

import java.util.List;
import java.util.Optional;

public interface WeeklyScheduleService {

    List<WeeklySchedule> getAllWeeklySchedules();

    Optional<WeeklySchedule> getWeeklyScheduleById(Long scheduleId);

    List<WeeklySchedule> getWeeklySchedulesByAssignment(Long assignmentId);

    List<WeeklySchedule> getWeeklySchedulesByClassroom(Long classroomId);

    List<WeeklySchedule> getWeeklySchedulesByDay(Integer dayOfWeek);

    WeeklySchedule saveWeeklySchedule(WeeklySchedule weeklySchedule);

    void deleteWeeklySchedule(Long scheduleId);
}