package com.classroom.management.controller;

import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.service.PracticalAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/practical-assignments")
public class PracticalAssignmentController {

    private final PracticalAssignmentService practicalAssignmentService;

    public PracticalAssignmentController(
            PracticalAssignmentService practicalAssignmentService) {

        this.practicalAssignmentService =
                practicalAssignmentService;
    }

    @GetMapping
    public ResponseEntity<List<PracticalAssignment>>
    getAllPracticalAssignments() {

        return ResponseEntity.ok(
                practicalAssignmentService
                        .getAllPracticalAssignments()
        );
    }

    @GetMapping("/{practicalAssignmentId}")
    public ResponseEntity<PracticalAssignment>
    getPracticalAssignmentById(
            @PathVariable Long practicalAssignmentId) {

        return practicalAssignmentService
                .getPracticalAssignmentById(practicalAssignmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<PracticalAssignment>>
    getByStaff(@PathVariable Long staffId) {

        return ResponseEntity.ok(
                practicalAssignmentService.getByStaff(staffId)
        );
    }

    @GetMapping("/program-year/{programYearId}")
    public ResponseEntity<List<PracticalAssignment>>
    getByProgramYear(@PathVariable Long programYearId) {

        return ResponseEntity.ok(
                practicalAssignmentService
                        .getByProgramYear(programYearId)
        );
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<PracticalAssignment>>
    getByCourse(@PathVariable Long courseId) {

        return ResponseEntity.ok(
                practicalAssignmentService.getByCourse(courseId)
        );
    }

    @GetMapping("/semester/{semesterId}")
    public ResponseEntity<List<PracticalAssignment>>
    getBySemester(@PathVariable Long semesterId) {

        return ResponseEntity.ok(
                practicalAssignmentService.getBySemester(semesterId)
        );
    }

    @PostMapping
    public ResponseEntity<PracticalAssignment>
    createPracticalAssignment(
            @RequestBody PracticalAssignment practicalAssignment) {

        return ResponseEntity.ok(
                practicalAssignmentService
                        .savePracticalAssignment(
                                practicalAssignment
                        )
        );
    }

    @PutMapping("/{practicalAssignmentId}")
    public ResponseEntity<PracticalAssignment>
    updatePracticalAssignment(
            @PathVariable Long practicalAssignmentId,
            @RequestBody PracticalAssignment practicalAssignment) {

        return practicalAssignmentService
                .getPracticalAssignmentById(practicalAssignmentId)
                .map(existingAssignment -> {

                    existingAssignment.setStaffId(
                            practicalAssignment.getStaffId()
                    );

                    existingAssignment.setProgramYearId(
                            practicalAssignment.getProgramYearId()
                    );

                    existingAssignment.setCourseId(
                            practicalAssignment.getCourseId()
                    );

                    existingAssignment.setSemesterId(
                            practicalAssignment.getSemesterId()
                    );

                    return ResponseEntity.ok(
                            practicalAssignmentService
                                    .savePracticalAssignment(
                                            existingAssignment
                                    )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{practicalAssignmentId}")
    public ResponseEntity<Void> deletePracticalAssignment(
            @PathVariable Long practicalAssignmentId) {

        if (practicalAssignmentService
                .getPracticalAssignmentById(
                        practicalAssignmentId
                )
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        practicalAssignmentService.deletePracticalAssignment(
                practicalAssignmentId
        );

        return ResponseEntity.noContent().build();
    }
}