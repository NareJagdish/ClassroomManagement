package com.classroom.management.service;

import com.classroom.management.entity.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingService {

    List<Booking> getAllBookings();

    Optional<Booking> getBookingById(Long bookingId);

    List<Booking> getBookingsByStaff(Long staffId);

    List<Booking> getBookingsByDate(LocalDate bookingDate);

    List<Booking> getBookingsByClassroom(
            Long classroomId,
            LocalDate bookingDate
    );

    List<Booking> getBookingsByLab(
            Long labId,
            LocalDate bookingDate
    );

    Booking saveBooking(Booking booking);

    Booking releaseBooking(Long bookingId);

    void cancelBooking(Long bookingId);
}