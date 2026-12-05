package com.classroom.management.repository;

import com.classroom.management.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    Optional<Staff> findByEmployeeCode(String employeeCode);

    Optional<Staff> findByEmail(String email);

    Optional<Staff> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmployeeCode(String employeeCode);
}