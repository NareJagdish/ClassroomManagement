package com.classroom.management.service;

import com.classroom.management.entity.Staff;
import com.classroom.management.repository.StaffRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;

    public StaffServiceImpl(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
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
    public Staff updateStaffStatus(Long staffId, Staff.Status status) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() ->
                        new RuntimeException("Staff not found with ID: " + staffId)
                );

        staff.setStatus(status);

        return staffRepository.save(staff);
    }
}