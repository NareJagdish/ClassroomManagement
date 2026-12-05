package com.classroom.management.service;

import com.classroom.management.entity.SessionRelease;
import com.classroom.management.repository.SessionReleaseRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SessionReleaseServiceImpl implements SessionReleaseService {

    private final SessionReleaseRepository sessionReleaseRepository;

    public SessionReleaseServiceImpl(SessionReleaseRepository sessionReleaseRepository) {
        this.sessionReleaseRepository = sessionReleaseRepository;
    }

    @Override
    public List<SessionRelease> getAllSessionReleases() {
        return sessionReleaseRepository.findAll();
    }

    @Override
    public Optional<SessionRelease> getSessionReleaseById(Long releaseId) {
        return sessionReleaseRepository.findById(releaseId);
    }

    @Override
    public List<SessionRelease> getSessionReleasesByStaff(Long releasedBy) {
        return sessionReleaseRepository.findByReleasedBy(releasedBy);
    }

    @Override
    public List<SessionRelease> getSessionReleasesByClassSession(Long classSessionId) {
        return sessionReleaseRepository.findByClassSessionId(classSessionId);
    }

    @Override
    public SessionRelease saveSessionRelease(SessionRelease sessionRelease) {
        return sessionReleaseRepository.save(sessionRelease);
    }

    @Override
    public void deleteSessionRelease(Long releaseId) {
        sessionReleaseRepository.deleteById(releaseId);
    }
}