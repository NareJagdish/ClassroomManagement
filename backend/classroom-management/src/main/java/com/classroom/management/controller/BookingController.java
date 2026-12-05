
package com.classroom.management.controller;

import com.classroom.management.entity.Booking;
import com.classroom.management.service.BookingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable Long bookingId) {

        return bookingService.getBookingById(bookingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestBody Booking booking) {

        Booking savedBooking = bookingService.saveBooking(booking);

        return ResponseEntity.ok(savedBooking);
    }

    @PutMapping("/{bookingId}")
    public ResponseEntity<Booking> updateBooking(
            @PathVariable Long bookingId,
            @RequestBody Booking booking) {

        return bookingService.getBookingById(bookingId)
                .map(existingBooking -> {

                    existingBooking.setClassroomId(
                            booking.getClassroomId());

                    existingBooking.setLabId(
                            booking.getLabId());

                    existingBooking.setCourseId(
                            booking.getCourseId());

                    existingBooking.setProgramYearId(
                            booking.getProgramYearId());

                    existingBooking.setBookingDate(
                            booking.getBookingDate());

                    existingBooking.setStartTime(
                            booking.getStartTime());

                    existingBooking.setEndTime(
                            booking.getEndTime());

                    existingBooking.setPurpose(
                            booking.getPurpose());

                    // Do not accept staffId or status from the request.
                    Booking updatedBooking =
                            bookingService.saveBooking(existingBooking);

                    return ResponseEntity.ok(updatedBooking);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{bookingId}/release")
    public ResponseEntity<Booking> releaseBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.releaseBooking(bookingId));
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable Long bookingId) {

        if (bookingService.getBookingById(bookingId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        bookingService.cancelBooking(bookingId);

        return ResponseEntity.noContent().build();
    }
}
