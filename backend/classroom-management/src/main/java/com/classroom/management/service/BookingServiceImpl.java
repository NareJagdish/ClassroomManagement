
package com.classroom.management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.management.entity.Booking;
import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalSessionRepository;
import com.classroom.management.repository.StaffRepository;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final StaffRepository staffRepository;
    private final ClassroomRepository classroomRepository;
    private final PracticalLabRepository practicalLabRepository;
    private final ClassSessionRepository classSessionRepository;
    private final PracticalSessionRepository practicalSessionRepository;
    private final CurrentStaffService currentStaffService;
    private final AuditLogService auditLogService;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            StaffRepository staffRepository,
            ClassroomRepository classroomRepository,
            PracticalLabRepository practicalLabRepository,
            ClassSessionRepository classSessionRepository,
            PracticalSessionRepository practicalSessionRepository,
            CurrentStaffService currentStaffService,
            AuditLogService auditLogService) {

        this.bookingRepository = bookingRepository;
        this.staffRepository = staffRepository;
        this.classroomRepository = classroomRepository;
        this.practicalLabRepository = practicalLabRepository;
        this.classSessionRepository = classSessionRepository;
        this.practicalSessionRepository = practicalSessionRepository;
        this.currentStaffService = currentStaffService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        if (current.getRole() == Staff.Role.ADMIN) {
            return bookingRepository.findAll();
        }

        return bookingRepository.findByStaffId(current.getStaffId());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Booking> getBookingById(Long bookingId) {

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        Optional<Booking> result = bookingRepository.findById(bookingId);

        if (current.getRole() == Staff.Role.ADMIN) {
            return result;
        }

        return result.filter(
                booking -> booking.getStaffId().equals(current.getStaffId()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByStaff(Long staffId) {

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        if (current.getRole() != Staff.Role.ADMIN
                && !current.getStaffId().equals(staffId)) {
            throw new AccessDeniedException(
                    "You cannot view another staff member's bookings");
        }

        return bookingRepository.findByStaffId(staffId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByDate(LocalDate bookingDate) {

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        List<Booking> bookings =
                bookingRepository.findByBookingDate(bookingDate);

        if (current.getRole() == Staff.Role.ADMIN) {
            return bookings;
        }

        return bookings.stream()
                .filter(b -> b.getStaffId().equals(current.getStaffId()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByClassroom(
            Long classroomId, LocalDate bookingDate) {

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        List<Booking> bookings =
                bookingRepository.findByClassroomIdAndBookingDate(
                        classroomId, bookingDate);

        if (current.getRole() == Staff.Role.ADMIN) {
            return bookings;
        }

        return bookings.stream()
                .filter(b -> b.getStaffId().equals(current.getStaffId()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByLab(
            Long labId, LocalDate bookingDate) {

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        List<Booking> bookings =
                bookingRepository.findByLabIdAndBookingDate(
                        labId, bookingDate);

        if (current.getRole() == Staff.Role.ADMIN) {
            return bookings;
        }

        return bookings.stream()
                .filter(b -> b.getStaffId().equals(current.getStaffId()))
                .collect(Collectors.toList());
    }

    @Override
    public Booking saveBooking(Booking booking) {

        if (booking == null) {
            throw new BadRequestException("Booking details are required");
        }

        Staff current = currentStaffService.requireActiveTeachingOrAdmin();

        boolean creating = booking.getBookingId() == null;

        if (creating) {

            if (current.getRole() == Staff.Role.TEACHING) {
                // A teacher can create bookings only for themselves.
                booking.setStaffId(current.getStaffId());

            } else {
                // Admin must specify the teacher for whom the booking is made.
                if (booking.getStaffId() == null) {
                    throw new BadRequestException(
                            "Staff ID is required when an administrator creates a booking");
                }

                Staff targetStaff = staffRepository.findById(booking.getStaffId())
                        .orElseThrow(() ->
                                new BadRequestException("Staff member not found"));

                if (targetStaff.getStatus() != Staff.Status.ACTIVE
                        || targetStaff.getRole() != Staff.Role.TEACHING) {
                    throw new BadRequestException(
                            "Bookings can only be created for active teaching staff");
                }
            }

            // No admin approval required.
            booking.setStatus(Booking.Status.CONFIRMED);

        } else {

            Booking existing = bookingRepository.findById(booking.getBookingId())
                    .orElseThrow(() ->
                            new BadRequestException("Booking not found"));

            currentStaffService.requireOwnerOrAdmin(existing.getStaffId());

            // Prevent changing the booking owner or status through an update.
            booking.setStaffId(existing.getStaffId());
            booking.setStatus(existing.getStatus());
        }

        if (booking.getBookingDate() == null) {
            throw new BadRequestException("Booking date is required");
        }

        if (booking.getStartTime() == null || booking.getEndTime() == null) {
            throw new BadRequestException(
                    "Start time and end time are required");
        }

        if (!booking.getEndTime().isAfter(booking.getStartTime())) {
            throw new BadRequestException(
                    "End time must be after start time");
        }

        if (booking.getClassroomId() == null && booking.getLabId() == null) {
            throw new BadRequestException(
                    "Either classroom or practical lab must be selected");
        }

        if (booking.getClassroomId() != null && booking.getLabId() != null) {
            throw new BadRequestException(
                    "Booking cannot have both classroom and practical lab");
        }

        if (booking.getCourseId() == null || booking.getProgramYearId() == null) {
            throw new BadRequestException(
                    "Course and program year are required");
        }

        if (booking.getClassroomId() != null) {
            classroomRepository.findByIdForUpdate(booking.getClassroomId())
                    .orElseThrow(() ->
                            new BadRequestException("Classroom not found"));
        } else {
            practicalLabRepository.findByIdForUpdate(booking.getLabId())
                    .orElseThrow(() ->
                            new BadRequestException("Practical lab not found"));
        }

        List<Booking> conflicts =
                bookingRepository.findConflictingBookings(
                        booking.getBookingDate(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        booking.getClassroomId(),
                        booking.getLabId(),
                        booking.getBookingId()
                );

        if (!conflicts.isEmpty()) {
            Booking conflict = conflicts.get(0);
            throw new BadRequestException(
                    "Booking #" + conflict.getBookingId()
                            + " (" + conflict.getStatus() + ") already reserves "
                            + "the selected resource on "
                            + conflict.getBookingDate() + " from "
                            + conflict.getStartTime() + " to "
                            + conflict.getEndTime()
                            + ". Releasing a lecture does not release a separate booking.");
        }

        if (booking.getClassroomId() != null
                && !classSessionRepository.findConflictingClassSessions(
                        booking.getBookingDate(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        booking.getClassroomId()
                ).isEmpty()) {

            throw new BadRequestException(
                    "The selected classroom is already occupied by a scheduled class for this time");
        }

        if (booking.getLabId() != null
                && !practicalSessionRepository.findConflictingPracticalSessions(
                        booking.getBookingDate(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        booking.getLabId()
                ).isEmpty()) {

            throw new BadRequestException(
                    "The selected practical lab is already occupied by a scheduled practical for this time");
        }

        Booking savedBooking = bookingRepository.save(booking);
        String resource = savedBooking.getClassroomId() != null
                ? "classroom " + savedBooking.getClassroomId()
                : "practical lab " + savedBooking.getLabId();
        auditLogService.recordEvent(
                current.getStaffId(),
                creating ? "BOOKING_CREATED" : "BOOKING_UPDATED",
                "Booking",
                savedBooking.getBookingId(),
                "Booked " + resource + " for "
                        + savedBooking.getBookingDate() + " "
                        + savedBooking.getStartTime() + "-"
                        + savedBooking.getEndTime());
        return savedBooking;
    }

    @Override
    public Booking releaseBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BadRequestException("Booking not found"));

        currentStaffService.requireOwnerOrAdmin(booking.getStaffId());
        if (booking.getStatus() != Booking.Status.PENDING
                && booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new BadRequestException(
                    "Only active bookings can be released");
        }

        Staff actor = currentStaffService.getCurrentStaff();
        booking.setStatus(Booking.Status.RELEASED);
        Booking releasedBooking = bookingRepository.save(booking);
        auditLogService.recordEvent(
                actor.getStaffId(),
                "BOOKING_RELEASED",
                "Booking",
                releasedBooking.getBookingId(),
                "Released booking for " + releasedBooking.getBookingDate()
                        + " " + releasedBooking.getStartTime() + "-"
                        + releasedBooking.getEndTime());
        return releasedBooking;
    }

    @Override
    public void cancelBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new BadRequestException("Booking not found"));

        currentStaffService.requireOwnerOrAdmin(booking.getStaffId());

        if (booking.getStatus() != Booking.Status.PENDING
                && booking.getStatus() != Booking.Status.CONFIRMED) {
            throw new BadRequestException(
                    "Only active bookings can be cancelled");
        }

        Staff actor = currentStaffService.getCurrentStaff();
        booking.setStatus(Booking.Status.CANCELLED);
        Booking cancelledBooking = bookingRepository.save(booking);
        auditLogService.recordEvent(
                actor.getStaffId(),
                "BOOKING_CANCELLED",
                "Booking",
                cancelledBooking.getBookingId(),
                "Cancelled booking for " + cancelledBooking.getBookingDate()
                        + " " + cancelledBooking.getStartTime() + "-"
                        + cancelledBooking.getEndTime());
    }
}
