package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.Booking;
import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Classroom;
import com.classroom.management.entity.Staff;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.PracticalSessionRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;

class ClassSessionServiceTest {

    @Test
    void teacherScheduleSkipsSessionsWhoseWeeklyTemplateWasDeleted() {
        ClassSessionRepository sessions = mock(ClassSessionRepository.class);
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        ClassSession orphanedSession = ClassSession.builder()
                .sessionId(1L)
                .scheduleId(99L)
                .build();

        when(currentStaff.requireActiveStaff()).thenReturn(
                Staff.builder()
                        .staffId(10L)
                        .role(Staff.Role.TEACHING)
                        .status(Staff.Status.ACTIVE)
                        .build());
        when(sessions.findAll()).thenReturn(List.of(orphanedSession));
        when(schedules.findById(99L)).thenReturn(Optional.empty());

        ClassSessionServiceImpl service = new ClassSessionServiceImpl(
                sessions,
                mock(ClassroomRepository.class),
                schedules,
                mock(TeachingAssignmentRepository.class),
                mock(BookingRepository.class),
                mock(PracticalSessionRepository.class),
                currentStaff,
                mock(AuditLogService.class)
        );

        assertTrue(service.getAllClassSessions().isEmpty());
    }

    @Test
    void generatedLectureReportsTheBookingThatBlocksItsClassroom() {
        ClassSessionRepository sessions = mock(ClassSessionRepository.class);
        ClassroomRepository classrooms = mock(ClassroomRepository.class);
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        TeachingAssignmentRepository assignments =
                mock(TeachingAssignmentRepository.class);
        BookingRepository bookings = mock(BookingRepository.class);
        PracticalSessionRepository practicals =
                mock(PracticalSessionRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        LocalDate date = LocalDate.of(2027, 7, 19);
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(10, 0);

        when(currentStaff.requireActiveTeachingOrAdmin()).thenReturn(
                Staff.builder()
                        .staffId(90L)
                        .role(Staff.Role.ADMIN)
                        .status(Staff.Status.ACTIVE)
                        .build());
        when(schedules.findById(1L)).thenReturn(Optional.of(
                WeeklySchedule.builder()
                        .scheduleId(1L)
                        .assignmentId(2L)
                        .classroomId(5L)
                        .build()));
        when(assignments.findById(2L)).thenReturn(Optional.of(
                TeachingAssignment.builder()
                        .assignmentId(2L)
                        .staffId(90L)
                        .programYearId(3L)
                        .build()));
        when(classrooms.findByIdForUpdate(5L)).thenReturn(Optional.of(
                Classroom.builder().classroomId(5L).build()));
        when(sessions.findOverlappingScheduledSessions(
                date, start, end, 5L, 90L, 3L, null))
                .thenReturn(List.of());
        when(practicals.findOverlappingScheduledSessions(
                date, start, end, null, 90L, 3L, null))
                .thenReturn(List.of());
        when(bookings.findConflictingBookings(
                date, start, end, 5L, null, null))
                .thenReturn(List.of(Booking.builder()
                        .bookingId(77L)
                        .bookingDate(date)
                        .startTime(start)
                        .endTime(end)
                        .status(Booking.Status.CONFIRMED)
                        .build()));

        ClassSessionServiceImpl service = new ClassSessionServiceImpl(
                sessions,
                classrooms,
                schedules,
                assignments,
                bookings,
                practicals,
                currentStaff,
                mock(AuditLogService.class)
        );

        BadRequestException error = assertThrows(
                BadRequestException.class,
                () -> service.saveClassSession(ClassSession.builder()
                        .scheduleId(1L)
                        .sessionDate(date)
                        .startTime(start)
                        .endTime(end)
                        .classroomId(5L)
                        .build())
        );

        assertTrue(error.getMessage().contains("Booking #77 (CONFIRMED)"));
        assertTrue(error.getMessage().contains(date.toString()));
        assertTrue(error.getMessage().contains(start.toString()));
        assertTrue(error.getMessage().contains(end.toString()));
        assertTrue(error.getMessage().contains(
                "Release or cancel this booking before generating the lecture."));
    }
}
