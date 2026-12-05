package com.classroom.management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.PracticalSession;

public interface ClassSessionService {

    List<ClassSession> getAllClassSessions();

    Optional<ClassSession> getClassSessionById(Long sessionId);

    List<ClassSession> getClassSessionsBySchedule(Long scheduleId);

    List<ClassSession> getClassSessionsByDate(LocalDate sessionDate);

    List<ClassSession> getClassSessionsByClassroomAndDate(
            Long classroomId,
            LocalDate sessionDate
    );

    ClassSession saveClassSession(ClassSession classSession);
    
    ClassSession releaseClassSession(Long sessionId);

    void deleteClassSession(Long sessionId);
}