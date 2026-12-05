package com.classroom.management.service;

import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.entity.ClassSession;

import java.util.List;
import java.util.Optional;

public interface WeeklyScheduleService {

    List<WeeklySchedule> getAllWeeklySchedules();

    Optional<WeeklySchedule> getWeeklyScheduleById(Long scheduleId);

    List<WeeklySchedule> getWeeklySchedulesByAssignment(Long assignmentId);

    List<WeeklySchedule> getWeeklySchedulesByClassroom(Long classroomId);

    List<WeeklySchedule> getWeeklySchedulesByDay(Integer dayOfWeek);

    WeeklySchedule saveWeeklySchedule(WeeklySchedule weeklySchedule);

    List<ClassSession> generateSessions(Long scheduleId);

    void deleteWeeklySchedule(Long scheduleId);
}