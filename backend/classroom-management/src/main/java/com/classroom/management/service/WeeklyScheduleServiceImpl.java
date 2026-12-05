package com.classroom.management.service;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Semester;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.SemesterRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
public class WeeklyScheduleServiceImpl implements WeeklyScheduleService {

    private final WeeklyScheduleRepository weeklyScheduleRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final SemesterRepository semesterRepository;
    private final ClassSessionRepository classSessionRepository;
    private final ClassSessionService classSessionService;

    public WeeklyScheduleServiceImpl(
            WeeklyScheduleRepository weeklyScheduleRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            SemesterRepository semesterRepository,
            ClassSessionRepository classSessionRepository,
            ClassSessionService classSessionService) {
        this.weeklyScheduleRepository = weeklyScheduleRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.semesterRepository = semesterRepository;
        this.classSessionRepository = classSessionRepository;
        this.classSessionService = classSessionService;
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
    @Transactional
    public List<ClassSession> generateSessions(Long scheduleId) {

        WeeklySchedule schedule = weeklyScheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new BadRequestException("Weekly schedule not found"));

        if (schedule.getDayOfWeek() == null
                || schedule.getDayOfWeek() < 1
                || schedule.getDayOfWeek() > 7) {
            throw new BadRequestException(
                    "Weekly schedule day must be between 1 and 7");
        }

        if (schedule.getStartTime() == null
                || schedule.getEndTime() == null
                || !schedule.getEndTime().isAfter(schedule.getStartTime())
                || schedule.getClassroomId() == null) {
            throw new BadRequestException(
                    "Weekly schedule requires a valid time range and classroom");
        }

        TeachingAssignment assignment =
                teachingAssignmentRepository.findById(schedule.getAssignmentId())
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Teaching assignment not found"));
        Semester semester = semesterRepository.findById(assignment.getSemesterId())
                .orElseThrow(() ->
                        new BadRequestException("Semester not found"));

        if (semester.getStartDate() == null
                || semester.getEndDate() == null
                || semester.getStartDate().isAfter(semester.getEndDate())) {
            throw new BadRequestException(
                    "Semester date range is invalid");
        }

        List<ClassSession> generatedSessions = new ArrayList<>();
        for (LocalDate date = semester.getStartDate();
                !date.isAfter(semester.getEndDate());
                date = date.plusDays(1)) {

            if (date.getDayOfWeek().getValue() != schedule.getDayOfWeek()
                    || classSessionRepository.existsByScheduleIdAndSessionDate(
                            scheduleId, date)) {
                continue;
            }

            ClassSession session = ClassSession.builder()
                    .scheduleId(scheduleId)
                    .sessionDate(date)
                    .startTime(schedule.getStartTime())
                    .endTime(schedule.getEndTime())
                    .classroomId(schedule.getClassroomId())
                    .status(ClassSession.Status.SCHEDULED)
                    .build();
            generatedSessions.add(
                    classSessionService.saveClassSession(session));
        }

        return generatedSessions;
    }

    @Override
    public void deleteWeeklySchedule(Long scheduleId) {
        weeklyScheduleRepository.deleteById(scheduleId);
    }
}