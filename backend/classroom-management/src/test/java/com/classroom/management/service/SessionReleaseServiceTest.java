package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.entity.Staff;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.PracticalAssignmentRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalScheduleRepository;
import com.classroom.management.repository.PracticalSessionRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;

class SessionReleaseServiceTest {

    @Test
    void classSessionCannotBeReleasedAfterItsStartTime() {
        ClassSessionRepository sessions = mock(ClassSessionRepository.class);
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        TeachingAssignmentRepository assignments =
                mock(TeachingAssignmentRepository.class);

        LocalDateTime startedAt = LocalDateTime.now().minusMinutes(1);
        ClassSession session = ClassSession.builder()
                .sessionId(1L)
                .scheduleId(2L)
                .sessionDate(startedAt.toLocalDate())
                .startTime(startedAt.toLocalTime())
                .status(ClassSession.Status.SCHEDULED)
                .build();
        WeeklySchedule schedule = WeeklySchedule.builder()
                .scheduleId(2L)
                .assignmentId(3L)
                .build();
        TeachingAssignment assignment = TeachingAssignment.builder()
                .assignmentId(3L)
                .staffId(4L)
                .build();

        when(sessions.findById(1L)).thenReturn(Optional.of(session));
        when(schedules.findById(2L)).thenReturn(Optional.of(schedule));
        when(assignments.findById(3L)).thenReturn(Optional.of(assignment));

        ClassSessionServiceImpl service = new ClassSessionServiceImpl(
                sessions,
                mock(ClassroomRepository.class),
                schedules,
                assignments,
                mock(BookingRepository.class),
                mock(PracticalSessionRepository.class),
                mock(CurrentStaffService.class),
                mock(AuditLogService.class)
        );

        assertThrows(BadRequestException.class,
                () -> service.releaseClassSession(1L));
        verify(sessions, never()).save(session);
    }

    @Test
    void practicalSessionCannotBeReleasedAfterItsStartTime() {
        PracticalSessionRepository sessions =
                mock(PracticalSessionRepository.class);
        PracticalScheduleRepository schedules =
                mock(PracticalScheduleRepository.class);
        PracticalAssignmentRepository assignments =
                mock(PracticalAssignmentRepository.class);

        LocalDateTime startedAt = LocalDateTime.now().minusMinutes(1);
        PracticalSession session = PracticalSession.builder()
                .practicalSessionId(11L)
                .practicalScheduleId(12L)
                .sessionDate(startedAt.toLocalDate())
                .startTime(startedAt.toLocalTime())
                .status(PracticalSession.Status.SCHEDULED)
                .build();
        PracticalSchedule schedule = PracticalSchedule.builder()
                .practicalScheduleId(12L)
                .practicalAssignmentId(13L)
                .build();
        PracticalAssignment assignment = PracticalAssignment.builder()
                .practicalAssignmentId(13L)
                .staffId(14L)
                .build();

        when(sessions.findById(11L)).thenReturn(Optional.of(session));
        when(schedules.findById(12L)).thenReturn(Optional.of(schedule));
        when(assignments.findById(13L)).thenReturn(Optional.of(assignment));

        PracticalSessionServiceImpl service =
                new PracticalSessionServiceImpl(
                        sessions,
                        mock(PracticalLabRepository.class),
                        mock(BookingRepository.class),
                        schedules,
                        assignments,
                        mock(ClassSessionRepository.class),
                        mock(CurrentStaffService.class),
                        mock(AuditLogService.class)
                );

        assertThrows(BadRequestException.class,
                () -> service.releasePracticalSession(11L));
        verify(sessions, never()).save(session);
    }

