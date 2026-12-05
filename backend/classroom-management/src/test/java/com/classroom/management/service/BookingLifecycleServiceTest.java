package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.Booking;
import com.classroom.management.entity.Classroom;
import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalSessionRepository;
import com.classroom.management.repository.StaffRepository;

class BookingLifecycleServiceTest {

    @Test
    void creatingBookingPersistsAnAuditEvent() {
        BookingRepository bookings = mock(BookingRepository.class);
        ClassroomRepository classrooms = mock(ClassroomRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        AuditLogService auditLogs = mock(AuditLogService.class);
        Staff actor = activeTeacher();
        Booking booking = activeBooking(null);

        when(currentStaff.requireActiveTeachingOrAdmin()).thenReturn(actor);
        when(classrooms.findByIdForUpdate(2L))
                .thenReturn(Optional.of(Classroom.builder()
                        .classroomId(2L)
                        .build()));
        when(bookings.findConflictingBookings(
                any(LocalDate.class),
                any(LocalTime.class),
                any(LocalTime.class),
                eq(2L),
                isNull(),
                isNull()))
                .thenReturn(List.of());
        when(bookings.save(booking)).thenAnswer(invocation -> {
            Booking saved = invocation.getArgument(0);
            saved.setBookingId(5L);
            return saved;
        });

        BookingServiceImpl service = service(
                bookings, classrooms, currentStaff, auditLogs);

        Booking saved = service.saveBooking(booking);

        assertSame(booking, saved);
        assertEquals(Booking.Status.CONFIRMED, saved.getStatus());
        verify(auditLogs).recordEvent(
                1L,
                "BOOKING_CREATED",
                "Booking",
                5L,
                "Booked classroom 2 for " + saved.getBookingDate()
                        + " 09:00-10:00");
    }

    @Test
    void releasingBookingMakesItAvailableAndRecordsAnAuditEvent() {
        BookingRepository bookings = mock(BookingRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        AuditLogService auditLogs = mock(AuditLogService.class);
        Staff actor = activeTeacher();
        Booking booking = activeBooking(5L);

        when(bookings.findById(5L)).thenReturn(Optional.of(booking));
        when(currentStaff.getCurrentStaff()).thenReturn(actor);
        when(bookings.save(booking)).thenReturn(booking);

        BookingServiceImpl service = service(
                bookings, mock(ClassroomRepository.class), currentStaff, auditLogs);

        Booking released = service.releaseBooking(5L);

        assertEquals(Booking.Status.RELEASED, released.getStatus());
        verify(auditLogs).recordEvent(
                eq(1L),
                eq("BOOKING_RELEASED"),
                eq("Booking"),
                eq(5L),
                anyString());
    }

    @Test
    void bookingConflictIdentifiesSeparateActiveBooking() {
        BookingRepository bookings = mock(BookingRepository.class);
        ClassroomRepository classrooms = mock(ClassroomRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        Booking conflictingBooking = activeBooking(77L);

        when(currentStaff.requireActiveTeachingOrAdmin())
                .thenReturn(activeTeacher());
        when(classrooms.findByIdForUpdate(2L))
                .thenReturn(Optional.of(Classroom.builder()
                        .classroomId(2L)
                        .build()));
        when(bookings.findConflictingBookings(
                any(LocalDate.class),
                any(LocalTime.class),
                any(LocalTime.class),
                eq(2L),
                isNull(),
                isNull()))
                .thenReturn(List.of(conflictingBooking));

        BookingServiceImpl service = service(
                bookings,
                classrooms,
                currentStaff,
                mock(AuditLogService.class));

        BadRequestException error = assertThrows(
                BadRequestException.class,
                () -> service.saveBooking(activeBooking(null))
        );

        assertTrue(error.getMessage().contains("Booking #77 (CONFIRMED)"));
        assertTrue(error.getMessage().contains(
                "Releasing a lecture does not release a separate booking."));
    }

    @Test
    void cancellingBookingRetainsItsHistoryAndRecordsAnAuditEvent() {
        BookingRepository bookings = mock(BookingRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        AuditLogService auditLogs = mock(AuditLogService.class);
        Staff actor = activeTeacher();
        Booking booking = activeBooking(5L);

        when(bookings.findById(5L)).thenReturn(Optional.of(booking));
        when(currentStaff.getCurrentStaff()).thenReturn(actor);
        when(bookings.save(booking)).thenReturn(booking);

        BookingServiceImpl service = service(
                bookings, mock(ClassroomRepository.class), currentStaff, auditLogs);

        service.cancelBooking(5L);

        assertEquals(Booking.Status.CANCELLED, booking.getStatus());
        verify(bookings).save(booking);
        verify(auditLogs).recordEvent(
                eq(1L),
                eq("BOOKING_CANCELLED"),
                eq("Booking"),
                eq(5L),
                anyString());
    }

    private BookingServiceImpl service(
            BookingRepository bookings,
            ClassroomRepository classrooms,
            CurrentStaffService currentStaff,
            AuditLogService auditLogs) {
        return new BookingServiceImpl(
                bookings,
                mock(StaffRepository.class),
                classrooms,
                mock(PracticalLabRepository.class),
                mock(ClassSessionRepository.class),
                mock(PracticalSessionRepository.class),
                currentStaff,
                auditLogs
        );
    }

    private Staff activeTeacher() {
        return Staff.builder()
                .staffId(1L)
                .role(Staff.Role.TEACHING)
                .status(Staff.Status.ACTIVE)
                .build();
    }

    private Booking activeBooking(Long bookingId) {
        return Booking.builder()
                .bookingId(bookingId)
                .classroomId(2L)
                .courseId(3L)
                .programYearId(4L)
                .bookingDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .status(Booking.Status.CONFIRMED)
                .build();
    }
}
