package com.classroom.management.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.management.entity.Booking;
import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;

@SpringBootTest
@Transactional
class TimetableConflictRepositoryTest {

    private static final LocalDate SESSION_DATE = LocalDate.of(2399, 6, 15);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ClassSessionRepository classSessionRepository;

    @Autowired
    private PracticalSessionRepository practicalSessionRepository;

    @Autowired
    private TeachingAssignmentRepository teachingAssignmentRepository;

    @Autowired
    private WeeklyScheduleRepository weeklyScheduleRepository;

    @Autowired
    private PracticalAssignmentRepository practicalAssignmentRepository;

    @Autowired
    private PracticalScheduleRepository practicalScheduleRepository;

    @Test
    void classSessionQueryDetectsTeacherAndRoomConflictsButNotAdjacentTimes() {
        TeachingAssignment assignment = teachingAssignmentRepository.save(
                TeachingAssignment.builder()
                        .staffId(81001L)
                        .programYearId(82001L)
                        .courseId(83001L)
                        .semesterId(84001L)
                        .build()
        );
        WeeklySchedule schedule = weeklyScheduleRepository.save(
                WeeklySchedule.builder()
                        .assignmentId(assignment.getAssignmentId())
                        .dayOfWeek(2)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(10, 0))
                        .classroomId(85001L)
                        .build()
        );
        ClassSession session = classSessionRepository.save(
                ClassSession.builder()
                        .scheduleId(schedule.getScheduleId())
                        .sessionDate(SESSION_DATE)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(10, 0))
                        .classroomId(85001L)
                        .status(ClassSession.Status.SCHEDULED)
                        .build()
        );

        assertEquals(1, classSessionRepository
                .findConflictingClassSessions(
                        SESSION_DATE,
                        LocalTime.of(9, 30),
                        LocalTime.of(10, 30),
                        session.getClassroomId()
                ).size());

        assertEquals(1, classSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(9, 30),
                        LocalTime.of(10, 30),
                        null,
                        assignment.getStaffId(),
                        82002L,
                        null
                ).size());

        assertEquals(1, classSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(9, 15),
                        LocalTime.of(9, 45),
                        null,
                        81002L,
                        assignment.getProgramYearId(),
                        null
                ).size());

        assertTrue(classSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(10, 0),
                        LocalTime.of(11, 0),
                        session.getClassroomId(),
                        81002L,
                        82002L,
                        null
                ).isEmpty());

        assertTrue(classSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(9, 0),
                        LocalTime.of(10, 0),
                        session.getClassroomId(),
                        assignment.getStaffId(),
                        assignment.getProgramYearId(),
                        session.getSessionId()
                ).isEmpty());

        assertEquals(1, weeklyScheduleRepository
                .findConflictingSchedules(
                        2,
                        LocalTime.of(9, 30),
                        LocalTime.of(10, 30),
                        null,
                        assignment.getStaffId(),
                        82002L,
                        assignment.getSemesterId(),
                        null
                ).size());
    }

    @Test
    void practicalSessionQueryDetectsTeacherAndLabConflicts() {
        PracticalAssignment assignment = practicalAssignmentRepository.save(
                PracticalAssignment.builder()
                        .staffId(91001L)
                        .programYearId(92001L)
                        .courseId(93001L)
                        .semesterId(94001L)
                        .build()
        );
        PracticalSchedule schedule = practicalScheduleRepository.save(
                PracticalSchedule.builder()
                        .practicalAssignmentId(
                                assignment.getPracticalAssignmentId())
                        .dayOfWeek(2)
                        .startTime(LocalTime.of(11, 0))
                        .endTime(LocalTime.of(12, 0))
                        .labId(95001L)
                        .build()
        );
        PracticalSession session = practicalSessionRepository.save(
                PracticalSession.builder()
                        .practicalScheduleId(
                                schedule.getPracticalScheduleId())
                        .sessionDate(SESSION_DATE)
                        .startTime(LocalTime.of(11, 0))
                        .endTime(LocalTime.of(12, 0))
                        .labId(95001L)
                        .status(PracticalSession.Status.SCHEDULED)
                        .build()
        );

        assertEquals(1, practicalSessionRepository
                .findConflictingPracticalSessions(
                        SESSION_DATE,
                        LocalTime.of(11, 30),
                        LocalTime.of(12, 30),
                        session.getLabId()
                ).size());

        assertEquals(1, practicalSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(11, 30),
                        LocalTime.of(12, 30),
                        null,
                        91001L,
                        92002L,
                        null
                ).size());

        assertEquals(1, practicalScheduleRepository
                .findConflictingSchedules(
                        2,
                        LocalTime.of(11, 30),
                        LocalTime.of(12, 30),
                        null,
                        assignment.getStaffId(),
                        92002L,
                        assignment.getSemesterId(),
                        null
                ).size());

        assertEquals(1, practicalSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(11, 15),
                        LocalTime.of(11, 45),
                        null,
                        91002L,
                        assignment.getProgramYearId(),
                        null
                ).size());

        assertEquals(1, practicalSessionRepository
                .findOverlappingScheduledSessions(
                        SESSION_DATE,
                        LocalTime.of(11, 30),
                        LocalTime.of(12, 30),
                        95001L,
                        91002L,
                        92002L,
                        null
                ).size());
    }

    @Test
    void bookingConflictQueryDetectsOverlappingActiveBooking() {
        bookingRepository.save(
                Booking.builder()
                        .staffId(101001L)
                        .classroomId(102001L)
                        .courseId(103001L)
                        .programYearId(104001L)
                        .bookingDate(SESSION_DATE)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(10, 0))
                        .status(Booking.Status.CONFIRMED)
                        .build()
        );

        assertEquals(1, bookingRepository.findConflictingBookings(
                SESSION_DATE,
                LocalTime.of(9, 30),
                LocalTime.of(10, 30),
                102001L,
                null,
                null
        ).size());
    }

    @Test
    void orphanedScheduledClassSessionsCanBeCancelled() {
        ClassSession orphanedSession = classSessionRepository.save(
                ClassSession.builder()
                        .scheduleId(Long.MAX_VALUE)
                        .sessionDate(SESSION_DATE)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(10, 0))
                        .classroomId(85001L)
                        .status(ClassSession.Status.SCHEDULED)
                        .build()
        );

        assertTrue(classSessionRepository
                .cancelScheduledSessionsWithoutSchedule(
                        ClassSession.Status.SCHEDULED,
                        ClassSession.Status.CANCELLED) >= 1);
        assertEquals(
                ClassSession.Status.CANCELLED,
                classSessionRepository.findById(
                        orphanedSession.getSessionId())
                        .orElseThrow()
                        .getStatus());
    }

    @Test
    void orphanedScheduledPracticalSessionsCanBeCancelled() {
        PracticalSession orphanedSession = practicalSessionRepository.save(
                PracticalSession.builder()
                        .practicalScheduleId(Long.MAX_VALUE)
                        .sessionDate(SESSION_DATE)
                        .startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(10, 0))
                        .labId(95001L)
                        .status(PracticalSession.Status.SCHEDULED)
                        .build()
        );

        assertTrue(practicalSessionRepository
                .cancelScheduledSessionsWithoutSchedule(
                        PracticalSession.Status.SCHEDULED,
                        PracticalSession.Status.CANCELLED) >= 1);
        assertEquals(
                PracticalSession.Status.CANCELLED,
                practicalSessionRepository.findById(
                        orphanedSession.getPracticalSessionId())
                        .orElseThrow()
                        .getStatus());
    }
}
