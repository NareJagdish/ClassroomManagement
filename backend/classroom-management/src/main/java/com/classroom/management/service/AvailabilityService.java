package com.classroom.management.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class AvailabilityService {

    private final BookingRepository bookingRepository;
    private final ClassSessionRepository classSessionRepository;
    private final ClassroomRepository classroomRepository;
    private final PracticalLabRepository practicalLabRepository;
    private final PracticalSessionRepository practicalSessionRepository;
    private final CurrentStaffService currentStaffService;

    public AvailabilityService(
            BookingRepository bookingRepository,
            ClassSessionRepository classSessionRepository,
            ClassroomRepository classroomRepository,
            PracticalLabRepository practicalLabRepository,
            PracticalSessionRepository practicalSessionRepository,
            CurrentStaffService currentStaffService) {
        this.bookingRepository = bookingRepository;
        this.classSessionRepository = classSessionRepository;
        this.classroomRepository = classroomRepository;
        this.practicalLabRepository = practicalLabRepository;
        this.practicalSessionRepository = practicalSessionRepository;
        this.currentStaffService = currentStaffService;
    }

    @Transactional(readOnly = true)
    public List<ResourceAvailabilityResponse> getAvailability(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {
        currentStaffService.requireActiveStaff();

        if (date == null
                || startTime == null
                || endTime == null
                || !endTime.isAfter(startTime)) {
            throw new BadRequestException(
                    "A date and valid start/end time range are required");
        }

        List<Booking> activeBookings = bookingRepository.findByBookingDate(date)
                .stream()
                .filter(booking ->
                        booking.getStatus() == Booking.Status.PENDING
                                || booking.getStatus() == Booking.Status.CONFIRMED)
                .filter(booking -> overlaps(
                        booking.getStartTime(),
                        booking.getEndTime(),
                        startTime,
                        endTime))
                .toList();
        List<ClassSession> scheduledClasses =
                classSessionRepository.findBySessionDate(date)
                        .stream()
                        .filter(session ->
                                session.getStatus() == ClassSession.Status.SCHEDULED)
                        .filter(session -> overlaps(
                                session.getStartTime(),
                                session.getEndTime(),
                                startTime,
                                endTime))
                        .toList();
        List<PracticalSession> scheduledPracticals =
                practicalSessionRepository.findBySessionDate(date)
                        .stream()
                        .filter(session ->
                                session.getStatus()
                                        == PracticalSession.Status.SCHEDULED)
                        .filter(session -> overlaps(
                                session.getStartTime(),
                                session.getEndTime(),
                                startTime,
                                endTime))
                        .toList();

        List<ResourceAvailabilityResponse> resources = new ArrayList<>();
        for (Classroom classroom : classroomRepository.findAll()) {
            if (classroom.getStatus() == Classroom.Status.ACTIVE) {
                boolean booked = activeBookings.stream().anyMatch(booking ->
                        classroom.getClassroomId().equals(
                                booking.getClassroomId()))
                        || scheduledClasses.stream().anyMatch(session ->
                                classroom.getClassroomId().equals(
                                        session.getClassroomId()));
                resources.add(new ResourceAvailabilityResponse(
                        "CLASSROOM",
                        classroom.getClassroomId(),
                        classroom.getRoomNo(),
                        classroom.getBuildingName(),
                        !booked));
            }
        }

        for (PracticalLab lab : practicalLabRepository.findAll()) {
            if (lab.getStatus() == PracticalLab.Status.ACTIVE) {
                boolean booked = activeBookings.stream().anyMatch(booking ->
                        lab.getLabId().equals(booking.getLabId()))
                        || scheduledPracticals.stream().anyMatch(session ->
                                lab.getLabId().equals(session.getLabId()));
                resources.add(new ResourceAvailabilityResponse(
                        "PRACTICAL_LAB",
                        lab.getLabId(),
                        lab.getLabCode() + " - " + lab.getLabName(),
                        lab.getBuildingName(),
                        !booked));
            }
        }
        return resources;
    }

    private boolean overlaps(
            LocalTime existingStart,
            LocalTime existingEnd,
            LocalTime requestedStart,
            LocalTime requestedEnd) {
        return existingStart.isBefore(requestedEnd)
                && existingEnd.isAfter(requestedStart);
    }
}
