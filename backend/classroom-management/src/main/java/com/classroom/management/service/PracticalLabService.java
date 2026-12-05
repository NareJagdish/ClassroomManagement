package com.classroom.management.service;

import com.classroom.management.entity.PracticalLab;

import java.util.List;
import java.util.Optional;

public interface PracticalLabService {

    List<PracticalLab> getAllPracticalLabs();

    Optional<PracticalLab> getPracticalLabById(Long labId);

    Optional<PracticalLab> getPracticalLabByLabCode(String labCode);

    PracticalLab savePracticalLab(PracticalLab practicalLab);

    void deletePracticalLab(Long labId);
}