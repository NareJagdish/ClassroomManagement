package com.classroom.management.controller;

import com.classroom.management.entity.Semester;
import com.classroom.management.service.SemesterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final SemesterService semesterService;

    public SemesterController(SemesterService semesterService) {
        this.semesterService = semesterService;
    }

    @GetMapping
    public ResponseEntity<List<Semester>> getAllSemesters() {
        return ResponseEntity.ok(
                semesterService.getAllSemesters()
        );
    }

    @GetMapping("/{semesterId}")
    public ResponseEntity<Semester> getSemesterById(
            @PathVariable Long semesterId) {

        return semesterService
                .getSemesterById(semesterId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Semester> createSemester(
            @RequestBody Semester semester) {

        Semester savedSemester =
                semesterService.saveSemester(semester);

        return ResponseEntity.ok(savedSemester);
    }

    @PutMapping("/{semesterId}")
    public ResponseEntity<Semester> updateSemester(
            @PathVariable Long semesterId,
            @RequestBody Semester semester) {

        return semesterService
                .getSemesterById(semesterId)
                .map(existingSemester -> {

                    existingSemester.setAcademicYearId(
                            semester.getAcademicYearId()
                    );

                    existingSemester.setSemesterNo(
                            semester.getSemesterNo()
                    );

                    existingSemester.setStartDate(
                            semester.getStartDate()
                    );

                    existingSemester.setEndDate(
                            semester.getEndDate()
                    );

                    existingSemester.setStatus(
                            semester.getStatus()
                    );

                    return ResponseEntity.ok(
                            semesterService.saveSemester(
                                    existingSemester
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{semesterId}")
    public ResponseEntity<Void> deleteSemester(
            @PathVariable Long semesterId) {

        if (semesterService
                .getSemesterById(semesterId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        semesterService.deleteSemester(semesterId);

        return ResponseEntity.noContent().build();
    }
}