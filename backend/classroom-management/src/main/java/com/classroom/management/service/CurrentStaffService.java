
package com.classroom.management.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.classroom.management.entity.Staff;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.StaffRepository;

@Service
public class CurrentStaffService {

    private final StaffRepository staffRepository;

    public CurrentStaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public Staff getCurrentStaff() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null) {
            throw new AccessDeniedException(
                    "Authentication is required");
        }

        return staffRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Logged-in staff member not found"));
    }
    
    public Staff requireActiveStaff() {

        Staff staff = getCurrentStaff();

        if (staff.getStatus() != Staff.Status.ACTIVE) {
            throw new AccessDeniedException(
                    "Inactive staff members cannot perform this operation");
        }

        return staff;
    }

    public Staff requireActiveTeachingOrAdmin() {

        Staff staff = getCurrentStaff();

        if (staff.getStatus() != Staff.Status.ACTIVE) {
            throw new AccessDeniedException(
                    "Inactive staff members cannot perform this operation");
        }

        if (staff.getRole() != Staff.Role.TEACHING
                && staff.getRole() != Staff.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only teaching staff and administrators can perform this operation");
        }

        return staff;
    }

    public boolean isAdmin() {
        Staff staff = getCurrentStaff();
        return staff.getRole() == Staff.Role.ADMIN;
    }

    public void requireOwnerOrAdmin(Long ownerStaffId) {

        Staff currentStaff = requireActiveTeachingOrAdmin();

        if (currentStaff.getRole() == Staff.Role.ADMIN) {
            return;
        }

        if (ownerStaffId == null
                || !ownerStaffId.equals(currentStaff.getStaffId())) {
            throw new AccessDeniedException(
                    "You are not authorized to manage another staff member's record");
        }
    }

    public void requireAdmin() {

        Staff staff = getCurrentStaff();

        if (staff.getStatus() != Staff.Status.ACTIVE
                || staff.getRole() != Staff.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only active administrators can perform this operation");
        }
    }
}

