
package com.classroom.management.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.management.entity.Booking;
import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalAssignmentRepository;
import com.classroom.management.repository.PracticalScheduleRepository;
import com.classroom.management.repository.PracticalSessionRepository;

@Service
@Transactional
public class PracticalSessionServiceImpl
        implements PracticalSessionService {

    private final PracticalSessionRepository practicalSessionRepository;
    private final PracticalLabRepository practicalLabRepository;
    private final BookingRepository bookingRepository;
    private final PracticalScheduleRepository practicalScheduleRepository;
    private final PracticalAssignmentRepository practicalAssignmentRepository;
    private final ClassSessionRepository classSessionRepository;
    private final CurrentStaffService currentStaffService;
    private final AuditLogService auditLogService;

    public PracticalSessionServiceImpl(
            PracticalSessionRepository practicalSessionRepository,
            PracticalLabRepository practicalLabRepository,
            BookingRepository bookingRepository,
            PracticalScheduleRepository practicalScheduleRepository,
            PracticalAssignmentRepository practicalAssignmentRepository,
            ClassSessionRepository classSessionRepository,
            CurrentStaffService currentStaffService,
            AuditLogService auditLogService) {

        this.practicalSessionRepository = practicalSessionRepository;
        this.practicalLabRepository = practicalLabRepository;
        this.bookingRepository = bookingRepository;
        this.practicalScheduleRepository = practicalScheduleRepository;
        this.practicalAssignmentRepository = practicalAssignmentRepository;
        this.classSessionRepository = classSessionRepository;
        this.currentStaffService = currentStaffService;
        this.auditLogService = auditLogService;
    }

    private Long getOwnerStaffId(Long practicalScheduleId) {

        return findOwnerStaffId(practicalScheduleId)
                .orElseThrow(() ->
                        new BadRequestException("Practical schedule not found"));
    }

    private Optional<Long> findOwnerStaffId(Long practicalScheduleId) {
        Optional<PracticalSchedule> schedule =
                practicalScheduleRepository.findById(practicalScheduleId);
        if (schedule.isEmpty()) {
            return Optional.empty();
        }

        PracticalAssignment assignment =
                practicalAssignmentRepository
                        .findById(schedule.get().getPracticalAssignmentId())
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Practical assignment not found"));

        return Optional.of(assignment.getStaffId());
    }

    private List<PracticalSession> filterVisibleSessions(
            List<PracticalSession> sessions) {

        Staff current = currentStaffService.requireActiveStaff();

        if (current.getRole() == Staff.Role.ADMIN
                || current.getRole() == Staff.Role.NON_TEACHING) {
            return sessions;
        }

        return sessions.stream()
                .filter(session ->
                        findOwnerStaffId(session.getPracticalScheduleId())
                                .map(current.getStaffId()::equals)
                                .orElse(false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticalSession> getAllPracticalSessions() {
        return filterVisibleSessions(practicalSessionRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PracticalSession> getPracticalSessionById(
            Long practicalSessionId) {

        Staff current = currentStaffService.requireActiveStaff();

        Optional<PracticalSession> result =
                practicalSessionRepository.findById(practicalSessionId);

        if (current.getRole() == Staff.Role.ADMIN
                || current.getRole() == Staff.Role.NON_TEACHING) {
            return result;
        }

        return result.filter(session ->
                current.getStaffId().equals(
                        getOwnerStaffId(session.getPracticalScheduleId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticalSession> getByPracticalSchedule(
            Long practicalScheduleId) {

        getOwnerStaffId(practicalScheduleId);

        return filterVisibleSessions(
                practicalSessionRepository
                        .findByPracticalScheduleId(practicalScheduleId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticalSession> getBySessionDate(LocalDate sessionDate) {

        return filterVisibleSessions(
                practicalSessionRepository.findBySessionDate(sessionDate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticalSession> getByLabAndDate(
            Long labId, LocalDate sessionDate) {

        return filterVisibleSessions(
                practicalSessionRepository
                        .findByLabIdAndSessionDate(labId, sessionDate));
    }

    @Override
    public PracticalSession savePracticalSession(
            PracticalSession practicalSession) {

        if (practicalSession == null) {
            throw new BadRequestException(
                    "Practical session details are required");
        }

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        if (practicalSession.getPracticalScheduleId() == null) {
            throw new BadRequestException("Practical schedule is required");
        }

        if (practicalSession.getSessionDate() == null) {
            throw new BadRequestException("Session date is required");
        }

        if (practicalSession.getStartTime() == null
                || practicalSession.getEndTime() == null) {
            throw new BadRequestException(
                    "Start time and end time are required");
        }

        if (!practicalSession.getEndTime()
                .isAfter(practicalSession.getStartTime())) {
            throw new BadRequestException(
                    "End time must be after start time");
        }

        if (practicalSession.getLabId() == null) {
            throw new BadRequestException("Practical lab is required");
        }

        PracticalSchedule schedule = practicalScheduleRepository
                .findById(practicalSession.getPracticalScheduleId())
                .orElseThrow(() ->
                        new BadRequestException("Practical schedule not found"));

        if (!schedule.getLabId().equals(practicalSession.getLabId())) {
            throw new BadRequestException(
                    "Lab does not match the selected practical schedule");
        }

        PracticalAssignment assignment =
                practicalAssignmentRepository.findById(
                        schedule.getPracticalAssignmentId())
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Practical assignment not found"));
        Long ownerStaffId = assignment.getStaffId();

        if (current.getRole() != Staff.Role.ADMIN
                && !current.getStaffId().equals(ownerStaffId)) {
            throw new AccessDeniedException(
                    "You can create sessions only for your own practical assignments");
        }

        if (practicalSession.getPracticalSessionId() == null) {

            if (practicalSession.getStatus() == null) {
                practicalSession.setStatus(
                        PracticalSession.Status.SCHEDULED);
            }

            if (practicalSession.getStatus()
                    != PracticalSession.Status.SCHEDULED) {
                throw new BadRequestException(
                        "New practical sessions must have SCHEDULED status");
            }

        } else {

            PracticalSession existing = practicalSessionRepository
                    .findById(practicalSession.getPracticalSessionId())
                    .orElseThrow(() ->
                            new BadRequestException(
                                    "Practical session not found"));

            currentStaffService.requireOwnerOrAdmin(
                    getOwnerStaffId(existing.getPracticalScheduleId()));

            // Status changes must use the dedicated release operation.
            practicalSession.setStatus(existing.getStatus());
        }

        if (practicalSession.getStatus() == PracticalSession.Status.SCHEDULED) {
            practicalLabRepository.findByIdForUpdate(practicalSession.getLabId())
                    .orElseThrow(() ->
                            new BadRequestException("Practical lab not found"));

            Long currentId = practicalSession.getPracticalSessionId();

            List<PracticalSession> sessionConflicts =
                    practicalSessionRepository.findOverlappingScheduledSessions(
                            practicalSession.getSessionDate(),
                            practicalSession.getStartTime(),
                            practicalSession.getEndTime(),
                            practicalSession.getLabId(),
                            assignment.getStaffId(),
                            assignment.getProgramYearId(),
                            currentId
                    );

            if (!sessionConflicts.isEmpty()) {
                throw new BadRequestException(
                        "The teacher, program year or practical lab already has a scheduled practical at this time");
            }

            if (!classSessionRepository.findOverlappingScheduledSessions(
                    practicalSession.getSessionDate(),
                    practicalSession.getStartTime(),
                    practicalSession.getEndTime(),
                    null,
                    assignment.getStaffId(),
                    assignment.getProgramYearId(),
                    null
            ).isEmpty()) {
                throw new BadRequestException(
                        "The teacher or program year already has a lecture at this time");
            }

            List<Booking> bookingConflicts =
                    bookingRepository.findConflictingBookings(
                            practicalSession.getSessionDate(),
                            practicalSession.getStartTime(),
                            practicalSession.getEndTime(),
                            null,
                            practicalSession.getLabId(),
                            null
                    );

            if (!bookingConflicts.isEmpty()) {
                throw new BadRequestException(
                        "The selected practical lab is already booked for this time");
            }
        }

        return practicalSessionRepository.save(practicalSession);
    }

    @Override
    public PracticalSession releasePracticalSession(
            Long practicalSessionId) {

        PracticalSession practicalSession =
                practicalSessionRepository.findById(practicalSessionId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Practical session not found"));

        currentStaffService.requireOwnerOrAdmin(
                getOwnerStaffId(
                        practicalSession.getPracticalScheduleId()));

        if (practicalSession.getStatus() == null) {
            throw new BadRequestException(
                    "Practical session status is not defined");
        }

        if (practicalSession.getStatus()
                == PracticalSession.Status.RELEASED) {
            throw new BadRequestException(
                    "Practical session is already released");
        }

        if (practicalSession.getStatus()
                == PracticalSession.Status.CANCELLED) {
            throw new BadRequestException(
                    "Cancelled practical session cannot be released");
        }

        if (practicalSession.getSessionDate() == null
                || practicalSession.getStartTime() == null
                || !LocalDateTime.of(
                        practicalSession.getSessionDate(),
                        practicalSession.getStartTime())
                        .isAfter(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Past or already started practical sessions cannot be released");
        }

        Staff actor = currentStaffService.getCurrentStaff();
        practicalSession.setStatus(
                PracticalSession.Status.RELEASED);

        PracticalSession releasedSession =
                practicalSessionRepository.save(practicalSession);
        auditLogService.recordEvent(
                actor.getStaffId(),
                "PRACTICAL_SESSION_RELEASED",
                "PracticalSession",
                releasedSession.getPracticalSessionId(),
                "Released practical session for "
                        + releasedSession.getSessionDate() + " "
                        + releasedSession.getStartTime() + "-"
                        + releasedSession.getEndTime());
        return releasedSession;
    }

    @Override
    public void deletePracticalSession(Long practicalSessionId) {

        PracticalSession practicalSession =
                practicalSessionRepository.findById(practicalSessionId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Practical session not found"));

        currentStaffService.requireOwnerOrAdmin(
                getOwnerStaffId(
                        practicalSession.getPracticalScheduleId()));

        practicalSessionRepository.delete(practicalSession);
    }
}
