package com.classroom.management.service;

import com.classroom.management.entity.SessionRelease;

import java.util.List;
import java.util.Optional;

public interface SessionReleaseService {

    List<SessionRelease> getAllSessionReleases();

    Optional<SessionRelease> getSessionReleaseById(Long releaseId);

    List<SessionRelease> getSessionReleasesByStaff(Long releasedBy);

    List<SessionRelease> getSessionReleasesByClassSession(Long classSessionId);

    SessionRelease saveSessionRelease(SessionRelease sessionRelease);

    void deleteSessionRelease(Long releaseId);
}