package com.classroom.management.controller;

import com.classroom.management.entity.Program;
import com.classroom.management.service.ProgramService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programs")
public class ProgramController {

    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @GetMapping
    public ResponseEntity<List<Program>> getAllPrograms() {
        return ResponseEntity.ok(programService.getAllPrograms());
    }

    @GetMapping("/{programId}")
    public ResponseEntity<Program> getProgramById(
            @PathVariable Long programId) {

        return programService.getProgramById(programId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Program> createProgram(
            @RequestBody Program program) {

        Program savedProgram = programService.saveProgram(program);

        return ResponseEntity.ok(savedProgram);
    }

    @PutMapping("/{programId}")
    public ResponseEntity<Program> updateProgram(
            @PathVariable Long programId,
            @RequestBody Program program) {

        return programService.getProgramById(programId)
                .map(existingProgram -> {

                    existingProgram.setDepartmentId(
                            program.getDepartmentId()
                    );

                    existingProgram.setProgramName(
                            program.getProgramName()
                    );

                    existingProgram.setProgramCode(
                            program.getProgramCode()
                    );

                    existingProgram.setDurationYears(
                            program.getDurationYears()
                    );

                    existingProgram.setStatus(
                            program.getStatus()
                    );

                    return ResponseEntity.ok(
                            programService.saveProgram(existingProgram)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{programId}")
    public ResponseEntity<Void> deleteProgram(
            @PathVariable Long programId) {

        if (programService.getProgramById(programId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        programService.deleteProgram(programId);

        return ResponseEntity.noContent().build();
    }
}