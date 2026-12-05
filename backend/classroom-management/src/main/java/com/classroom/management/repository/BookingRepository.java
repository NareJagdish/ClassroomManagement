
package com.classroom.management.repository;

import com.classroom.management.entity.Booking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStaffId(Long staffId);

    List<Booking> findByBookingDate(LocalDate bookingDate);

    List<Booking> findByClassroomIdAndBookingDate(
            Long classroomId, LocalDate bookingDate);

    List<Booking> findByLabIdAndBookingDate(
            Long labId, LocalDate bookingDate);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("""
        SELECT b
        FROM Booking b
        WHERE b.bookingDate = :bookingDate
          AND b.startTime < :endTime
          AND b.endTime > :startTime
          AND b.status IN ('PENDING', 'CONFIRMED')
          AND (:excludeBookingId IS NULL OR b.bookingId <> :excludeBookingId)
          AND (
                (:classroomId IS NOT NULL AND b.classroomId = :classroomId)
                OR
                (:labId IS NOT NULL AND b.labId = :labId)
              )
        """)
    List<Booking> findConflictingBookings(
            @Param("bookingDate") LocalDate bookingDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("classroomId") Long classroomId,
            @Param("labId") Long labId,
            @Param("excludeBookingId") Long excludeBookingId
    );
}
