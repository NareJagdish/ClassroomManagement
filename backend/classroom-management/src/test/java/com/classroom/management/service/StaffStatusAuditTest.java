package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.Staff;
import com.classroom.management.repository.StaffRepository;

class StaffStatusAuditTest {

    @Test
    void statusChangeRequiresAdminAndRecordsTheActorAndTarget() {
        StaffRepository staffRepository = mock(StaffRepository.class);
        CurrentStaffService currentStaffService =
                mock(CurrentStaffService.class);
        AuditLogService auditLogService = mock(AuditLogService.class);
        Staff actor = Staff.builder()
                .staffId(1L)
                .role(Staff.Role.ADMIN)
                .status(Staff.Status.ACTIVE)
                .build();
        Staff target = Staff.builder()
                .staffId(2L)
                .role(Staff.Role.TEACHING)
                .status(Staff.Status.NON_ACTIVE)
                .build();

        when(currentStaffService.getCurrentStaff()).thenReturn(actor);
        when(staffRepository.findById(2L)).thenReturn(Optional.of(target));
        when(staffRepository.save(target)).thenReturn(target);

        StaffServiceImpl service = new StaffServiceImpl(
                staffRepository,
                currentStaffService,
                auditLogService
        );

        Staff updated = service.updateStaffStatus(2L, Staff.Status.ACTIVE);

        assertEquals(Staff.Status.ACTIVE, updated.getStatus());
        verify(currentStaffService).requireAdmin();
        verify(auditLogService).recordEvent(
                eq(1L),
                eq("STAFF_STATUS_CHANGED"),
                eq("Staff"),
                eq(2L),
                eq("Changed staff status from NON_ACTIVE to ACTIVE"));
    }
}
