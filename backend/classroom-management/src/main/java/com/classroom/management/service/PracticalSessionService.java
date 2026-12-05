package com.classroom.management.service;

import com.classroom.management.entity.PracticalSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PracticalSessionService {

    List<PracticalSession> getAllPracticalSessions();

    Optional<PracticalSession> getPracticalSessionById(
            Long practicalSessionId
    );

    List<PracticalSession> getByPracticalSchedule(
            Long practicalScheduleId
    );

    List<PracticalSession> getBySessionDate(
            LocalDate sessionDate
    );

    List<PracticalSession> getByLabAndDate(
            Long labId,
            LocalDate sessionDate
    );

    PracticalSession savePracticalSession(
            PracticalSession practicalSession
    );
    
    PracticalSession releasePracticalSession(Long practicalSessionId);

    void deletePracticalSession(Long practicalSessionId);
}