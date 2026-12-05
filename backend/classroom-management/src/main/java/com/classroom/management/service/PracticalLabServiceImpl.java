package com.classroom.management.service;

import com.classroom.management.entity.PracticalLab;
import com.classroom.management.repository.PracticalLabRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PracticalLabServiceImpl implements PracticalLabService {

    private final PracticalLabRepository practicalLabRepository;

    public PracticalLabServiceImpl(PracticalLabRepository practicalLabRepository) {
        this.practicalLabRepository = practicalLabRepository;
    }

    @Override
    public List<PracticalLab> getAllPracticalLabs() {
        return practicalLabRepository.findAll();
    }

    @Override
    public Optional<PracticalLab> getPracticalLabById(Long labId) {
        return practicalLabRepository.findById(labId);
    }

    @Override
    public Optional<PracticalLab> getPracticalLabByLabCode(String labCode) {
        return practicalLabRepository.findByLabCode(labCode);
    }

    @Override
    public PracticalLab savePracticalLab(PracticalLab practicalLab) {
        return practicalLabRepository.save(practicalLab);
    }

    @Override
    public void deletePracticalLab(Long labId) {
        practicalLabRepository.deleteById(labId);
    }
}