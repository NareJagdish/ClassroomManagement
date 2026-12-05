package com.classroom.management.service;

import com.classroom.management.entity.Staff;

import java.util.List;
import java.util.Optional;

public interface StaffService {

    List<Staff> getAllStaff();

    Optional<Staff> getStaffById(Long staffId);

    Optional<Staff> getStaffByEmployeeCode(String employeeCode);

    Optional<Staff> getStaffByEmail(String email);

    Staff saveStaff(Staff staff);

    void deleteStaff(Long staffId);
    
    Staff updateStaffStatus(Long staffId, Staff.Status status);
}