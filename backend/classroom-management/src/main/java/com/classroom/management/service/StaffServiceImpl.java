package com.classroom.management.service;

import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.StaffRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;
    private final CurrentStaffService currentStaffService;
    private final AuditLogService auditLogService;

    public StaffServiceImpl(
            StaffRepository staffRepository,
            CurrentStaffService currentStaffService,
            AuditLogService auditLogService) {
        this.staffRepository = staffRepository;
        this.currentStaffService = currentStaffService;
        this.auditLogService = auditLogService;
    }

    @Override
    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    @Override
    public Optional<Staff> getStaffById(Long staffId) {
        return staffRepository.findById(staffId);
    }

    @Override
    public Optional<Staff> getStaffByEmployeeCode(String employeeCode) {
        return staffRepository.findByEmployeeCode(employeeCode);
    }

    @Override
    public Optional<Staff> getStaffByEmail(String email) {
        return staffRepository.findByEmail(email);
    }

    @Override
    public Staff saveStaff(Staff staff) {
        return staffRepository.save(staff);
    }

    @Override
    public void deleteStaff(Long staffId) {
        staffRepository.deleteById(staffId);
    }
    
    @Override
    @Transactional
    public Staff updateStaffStatus(Long staffId, Staff.Status status) {
        currentStaffService.requireAdmin();
        if (status == null) {
            throw new BadRequestException("Staff status is required");
        }

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new RuntimeException("Staff not found with ID: " + staffId)
                );

        Staff.Status previousStatus = staff.getStatus();
        staff.setStatus(status);

        Staff updatedStaff = staffRepository.save(staff);
        if (previousStatus != status) {
            Staff actor = currentStaffService.getCurrentStaff();
            auditLogService.recordEvent(
                    actor.getStaffId(),
                    "STAFF_STATUS_CHANGED",
                    "Staff",
                    updatedStaff.getStaffId(),
                    "Changed staff status from " + previousStatus
                            + " to " + status);
        }
        return updatedStaff;
    }
}