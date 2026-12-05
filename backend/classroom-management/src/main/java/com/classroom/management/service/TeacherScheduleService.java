package com.classroom.management.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.classroom.management.dto.TeacherClassSessionResponse;
import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Classroom;
import com.classroom.management.entity.Course;
import com.classroom.management.entity.Program;
import com.classroom.management.entity.ProgramYear;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.CourseRepository;
import com.classroom.management.repository.ProgramRepository;
import com.classroom.management.repository.ProgramYearRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;

@Service
public class TeacherScheduleService {

    private final CurrentStaffService currentStaffService;
    private final ClassSessionService classSessionService;
    private final WeeklyScheduleRepository weeklyScheduleRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final CourseRepository courseRepository;
    private final ProgramYearRepository programYearRepository;
    private final ProgramRepository programRepository;
    private final ClassroomRepository classroomRepository;

    public TeacherScheduleService(
            CurrentStaffService currentStaffService,
            ClassSessionService classSessionService,
            WeeklyScheduleRepository weeklyScheduleRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            CourseRepository courseRepository,
            ProgramYearRepository programYearRepository,
            ProgramRepository programRepository,
            ClassroomRepository classroomRepository) {
        this.currentStaffService = currentStaffService;
        this.classSessionService = classSessionService;
        this.weeklyScheduleRepository = weeklyScheduleRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.courseRepository = courseRepository;
        this.programYearRepository = programYearRepository;
        this.programRepository = programRepository;
        this.classroomRepository = classroomRepository;
    }

    public List<TeacherClassSessionResponse> getLecturesForDate(
            LocalDate date) {
        if (date == null) {
            throw new BadRequestException("Schedule date is required");
        }

        Staff current = currentStaffService.requireActiveStaff();
        if (current.getRole() != Staff.Role.TEACHING) {
            throw new AccessDeniedException(
                    "Only teaching staff can view this schedule");
        }

        return classSessionService.getClassSessionsByDate(date)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TeacherClassSessionResponse toResponse(ClassSession session) {
        WeeklySchedule schedule = weeklyScheduleRepository
                .findById(session.getScheduleId())
                .orElseThrow(() ->
                        new BadRequestException("Weekly schedule not found"));
        TeachingAssignment assignment = teachingAssignmentRepository
                .findById(schedule.getAssignmentId())
                .orElseThrow(() ->
                        new BadRequestException("Teaching assignment not found"));
        Course course = courseRepository.findById(assignment.getCourseId())
                .orElseThrow(() ->
                        new BadRequestException("Subject not found"));
        ProgramYear studyYear = programYearRepository
                .findById(assignment.getProgramYearId())
                .orElseThrow(() ->
                        new BadRequestException("Study year not found"));
        Program stream = programRepository.findById(studyYear.getProgramId())
                .orElseThrow(() ->
                        new BadRequestException("Stream not found"));
        Classroom classroom = classroomRepository
                .findById(session.getClassroomId())
                .orElseThrow(() ->
                        new BadRequestException("Classroom not found"));

        return new TeacherClassSessionResponse(
                session.getSessionId(),
                session.getScheduleId(),
                session.getSessionDate(),
                session.getStartTime(),
                session.getEndTime(),
                classroom.getClassroomId(),
                classroom.getRoomNo(),
                classroom.getBuildingName(),
                classroom.getFloorNo(),
                course.getCourseCode(),
                course.getCourseName(),
                stream.getProgramName(),
                studyYear.getYearName(),
                session.getStatus());
    }
}
