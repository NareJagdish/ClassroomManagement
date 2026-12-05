package com.classroom.management.repository;

import com.classroom.management.entity.SessionRelease;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionReleaseRepository
        extends JpaRepository<SessionRelease, Long> {

    List<SessionRelease> findByClassSessionId(Long classSessionId);

    List<SessionRelease> findByPracticalSessionId(Long practicalSessionId);

    List<SessionRelease> findByReleasedBy(Long staffId);
}