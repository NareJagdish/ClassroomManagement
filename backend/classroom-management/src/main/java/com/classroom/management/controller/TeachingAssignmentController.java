package com.classroom.management.controller;

import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.service.TeachingAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teaching-assignments")
public class TeachingAssignmentController {

    private final TeachingAssignmentService teachingAssignmentService;

    public TeachingAssignmentController(
            TeachingAssignmentService teachingAssignmentService) {
        this.teachingAssignmentService = teachingAssignmentService;
    }

    @GetMapping
    public ResponseEntity<List<TeachingAssignment>> getAllTeachingAssignments() {
        return ResponseEntity.ok(
                teachingAssignmentService.getAllTeachingAssignments()
        );
    }

    @GetMapping("/{assignmentId}")
    public ResponseEntity<TeachingAssignment> getTeachingAssignmentById(
            @PathVariable Long assignmentId) {

        return teachingAssignmentService
                .getTeachingAssignmentById(assignmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TeachingAssignment> createTeachingAssignment(
            @RequestBody TeachingAssignment teachingAssignment) {

        TeachingAssignment savedAssignment =
                teachingAssignmentService
                        .saveTeachingAssignment(teachingAssignment);

        return ResponseEntity.ok(savedAssignment);
    }

    @PutMapping("/{assignmentId}")
    public ResponseEntity<TeachingAssignment> updateTeachingAssignment(
            @PathVariable Long assignmentId,
            @RequestBody TeachingAssignment teachingAssignment) {

        return teachingAssignmentService
                .getTeachingAssignmentById(assignmentId)
                .map(existingAssignment -> {

                    existingAssignment.setStaffId(
                            teachingAssignment.getStaffId()
                    );

                    existingAssignment.setProgramYearId(
                            teachingAssignment.getProgramYearId()
                    );

                    existingAssignment.setCourseId(
                            teachingAssignment.getCourseId()
                    );

                    existingAssignment.setSemesterId(
                            teachingAssignment.getSemesterId()
                    );

                    return ResponseEntity.ok(
                            teachingAssignmentService
                                    .saveTeachingAssignment(
                                            existingAssignment
                                    )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{assignmentId}")
    public ResponseEntity<Void> deleteTeachingAssignment(
            @PathVariable Long assignmentId) {

        if (teachingAssignmentService
                .getTeachingAssignmentById(assignmentId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        teachingAssignmentService
                .deleteTeachingAssignment(assignmentId);

        return ResponseEntity.noContent().build();
    }
}