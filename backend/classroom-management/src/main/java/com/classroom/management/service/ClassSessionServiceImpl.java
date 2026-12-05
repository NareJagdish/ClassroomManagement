
package com.classroom.management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Staff;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;

@Service
@Transactional
public class ClassSessionServiceImpl implements ClassSessionService {

    private final ClassSessionRepository classSessionRepository;
    private final WeeklyScheduleRepository weeklyScheduleRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final CurrentStaffService currentStaffService;

    public ClassSessionServiceImpl(
            ClassSessionRepository classSessionRepository,
            WeeklyScheduleRepository weeklyScheduleRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            CurrentStaffService currentStaffService) {

        this.classSessionRepository = classSessionRepository;
        this.weeklyScheduleRepository = weeklyScheduleRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.currentStaffService = currentStaffService;
    }

    private Long getOwnerStaffId(Long scheduleId) {

        WeeklySchedule schedule = weeklyScheduleRepository.findById(scheduleId)
                .orElseThrow(() ->
                        new BadRequestException("Weekly schedule not found"));

        TeachingAssignment assignment =
                teachingAssignmentRepository.findById(schedule.getAssignmentId())
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Teaching assignment not found"));

        return assignment.getStaffId();
    }

    private List<ClassSession> filterVisibleSessions(
            List<ClassSession> sessions) {

        Staff current = currentStaffService.requireActiveStaff();

        // Admin and active non-teaching staff can view all sessions.
        if (current.getRole() == Staff.Role.ADMIN
                || current.getRole() == Staff.Role.NON_TEACHING) {
            return sessions;
        }

        // Teaching staff can view only their own sessions.
        return sessions.stream()
                .filter(session ->
                        current.getStaffId().equals(
                                getOwnerStaffId(session.getScheduleId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassSession> getAllClassSessions() {
        return filterVisibleSessions(classSessionRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClassSession> getClassSessionById(Long sessionId) {

        Staff current = currentStaffService.requireActiveStaff();

        Optional<ClassSession> result =
                classSessionRepository.findById(sessionId);

        if (current.getRole() == Staff.Role.ADMIN
                || current.getRole() == Staff.Role.NON_TEACHING) {
            return result;
        }

        return result.filter(session ->
                current.getStaffId().equals(
                        getOwnerStaffId(session.getScheduleId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassSession> getClassSessionsBySchedule(Long scheduleId) {

        getOwnerStaffId(scheduleId);

        return filterVisibleSessions(
                classSessionRepository.findByScheduleId(scheduleId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassSession> getClassSessionsByDate(LocalDate sessionDate) {

        return filterVisibleSessions(
                classSessionRepository.findBySessionDate(sessionDate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassSession> getClassSessionsByClassroomAndDate(
            Long classroomId, LocalDate sessionDate) {

        return filterVisibleSessions(
                classSessionRepository.findByClassroomIdAndSessionDate(
                        classroomId, sessionDate));
    }

    @Override
    public ClassSession saveClassSession(ClassSession classSession) {

        if (classSession == null) {
            throw new BadRequestException("Class session details are required");
        }

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        if (classSession.getScheduleId() == null) {
            throw new BadRequestException("Weekly schedule is required");
        }

        if (classSession.getSessionDate() == null
                || classSession.getStartTime() == null
                || classSession.getEndTime() == null
                || classSession.getClassroomId() == null) {
            throw new BadRequestException(
                    "Session date, start time, end time and classroom are required");
        }

        if (!classSession.getEndTime().isAfter(classSession.getStartTime())) {
            throw new BadRequestException(
                    "End time must be after start time");
        }

        WeeklySchedule schedule = weeklyScheduleRepository
                .findById(classSession.getScheduleId())
                .orElseThrow(() ->
                        new BadRequestException("Weekly schedule not found"));

        if (!schedule.getClassroomId().equals(classSession.getClassroomId())) {
            throw new BadRequestException(
                    "Classroom does not match the selected weekly schedule");
        }

        Long ownerStaffId = getOwnerStaffId(classSession.getScheduleId());

        if (current.getRole() != Staff.Role.ADMIN
                && !current.getStaffId().equals(ownerStaffId)) {
            throw new AccessDeniedException(
                    "You can create sessions only for your own teaching assignments");
        }

        if (classSession.getSessionId() == null) {

            if (classSession.getStatus() == null) {
                classSession.setStatus(ClassSession.Status.SCHEDULED);
            }

            if (classSession.getStatus() != ClassSession.Status.SCHEDULED) {
                throw new BadRequestException(
                        "New class sessions must have SCHEDULED status");
            }

        } else {

            ClassSession existing = classSessionRepository
                    .findById(classSession.getSessionId())
                    .orElseThrow(() ->
                            new BadRequestException("Class session not found"));

            currentStaffService.requireOwnerOrAdmin(
                    getOwnerStaffId(existing.getScheduleId()));

            // Status changes must use the dedicated release operation.
            classSession.setStatus(existing.getStatus());
        }

        return classSessionRepository.save(classSession);
    }

    @Override
    public ClassSession releaseClassSession(Long sessionId) {

        ClassSession classSession = classSessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new BadRequestException("Class session not found"));

        currentStaffService.requireOwnerOrAdmin(
                getOwnerStaffId(classSession.getScheduleId()));

        if (classSession.getStatus() == null) {
            throw new BadRequestException(
                    "Class session status is not defined");
        }

        if (classSession.getStatus() == ClassSession.Status.RELEASED) {
            throw new BadRequestException(
                    "Class session is already released");
        }

        if (classSession.getStatus() == ClassSession.Status.CANCELLED) {
            throw new BadRequestException(
                    "Cancelled class session cannot be released");
        }

        classSession.setStatus(ClassSession.Status.RELEASED);

        return classSessionRepository.save(classSession);
    }

    @Override
    public void deleteClassSession(Long sessionId) {

        ClassSession classSession = classSessionRepository.findById(sessionId)
                .orElseThrow(() ->
                        new BadRequestException("Class session not found"));

        currentStaffService.requireOwnerOrAdmin(
                getOwnerStaffId(classSession.getScheduleId()));

        classSessionRepository.delete(classSession);
    }
}
