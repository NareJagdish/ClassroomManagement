package com.classroom.management.controller;

import com.classroom.management.entity.Department;
import com.classroom.management.service.DepartmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(
                departmentService.getAllDepartments()
        );
    }

    @GetMapping("/{departmentId}")
    public ResponseEntity<Department> getDepartmentById(
            @PathVariable Long departmentId
    ) {
        return departmentService.getDepartmentById(departmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Department> createDepartment(
            @RequestBody Department department
    ) {
        Department savedDepartment =
                departmentService.saveDepartment(department);

        return ResponseEntity.ok(savedDepartment);
    }

    @PutMapping("/{departmentId}")
    public ResponseEntity<Department> updateDepartment(
            @PathVariable Long departmentId,
            @RequestBody Department department
    ) {
        return departmentService.getDepartmentById(departmentId)
                .map(existingDepartment -> {

                    existingDepartment.setDepartmentName(
                            department.getDepartmentName()
                    );

                    existingDepartment.setStatus(
                            department.getStatus()
                    );

                    return ResponseEntity.ok(
                            departmentService.saveDepartment(
                                    existingDepartment
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{departmentId}")
    public ResponseEntity<Void> deleteDepartment(
            @PathVariable Long departmentId
    ) {
        if (departmentService.getDepartmentById(departmentId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        departmentService.deleteDepartment(departmentId);

        return ResponseEntity.noContent().build();
    }
}