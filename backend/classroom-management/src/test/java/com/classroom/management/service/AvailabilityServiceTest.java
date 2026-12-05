package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.classroom.management.dto.ResourceAvailabilityResponse;
import com.classroom.management.entity.Booking;
import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Classroom;
import com.classroom.management.entity.PracticalLab;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalSessionRepository;

class AvailabilityServiceTest {

    @Test
    void showsAvailabilityFromActiveBookingsAndScheduledSessions() {
        LocalDate date = LocalDate.of(2028, 3, 6);
        BookingRepository bookings = mock(BookingRepository.class);
        ClassSessionRepository classSessions =
                mock(ClassSessionRepository.class);
        ClassroomRepository classrooms = mock(ClassroomRepository.class);
        PracticalLabRepository labs = mock(PracticalLabRepository.class);
        PracticalSessionRepository practicalSessions =
                mock(PracticalSessionRepository.class);

        when(bookings.findByBookingDate(date)).thenReturn(List.of(
                booking(1L, 10L, null, Booking.Status.CONFIRMED),
                booking(2L, 12L, null, Booking.Status.CANCELLED)
        ));
        when(classSessions.findBySessionDate(date)).thenReturn(List.of(
                classSession(11L, ClassSession.Status.SCHEDULED),
                classSession(12L, ClassSession.Status.RELEASED)
        ));
        when(practicalSessions.findBySessionDate(date)).thenReturn(List.of(
                practicalSession(20L, PracticalSession.Status.SCHEDULED),
                practicalSession(21L, PracticalSession.Status.CANCELLED)
        ));
        when(classrooms.findAll()).thenReturn(List.of(
                classroom(10L, Classroom.Status.ACTIVE),
                classroom(11L, Classroom.Status.ACTIVE),
                classroom(12L, Classroom.Status.ACTIVE),
                classroom(13L, Classroom.Status.NON_ACTIVE)
        ));
        when(labs.findAll()).thenReturn(List.of(
                lab(20L, PracticalLab.Status.ACTIVE),
                lab(21L, PracticalLab.Status.ACTIVE)
        ));

        AvailabilityService service = new AvailabilityService(
                bookings,
                classSessions,
                classrooms,
                labs,
                practicalSessions,
                mock(CurrentStaffService.class)
        );

        List<ResourceAvailabilityResponse> availability =
                service.getAvailability(
                        date,
                        LocalTime.of(9, 30),
                        LocalTime.of(10, 30));

        assertEquals(5, availability.size());
        assertFalse(findResource(availability, "CLASSROOM", 10L).available());
        assertFalse(findResource(availability, "CLASSROOM", 11L).available());
        assertTrue(findResource(availability, "CLASSROOM", 12L).available());
        assertFalse(findResource(availability, "PRACTICAL_LAB", 20L).available());
        assertTrue(findResource(availability, "PRACTICAL_LAB", 21L).available());
    }

    @Test
    void rejectsInvalidAvailabilityTimeRange() {
        AvailabilityService service = new AvailabilityService(
                mock(BookingRepository.class),
                mock(ClassSessionRepository.class),
                mock(ClassroomRepository.class),
                mock(PracticalLabRepository.class),
                mock(PracticalSessionRepository.class),
                mock(CurrentStaffService.class)
        );

        assertThrows(BadRequestException.class,
                () -> service.getAvailability(
                        LocalDate.of(2028, 3, 6),
                        LocalTime.of(10, 0),
                        LocalTime.of(9, 0)));
    }

    private Booking booking(
            Long bookingId,
            Long classroomId,
            Long labId,
            Booking.Status status) {
        return Booking.builder()
                .bookingId(bookingId)
                .classroomId(classroomId)
                .labId(labId)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .status(status)
                .build();
    }

    private ClassSession classSession(
            Long classroomId,
            ClassSession.Status status) {
        return ClassSession.builder()
                .classroomId(classroomId)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .status(status)
                .build();
    }

    private PracticalSession practicalSession(
            Long labId,
            PracticalSession.Status status) {
        return PracticalSession.builder()
                .labId(labId)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .status(status)
                .build();
    }

    private Classroom classroom(Long id, Classroom.Status status) {
        return Classroom.builder()
                .classroomId(id)
                .roomNo("R-" + id)
                .buildingName("Building A")
                .status(status)
                .build();
    }

    private PracticalLab lab(Long id, PracticalLab.Status status) {
        return PracticalLab.builder()
                .labId(id)
                .labCode("L-" + id)
                .labName("Lab " + id)
                .buildingName("Building B")
                .status(status)
                .build();
    }

    private ResourceAvailabilityResponse findResource(
            List<ResourceAvailabilityResponse> availability,
            String resourceType,
            Long resourceId) {
        return availability.stream()
                .filter(resource ->
                        resource.resourceType().equals(resourceType)
                                && resource.resourceId().equals(resourceId))
                .findFirst()
                .orElseThrow();
    }
}
