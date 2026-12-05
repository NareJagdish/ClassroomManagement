package com.classroom.management.service;

import com.classroom.management.entity.Department;

import java.util.List;
import java.util.Optional;

public interface DepartmentService {

    List<Department> getAllDepartments();

    Optional<Department> getDepartmentById(Long departmentId);

    Optional<Department> getDepartmentByName(String departmentName);

    Department saveDepartment(Department department);

    void deleteDepartment(Long departmentId);
}