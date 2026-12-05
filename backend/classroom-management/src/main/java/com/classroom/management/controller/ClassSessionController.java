package com.classroom.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.service.ClassSessionService;

@RestController
@RequestMapping("/api/class-sessions")
public class ClassSessionController {

    private final ClassSessionService classSessionService;

    public ClassSessionController(ClassSessionService classSessionService) {
        this.classSessionService = classSessionService;
    }

    @GetMapping
    public ResponseEntity<List<ClassSession>> getAllClassSessions() {
        return ResponseEntity.ok(
                classSessionService.getAllClassSessions()
        );
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ClassSession> getClassSessionById(
            @PathVariable Long sessionId) {

        return classSessionService
                .getClassSessionById(sessionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ClassSession> createClassSession(
            @RequestBody ClassSession classSession) {

        ClassSession savedSession =
                classSessionService.saveClassSession(classSession);

        return ResponseEntity.ok(savedSession);
    }

    @PutMapping("/{sessionId}")
    public ResponseEntity<ClassSession> updateClassSession(
            @PathVariable Long sessionId,
            @RequestBody ClassSession classSession) {

        return classSessionService
                .getClassSessionById(sessionId)
                .map(existingSession -> {

                    existingSession.setScheduleId(
                            classSession.getScheduleId()
                    );

                    existingSession.setSessionDate(
                            classSession.getSessionDate()
                    );

                    existingSession.setStartTime(
                            classSession.getStartTime()
                    );

                    existingSession.setEndTime(
                            classSession.getEndTime()
                    );

                    existingSession.setClassroomId(
                            classSession.getClassroomId()
                    );

                    existingSession.setStatus(
                            classSession.getStatus()
                    );

                    return ResponseEntity.ok(
                            classSessionService.saveClassSession(
                                    existingSession
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> deleteClassSession(
            @PathVariable Long sessionId) {

        if (classSessionService
                .getClassSessionById(sessionId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        classSessionService.deleteClassSession(sessionId);

        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{sessionId}/release")
    public ResponseEntity<ClassSession> releaseClassSession(
            @PathVariable Long sessionId) {

        ClassSession releasedSession =
                classSessionService.releaseClassSession(sessionId);

        return ResponseEntity.ok(releasedSession);
    }
}