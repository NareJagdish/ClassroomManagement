package com.classroom.management.controller;

import com.classroom.management.entity.ProgramYear;
import com.classroom.management.service.ProgramYearService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/program-years")
public class ProgramYearController {

    private final ProgramYearService programYearService;

    public ProgramYearController(ProgramYearService programYearService) {
        this.programYearService = programYearService;
    }

    @GetMapping
    public ResponseEntity<List<ProgramYear>> getAllProgramYears() {
        return ResponseEntity.ok(programYearService.getAllProgramYears());
    }

    @GetMapping("/{programYearId}")
    public ResponseEntity<ProgramYear> getProgramYearById(
            @PathVariable Long programYearId) {

        return programYearService.getProgramYearById(programYearId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProgramYear> createProgramYear(
            @RequestBody ProgramYear programYear) {

        ProgramYear savedProgramYear =
                programYearService.saveProgramYear(programYear);

        return ResponseEntity.ok(savedProgramYear);
    }

    @PutMapping("/{programYearId}")
    public ResponseEntity<ProgramYear> updateProgramYear(
            @PathVariable Long programYearId,
            @RequestBody ProgramYear programYear) {

        return programYearService.getProgramYearById(programYearId)
                .map(existingProgramYear -> {

                    existingProgramYear.setProgramId(
                            programYear.getProgramId()
                    );

                    existingProgramYear.setYearName(
                            programYear.getYearName()
                    );

                    existingProgramYear.setYearNumber(
                            programYear.getYearNumber()
                    );

                    existingProgramYear.setStatus(
                            programYear.getStatus()
                    );

                    return ResponseEntity.ok(
                            programYearService.saveProgramYear(
                                    existingProgramYear
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{programYearId}")
    public ResponseEntity<Void> deleteProgramYear(
            @PathVariable Long programYearId) {

        if (programYearService
                .getProgramYearById(programYearId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        programYearService.deleteProgramYear(programYearId);

        return ResponseEntity.noContent().build();
    }
}