    @Test
    void futureClassSessionReleaseIsAudited() {
        ClassSessionRepository sessions = mock(ClassSessionRepository.class);
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        TeachingAssignmentRepository assignments =
                mock(TeachingAssignmentRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        AuditLogService auditLogs = mock(AuditLogService.class);

        LocalDateTime startAt = LocalDateTime.now()
                .plusDays(1)
                .withHour(9)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        ClassSession session = ClassSession.builder()
                .sessionId(21L)
                .scheduleId(22L)
                .sessionDate(startAt.toLocalDate())
                .startTime(startAt.toLocalTime())
                .endTime(startAt.plusHours(1).toLocalTime())
                .status(ClassSession.Status.SCHEDULED)
                .build();
        WeeklySchedule schedule = WeeklySchedule.builder()
                .scheduleId(22L)
                .assignmentId(23L)
                .build();
        TeachingAssignment assignment = TeachingAssignment.builder()
                .assignmentId(23L)
                .staffId(24L)
                .build();
        Staff actor = Staff.builder().staffId(24L).build();

        when(sessions.findById(21L)).thenReturn(Optional.of(session));
        when(schedules.findById(22L)).thenReturn(Optional.of(schedule));
        when(assignments.findById(23L)).thenReturn(Optional.of(assignment));
        when(currentStaff.getCurrentStaff()).thenReturn(actor);
        when(sessions.save(session)).thenReturn(session);

        ClassSessionServiceImpl service = new ClassSessionServiceImpl(
                sessions,
                mock(ClassroomRepository.class),
                schedules,
                assignments,
                mock(BookingRepository.class),
                mock(PracticalSessionRepository.class),
                currentStaff,
                auditLogs
        );

        assertEquals(ClassSession.Status.RELEASED,
                service.releaseClassSession(21L).getStatus());
        verify(auditLogs).recordEvent(
                eq(24L),
                eq("CLASS_SESSION_RELEASED"),
                eq("ClassSession"),
                eq(21L),
                anyString());
    }

    @Test
    void futurePracticalSessionReleaseIsAudited() {
        PracticalSessionRepository sessions =
                mock(PracticalSessionRepository.class);
        PracticalScheduleRepository schedules =
                mock(PracticalScheduleRepository.class);
        PracticalAssignmentRepository assignments =
                mock(PracticalAssignmentRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        AuditLogService auditLogs = mock(AuditLogService.class);

        LocalDateTime startAt = LocalDateTime.now()
                .plusDays(1)
                .withHour(9)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
        PracticalSession session = PracticalSession.builder()
                .practicalSessionId(31L)
                .practicalScheduleId(32L)
                .sessionDate(startAt.toLocalDate())
                .startTime(startAt.toLocalTime())
                .endTime(startAt.plusHours(1).toLocalTime())
                .status(PracticalSession.Status.SCHEDULED)
                .build();
        PracticalSchedule schedule = PracticalSchedule.builder()
                .practicalScheduleId(32L)
                .practicalAssignmentId(33L)
                .build();
        PracticalAssignment assignment = PracticalAssignment.builder()
                .practicalAssignmentId(33L)
                .staffId(34L)
                .build();
        Staff actor = Staff.builder().staffId(34L).build();

        when(sessions.findById(31L)).thenReturn(Optional.of(session));
        when(schedules.findById(32L)).thenReturn(Optional.of(schedule));
        when(assignments.findById(33L)).thenReturn(Optional.of(assignment));
        when(currentStaff.getCurrentStaff()).thenReturn(actor);
        when(sessions.save(session)).thenReturn(session);

        PracticalSessionServiceImpl service =
                new PracticalSessionServiceImpl(
                        sessions,
                        mock(PracticalLabRepository.class),
                        mock(BookingRepository.class),
                        schedules,
                        assignments,
                        mock(ClassSessionRepository.class),
                        currentStaff,
                        auditLogs
                );

        assertEquals(PracticalSession.Status.RELEASED,
                service.releasePracticalSession(31L).getStatus());
        verify(auditLogs).recordEvent(
                eq(34L),
                eq("PRACTICAL_SESSION_RELEASED"),
                eq("PracticalSession"),
                eq(31L),
                anyString());
    }
}
