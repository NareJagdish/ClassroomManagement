
package com.classroom.management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;

import com.classroom.management.dto.StaffResponse;
import com.classroom.management.dto.StaffUpdateRequest;
import com.classroom.management.entity.Staff;
import com.classroom.management.service.StaffService;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Get all staff
    @GetMapping
    public ResponseEntity<List<StaffResponse>> getAllStaff() {

        List<StaffResponse> staffList = staffService.getAllStaff()
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(staffList);
    }

    // Change staff status
    @PutMapping("/{staffId}/status")
    public ResponseEntity<StaffResponse> updateStaffStatus(
            @PathVariable Long staffId,
            @RequestParam Staff.Status status) {

        Staff updatedStaff =
                staffService.updateStaffStatus(staffId, status);

        return ResponseEntity.ok(convertToResponse(updatedStaff));
    }

    // Update staff information
    @PutMapping("/{staffId}")
    public ResponseEntity<StaffResponse> updateStaff(
            @PathVariable Long staffId,
            @RequestBody StaffUpdateRequest request) {

        Staff staff = staffService.getStaffById(staffId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff not found"));

        staff.setEmployeeCode(request.getEmployeeCode());
        staff.setStaffName(request.getStaffName());
        staff.setEmail(request.getEmail());
        staff.setPhone(request.getPhone());
        staff.setDepartmentId(request.getDepartmentId());

        Staff updatedStaff = staffService.saveStaff(staff);

        return ResponseEntity.ok(convertToResponse(updatedStaff));
    }

    // Delete staff
    @DeleteMapping("/{staffId}")
    public ResponseEntity<Void> deleteStaff(
            @PathVariable Long staffId) {

        staffService.getStaffById(staffId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff not found"));

        staffService.deleteStaff(staffId);

        return ResponseEntity.noContent().build();
    }

    // Convert Staff entity into response DTO
    private StaffResponse convertToResponse(Staff staff) {

        return new StaffResponse(
                staff.getStaffId(),
                staff.getEmployeeCode(),
                staff.getStaffName(),
                staff.getEmail(),
                staff.getPhone(),
                staff.getRole().name(),
                staff.getDepartmentId(),
                staff.getStatus().name()
        );
    }
}
