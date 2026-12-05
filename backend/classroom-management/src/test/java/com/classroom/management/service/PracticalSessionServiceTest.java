package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.PracticalSession;
import com.classroom.management.entity.Staff;
import com.classroom.management.repository.BookingRepository;
import com.classroom.management.repository.ClassSessionRepository;
import com.classroom.management.repository.PracticalAssignmentRepository;
import com.classroom.management.repository.PracticalLabRepository;
import com.classroom.management.repository.PracticalScheduleRepository;
import com.classroom.management.repository.PracticalSessionRepository;

class PracticalSessionServiceTest {

    @Test
    void teacherScheduleSkipsSessionsWhosePracticalTemplateWasDeleted() {
        PracticalSessionRepository sessions =
                mock(PracticalSessionRepository.class);
        PracticalScheduleRepository schedules =
                mock(PracticalScheduleRepository.class);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        PracticalSession orphanedSession = PracticalSession.builder()
                .practicalSessionId(1L)
                .practicalScheduleId(99L)
                .build();

        when(currentStaff.requireActiveStaff()).thenReturn(
                Staff.builder()
                        .staffId(10L)
                        .role(Staff.Role.TEACHING)
                        .status(Staff.Status.ACTIVE)
                        .build());
        when(sessions.findAll()).thenReturn(List.of(orphanedSession));
        when(schedules.findById(99L)).thenReturn(Optional.empty());

        PracticalSessionServiceImpl service =
                new PracticalSessionServiceImpl(
                        sessions,
                        mock(PracticalLabRepository.class),
                        mock(BookingRepository.class),
                        schedules,
                        mock(PracticalAssignmentRepository.class),
                        mock(ClassSessionRepository.class),
                        currentStaff,
                        mock(AuditLogService.class)
                );

        assertTrue(service.getAllPracticalSessions().isEmpty());
    }
}
