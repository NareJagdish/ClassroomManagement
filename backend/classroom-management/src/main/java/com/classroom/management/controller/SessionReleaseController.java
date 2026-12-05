package com.classroom.management.controller;

import com.classroom.management.entity.SessionRelease;
import com.classroom.management.service.SessionReleaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/session-releases")
public class SessionReleaseController {

    private final SessionReleaseService sessionReleaseService;

    public SessionReleaseController(
            SessionReleaseService sessionReleaseService) {
        this.sessionReleaseService = sessionReleaseService;
    }

    @GetMapping
    public ResponseEntity<List<SessionRelease>> getAllSessionReleases() {
        return ResponseEntity.ok(
                sessionReleaseService.getAllSessionReleases()
        );
    }

    @GetMapping("/{releaseId}")
    public ResponseEntity<SessionRelease> getSessionReleaseById(
            @PathVariable Long releaseId) {

        return sessionReleaseService
                .getSessionReleaseById(releaseId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<SessionRelease> createSessionRelease(
            @RequestBody SessionRelease sessionRelease) {

        SessionRelease savedRelease =
                sessionReleaseService.saveSessionRelease(sessionRelease);

        return ResponseEntity.ok(savedRelease);
    }

    @PutMapping("/{releaseId}")
    public ResponseEntity<SessionRelease> updateSessionRelease(
            @PathVariable Long releaseId,
            @RequestBody SessionRelease sessionRelease) {

        return sessionReleaseService
                .getSessionReleaseById(releaseId)
                .map(existingRelease -> {

                    existingRelease.setClassSessionId(
                            sessionRelease.getClassSessionId()
                    );

                    existingRelease.setPracticalSessionId(
                            sessionRelease.getPracticalSessionId()
                    );

                    existingRelease.setReleasedBy(
                            sessionRelease.getReleasedBy()
                    );

                    existingRelease.setReason(
                            sessionRelease.getReason()
                    );

                    existingRelease.setRemarks(
                            sessionRelease.getRemarks()
                    );

                    return ResponseEntity.ok(
                            sessionReleaseService.saveSessionRelease(
                                    existingRelease
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{releaseId}")
    public ResponseEntity<Void> deleteSessionRelease(
            @PathVariable Long releaseId) {

        if (sessionReleaseService
                .getSessionReleaseById(releaseId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        sessionReleaseService.deleteSessionRelease(releaseId);

        return ResponseEntity.noContent().build();
    }
}