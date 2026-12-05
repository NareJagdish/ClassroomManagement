package com.classroom.management.controller;

import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.service.PracticalScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/practical-schedules")
public class PracticalScheduleController {

    private final PracticalScheduleService practicalScheduleService;

    public PracticalScheduleController(
            PracticalScheduleService practicalScheduleService) {

        this.practicalScheduleService =
                practicalScheduleService;
    }

    @GetMapping
    public ResponseEntity<List<PracticalSchedule>>
    getAllPracticalSchedules() {

        return ResponseEntity.ok(
                practicalScheduleService
                        .getAllPracticalSchedules()
        );
    }

    @GetMapping("/{practicalScheduleId}")
    public ResponseEntity<PracticalSchedule>
    getPracticalScheduleById(
            @PathVariable Long practicalScheduleId) {

        return practicalScheduleService
                .getPracticalScheduleById(practicalScheduleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/assignment/{practicalAssignmentId}")
    public ResponseEntity<List<PracticalSchedule>>
    getByPracticalAssignment(
            @PathVariable Long practicalAssignmentId) {

        return ResponseEntity.ok(
                practicalScheduleService
                        .getByPracticalAssignment(
                                practicalAssignmentId
                        )
        );
    }

    @GetMapping("/lab/{labId}")
    public ResponseEntity<List<PracticalSchedule>>
    getByLab(@PathVariable Long labId) {

        return ResponseEntity.ok(
                practicalScheduleService.getByLab(labId)
        );
    }

    @GetMapping("/day/{dayOfWeek}")
    public ResponseEntity<List<PracticalSchedule>>
    getByDayOfWeek(@PathVariable Integer dayOfWeek) {

        return ResponseEntity.ok(
                practicalScheduleService
                        .getByDayOfWeek(dayOfWeek)
        );
    }

    @PostMapping
    public ResponseEntity<PracticalSchedule>
    createPracticalSchedule(
            @RequestBody PracticalSchedule practicalSchedule) {

        return ResponseEntity.ok(
                practicalScheduleService
                        .savePracticalSchedule(
                                practicalSchedule
                        )
        );
    }

    @PostMapping("/{practicalScheduleId}/generate-sessions")
    public ResponseEntity<List<PracticalSession>> generateSessions(
            @PathVariable Long practicalScheduleId) {

        return ResponseEntity.ok(
                practicalScheduleService.generateSessions(
                        practicalScheduleId));
    }

    @PutMapping("/{practicalScheduleId}")
    public ResponseEntity<PracticalSchedule>
    updatePracticalSchedule(
            @PathVariable Long practicalScheduleId,
            @RequestBody PracticalSchedule practicalSchedule) {

        return practicalScheduleService
                .getPracticalScheduleById(practicalScheduleId)
                .map(existingSchedule -> {

                    existingSchedule.setPracticalAssignmentId(
                            practicalSchedule
                                    .getPracticalAssignmentId()
                    );

                    existingSchedule.setDayOfWeek(
                            practicalSchedule.getDayOfWeek()
                    );

                    existingSchedule.setStartTime(
                            practicalSchedule.getStartTime()
                    );

                    existingSchedule.setEndTime(
                            practicalSchedule.getEndTime()
                    );

                    existingSchedule.setLabId(
                            practicalSchedule.getLabId()
                    );

                    return ResponseEntity.ok(
                            practicalScheduleService
                                    .savePracticalSchedule(
                                            existingSchedule
                                    )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{practicalScheduleId}")
    public ResponseEntity<Void> deletePracticalSchedule(
            @PathVariable Long practicalScheduleId) {

        if (practicalScheduleService
                .getPracticalScheduleById(
                        practicalScheduleId
                )
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        practicalScheduleService.deletePracticalSchedule(
                practicalScheduleId
        );

        return ResponseEntity.noContent().build();
    }
}