package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.entity.Semester;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.PracticalAssignmentRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalScheduleRepository;
import com.classroom.management.repository.PracticalSessionRepository;
import com.classroom.management.repository.SemesterRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;

class ScheduleGenerationServiceTest {

    @Test
    void weeklyScheduleGeneratesSessionsAcrossSemesterAndSkipsExistingDates() {
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        TeachingAssignmentRepository assignments =
                mock(TeachingAssignmentRepository.class);
        SemesterRepository semesters = mock(SemesterRepository.class);
        ClassSessionRepository sessions = mock(ClassSessionRepository.class);
        ClassSessionService classSessionService =
                mock(ClassSessionService.class);

        WeeklySchedule schedule = WeeklySchedule.builder()
                .scheduleId(31L)
                .assignmentId(41L)
                .dayOfWeek(1)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(11, 0))
                .classroomId(51L)
                .build();
        TeachingAssignment assignment = TeachingAssignment.builder()
                .assignmentId(41L)
                .semesterId(61L)
                .build();
        Semester semester = Semester.builder()
                .startDate(LocalDate.of(2027, 7, 1))
                .endDate(LocalDate.of(2027, 12, 30))
                .build();

        when(schedules.findById(31L)).thenReturn(Optional.of(schedule));
        when(assignments.findById(41L)).thenReturn(Optional.of(assignment));
        when(semesters.findById(61L)).thenReturn(Optional.of(semester));
        when(sessions.existsByScheduleIdAndSessionDate(
                eq(31L), any(LocalDate.class)))
                .thenAnswer(invocation ->
                        LocalDate.of(2027, 7, 12)
                                .equals(invocation.getArgument(1)));
        when(classSessionService.saveClassSession(any(ClassSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WeeklyScheduleServiceImpl service = new WeeklyScheduleServiceImpl(
                schedules,
                assignments,
                semesters,
                sessions,
                classSessionService,
                mock(PracticalScheduleRepository.class),
                mock(ClassroomRepository.class)
        );

        List<ClassSession> generated = service.generateSessions(31L);

        List<LocalDate> generatedDates = generated.stream()
                .map(ClassSession::getSessionDate)
                .toList();
        assertEquals(25, generatedDates.size());
        assertTrue(generatedDates.contains(LocalDate.of(2027, 7, 19)));
        assertTrue(generatedDates.contains(LocalDate.of(2027, 12, 27)));
        assertFalse(generatedDates.contains(LocalDate.of(2027, 7, 12)));
        verify(sessions).cancelScheduledSessionsWithoutSchedule(
                ClassSession.Status.SCHEDULED,
                ClassSession.Status.CANCELLED);
        verify(classSessionService, times(25))
                .saveClassSession(any(ClassSession.class));
    }

    @Test
    void deletingWeeklyScheduleCancelsItsDatedSessionsBeforeDeletingTemplate() {
        ClassSessionRepository sessions = mock(ClassSessionRepository.class);
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        WeeklyScheduleServiceImpl service = new WeeklyScheduleServiceImpl(
                schedules,
                mock(TeachingAssignmentRepository.class),
                mock(SemesterRepository.class),
                sessions,
                mock(ClassSessionService.class),
                mock(PracticalScheduleRepository.class),
                mock(ClassroomRepository.class)
        );

        service.deleteWeeklySchedule(31L);

        InOrder deletionOrder = inOrder(sessions, schedules);
        deletionOrder.verify(sessions).cancelScheduledSessionsForSchedule(
                31L,
                ClassSession.Status.SCHEDULED,
                ClassSession.Status.CANCELLED);
        deletionOrder.verify(schedules).deleteById(31L);
    }

    @Test
    void practicalScheduleGeneratesMatchingWeekdaysIncludingSemesterEnd() {
        PracticalScheduleRepository schedules =
                mock(PracticalScheduleRepository.class);
        PracticalAssignmentRepository assignments =
                mock(PracticalAssignmentRepository.class);
        SemesterRepository semesters = mock(SemesterRepository.class);
        PracticalSessionRepository sessions =
                mock(PracticalSessionRepository.class);
        PracticalSessionService practicalSessionService =
                mock(PracticalSessionService.class);

        PracticalSchedule schedule = PracticalSchedule.builder()
                .practicalScheduleId(32L)
                .practicalAssignmentId(42L)
                .dayOfWeek(2)
                .startTime(LocalTime.of(11, 0))
                .endTime(LocalTime.of(12, 0))
                .labId(52L)
                .build();
        PracticalAssignment assignment = PracticalAssignment.builder()
                .practicalAssignmentId(42L)
                .semesterId(62L)
                .build();
        Semester semester = Semester.builder()
                .startDate(LocalDate.of(2027, 1, 4))
                .endDate(LocalDate.of(2027, 1, 12))
                .build();

        when(schedules.findById(32L)).thenReturn(Optional.of(schedule));
        when(assignments.findById(42L)).thenReturn(Optional.of(assignment));
        when(semesters.findById(62L)).thenReturn(Optional.of(semester));
        when(sessions.existsByPracticalScheduleIdAndSessionDate(
                eq(32L), any(LocalDate.class)))
                .thenReturn(false);
        when(practicalSessionService.savePracticalSession(
                any(PracticalSession.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PracticalScheduleServiceImpl service =
                new PracticalScheduleServiceImpl(
                        schedules,
                        assignments,
                        semesters,
                        sessions,
                        practicalSessionService,
                        mock(WeeklyScheduleRepository.class),
                        mock(PracticalLabRepository.class)
                );

        List<PracticalSession> generated = service.generateSessions(32L);

        assertEquals(
                List.of(
                        LocalDate.of(2027, 1, 5),
                        LocalDate.of(2027, 1, 12)
                ),
                generated.stream()
                        .map(PracticalSession::getSessionDate)
                        .toList()
        );
        verify(sessions).cancelScheduledSessionsWithoutSchedule(
                PracticalSession.Status.SCHEDULED,
                PracticalSession.Status.CANCELLED);
        verify(practicalSessionService, times(2))
                .savePracticalSession(any(PracticalSession.class));
    }

    @Test
    void deletingPracticalScheduleCancelsItsDatedSessionsBeforeDeletingTemplate() {
        PracticalSessionRepository sessions =
                mock(PracticalSessionRepository.class);
        PracticalScheduleRepository schedules =
                mock(PracticalScheduleRepository.class);
        PracticalScheduleServiceImpl service =
                new PracticalScheduleServiceImpl(
                        schedules,
                        mock(PracticalAssignmentRepository.class),
                        mock(SemesterRepository.class),
                        sessions,
                        mock(PracticalSessionService.class),
                        mock(WeeklyScheduleRepository.class),
                        mock(PracticalLabRepository.class)
                );

        service.deletePracticalSchedule(32L);

        InOrder deletionOrder = inOrder(sessions, schedules);
        deletionOrder.verify(sessions)
                .cancelScheduledSessionsForSchedule(
                        32L,
                        PracticalSession.Status.SCHEDULED,
                        PracticalSession.Status.CANCELLED);
        deletionOrder.verify(schedules).deleteById(32L);
    }

    @Test
    void scheduleGenerationRejectsInvalidWeekday() {
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        WeeklySchedule schedule = WeeklySchedule.builder()
                .scheduleId(33L)
                .assignmentId(43L)
                .dayOfWeek(8)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .classroomId(53L)
                .build();
        when(schedules.findById(33L)).thenReturn(Optional.of(schedule));

        WeeklyScheduleServiceImpl service = new WeeklyScheduleServiceImpl(
                schedules,
                mock(TeachingAssignmentRepository.class),
                mock(SemesterRepository.class),
                mock(ClassSessionRepository.class),
                mock(ClassSessionService.class),
                mock(PracticalScheduleRepository.class),
                mock(ClassroomRepository.class)
        );

        assertThrows(BadRequestException.class,
                () -> service.generateSessions(33L));
    }

    @Test
    void weeklyTemplateRejectsOverlappingTeacherOrRoomSchedule() {
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        TeachingAssignmentRepository assignments =
                mock(TeachingAssignmentRepository.class);
        SemesterRepository semesters = mock(SemesterRepository.class);
        PracticalScheduleRepository practicalSchedules =
                mock(PracticalScheduleRepository.class);
        ClassroomRepository classrooms = mock(ClassroomRepository.class);

        TeachingAssignment assignment = TeachingAssignment.builder()
                .assignmentId(44L)
                .staffId(71L)
                .programYearId(81L)
                .semesterId(61L)
                .build();
        WeeklySchedule schedule = WeeklySchedule.builder()
                .assignmentId(44L)
                .dayOfWeek(1)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .classroomId(51L)
                .build();

        when(assignments.findById(44L)).thenReturn(Optional.of(assignment));
        when(semesters.existsById(61L)).thenReturn(true);
        when(classrooms.existsById(51L)).thenReturn(true);
        when(schedules.findConflictingSchedules(
                eq(1),
                eq(LocalTime.of(9, 0)),
                eq(LocalTime.of(10, 0)),
                eq(51L),
                eq(71L),
                eq(81L),
                eq(61L),
                isNull()
        )).thenReturn(List.of(WeeklySchedule.builder().build()));

        WeeklyScheduleServiceImpl service = new WeeklyScheduleServiceImpl(
                schedules,
                assignments,
                semesters,
                mock(ClassSessionRepository.class),
                mock(ClassSessionService.class),
                practicalSchedules,
                classrooms
        );

        assertThrows(BadRequestException.class,
                () -> service.saveWeeklySchedule(schedule));
        verify(schedules, never()).save(schedule);
    }
}
