package com.classroom.management.controller;

import com.classroom.management.entity.PracticalSession;
import com.classroom.management.service.PracticalSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/practical-sessions")
public class PracticalSessionController {

    private final PracticalSessionService practicalSessionService;

    public PracticalSessionController(
            PracticalSessionService practicalSessionService) {

        this.practicalSessionService =
                practicalSessionService;
    }

    @GetMapping
    public ResponseEntity<List<PracticalSession>>
    getAllPracticalSessions() {

        return ResponseEntity.ok(
                practicalSessionService
                        .getAllPracticalSessions()
        );
    }

    @GetMapping("/{practicalSessionId}")
    public ResponseEntity<PracticalSession>
    getPracticalSessionById(
            @PathVariable Long practicalSessionId) {

        return practicalSessionService
                .getPracticalSessionById(practicalSessionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/schedule/{practicalScheduleId}")
    public ResponseEntity<List<PracticalSession>>
    getByPracticalSchedule(
            @PathVariable Long practicalScheduleId) {

        return ResponseEntity.ok(
                practicalSessionService
                        .getByPracticalSchedule(
                                practicalScheduleId
                        )
        );
    }

    @GetMapping("/date/{sessionDate}")
    public ResponseEntity<List<PracticalSession>>
    getBySessionDate(
            @PathVariable LocalDate sessionDate) {

        return ResponseEntity.ok(
                practicalSessionService
                        .getBySessionDate(sessionDate)
        );
    }

    @GetMapping("/lab/{labId}/date/{sessionDate}")
    public ResponseEntity<List<PracticalSession>>
    getByLabAndDate(
            @PathVariable Long labId,
            @PathVariable LocalDate sessionDate) {

        return ResponseEntity.ok(
                practicalSessionService
                        .getByLabAndDate(
                                labId,
                                sessionDate
                        )
        );
    }

    @PostMapping
    public ResponseEntity<PracticalSession>
    createPracticalSession(
            @RequestBody PracticalSession practicalSession) {

        return ResponseEntity.ok(
                practicalSessionService
                        .savePracticalSession(
                                practicalSession
                        )
        );
    }

    @PutMapping("/{practicalSessionId}")
    public ResponseEntity<PracticalSession>
    updatePracticalSession(
            @PathVariable Long practicalSessionId,
            @RequestBody PracticalSession practicalSession) {

        return practicalSessionService
                .getPracticalSessionById(practicalSessionId)
                .map(existingSession -> {

                    existingSession.setPracticalScheduleId(
                            practicalSession
                                    .getPracticalScheduleId()
                    );

                    existingSession.setSessionDate(
                            practicalSession.getSessionDate()
                    );

                    existingSession.setStartTime(
                            practicalSession.getStartTime()
                    );

                    existingSession.setEndTime(
                            practicalSession.getEndTime()
                    );

                    existingSession.setLabId(
                            practicalSession.getLabId()
                    );

                    existingSession.setStatus(
                            practicalSession.getStatus()
                    );

                    return ResponseEntity.ok(
                            practicalSessionService
                                    .savePracticalSession(
                                            existingSession
                                    )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{practicalSessionId}")
    public ResponseEntity<Void> deletePracticalSession(
            @PathVariable Long practicalSessionId) {

        if (practicalSessionService
                .getPracticalSessionById(
                        practicalSessionId
                )
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        practicalSessionService.deletePracticalSession(
                practicalSessionId
        );

        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{practicalSessionId}/release")
    public ResponseEntity<PracticalSession> releasePracticalSession(
            @PathVariable Long practicalSessionId) {

        PracticalSession releasedSession =
                practicalSessionService.releasePracticalSession(
                        practicalSessionId
                );

        return ResponseEntity.ok(releasedSession);
    }
}