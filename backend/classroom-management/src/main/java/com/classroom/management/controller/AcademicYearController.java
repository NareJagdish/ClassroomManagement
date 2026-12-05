package com.classroom.management.controller;

import com.classroom.management.entity.AcademicYear;
import com.classroom.management.service.AcademicYearService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic-years")
public class AcademicYearController {

    private final AcademicYearService academicYearService;

    public AcademicYearController(AcademicYearService academicYearService) {
        this.academicYearService = academicYearService;
    }

    @GetMapping
    public ResponseEntity<List<AcademicYear>> getAllAcademicYears() {
        return ResponseEntity.ok(
                academicYearService.getAllAcademicYears()
        );
    }

    @GetMapping("/{academicYearId}")
    public ResponseEntity<AcademicYear> getAcademicYearById(
            @PathVariable Long academicYearId) {

        return academicYearService
                .getAcademicYearById(academicYearId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AcademicYear> createAcademicYear(
            @RequestBody AcademicYear academicYear) {

        AcademicYear savedAcademicYear =
                academicYearService.saveAcademicYear(academicYear);

        return ResponseEntity.ok(savedAcademicYear);
    }

    @PutMapping("/{academicYearId}")
    public ResponseEntity<AcademicYear> updateAcademicYear(
            @PathVariable Long academicYearId,
            @RequestBody AcademicYear academicYear) {

        return academicYearService
                .getAcademicYearById(academicYearId)
                .map(existingAcademicYear -> {

                    existingAcademicYear.setAcademicYear(
                            academicYear.getAcademicYear()
                    );

                    existingAcademicYear.setStartDate(
                            academicYear.getStartDate()
                    );

                    existingAcademicYear.setEndDate(
                            academicYear.getEndDate()
                    );

                    existingAcademicYear.setStatus(
                            academicYear.getStatus()
                    );

                    return ResponseEntity.ok(
                            academicYearService.saveAcademicYear(
                                    existingAcademicYear
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{academicYearId}")
    public ResponseEntity<Void> deleteAcademicYear(
            @PathVariable Long academicYearId) {

        if (academicYearService
                .getAcademicYearById(academicYearId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        academicYearService.deleteAcademicYear(academicYearId);

        return ResponseEntity.noContent().build();
    }
}