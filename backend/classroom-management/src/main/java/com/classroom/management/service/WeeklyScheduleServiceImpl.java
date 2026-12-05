package com.classroom.management.service;

import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.repository.WeeklyScheduleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WeeklyScheduleServiceImpl implements WeeklyScheduleService {

    private final WeeklyScheduleRepository weeklyScheduleRepository;

    public WeeklyScheduleServiceImpl(
            WeeklyScheduleRepository weeklyScheduleRepository) {
        this.weeklyScheduleRepository = weeklyScheduleRepository;
    }

    @Override
    public List<WeeklySchedule> getAllWeeklySchedules() {
        return weeklyScheduleRepository.findAll();
    }

    @Override
    public Optional<WeeklySchedule> getWeeklyScheduleById(Long scheduleId) {
        return weeklyScheduleRepository.findById(scheduleId);
    }

    @Override
    public List<WeeklySchedule> getWeeklySchedulesByAssignment(
            Long assignmentId) {

        return weeklyScheduleRepository.findByAssignmentId(assignmentId);
    }

    @Override
    public List<WeeklySchedule> getWeeklySchedulesByClassroom(
            Long classroomId) {

        return weeklyScheduleRepository.findByClassroomId(classroomId);
    }

    @Override
    public List<WeeklySchedule> getWeeklySchedulesByDay(Integer dayOfWeek) {
        return weeklyScheduleRepository.findByDayOfWeek(dayOfWeek);
    }

    @Override
    public WeeklySchedule saveWeeklySchedule(
            WeeklySchedule weeklySchedule) {

        return weeklyScheduleRepository.save(weeklySchedule);
    }

    @Override
    public void deleteWeeklySchedule(Long scheduleId) {
        weeklyScheduleRepository.deleteById(scheduleId);
    }
}