package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Staff;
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
}
