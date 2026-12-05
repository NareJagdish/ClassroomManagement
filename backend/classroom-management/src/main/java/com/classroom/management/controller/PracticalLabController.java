package com.classroom.management.controller;

import com.classroom.management.entity.PracticalLab;
import com.classroom.management.service.PracticalLabService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/practical-labs")
public class PracticalLabController {

    private final PracticalLabService practicalLabService;

    public PracticalLabController(PracticalLabService practicalLabService) {
        this.practicalLabService = practicalLabService;
    }

    @GetMapping
    public ResponseEntity<List<PracticalLab>> getAllPracticalLabs() {
        return ResponseEntity.ok(
                practicalLabService.getAllPracticalLabs()
        );
    }

    @GetMapping("/{labId}")
    public ResponseEntity<PracticalLab> getPracticalLabById(
            @PathVariable Long labId) {

        return practicalLabService
                .getPracticalLabById(labId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PracticalLab> createPracticalLab(
            @RequestBody PracticalLab practicalLab) {

        PracticalLab savedPracticalLab =
                practicalLabService.savePracticalLab(practicalLab);

        return ResponseEntity.ok(savedPracticalLab);
    }

    @PutMapping("/{labId}")
    public ResponseEntity<PracticalLab> updatePracticalLab(
            @PathVariable Long labId,
            @RequestBody PracticalLab practicalLab) {

        return practicalLabService
                .getPracticalLabById(labId)
                .map(existingLab -> {

                    existingLab.setLabCode(
                            practicalLab.getLabCode()
                    );

                    existingLab.setLabName(
                            practicalLab.getLabName()
                    );

                    existingLab.setBuildingName(
                            practicalLab.getBuildingName()
                    );

                    existingLab.setFloorNo(
                            practicalLab.getFloorNo()
                    );

                    existingLab.setCapacity(
                            practicalLab.getCapacity()
                    );

                    existingLab.setStatus(
                            practicalLab.getStatus()
                    );

                    return ResponseEntity.ok(
                            practicalLabService.savePracticalLab(
                                    existingLab
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{labId}")
    public ResponseEntity<Void> deletePracticalLab(
            @PathVariable Long labId) {

        if (practicalLabService
                .getPracticalLabById(labId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        practicalLabService.deletePracticalLab(labId);

        return ResponseEntity.noContent().build();
    }
}