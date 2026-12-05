package com.classroom.management.service;

import com.classroom.management.entity.ProgramYear;
import com.classroom.management.repository.ProgramYearRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProgramYearServiceImpl implements ProgramYearService {

    private final ProgramYearRepository programYearRepository;

    public ProgramYearServiceImpl(ProgramYearRepository programYearRepository) {
        this.programYearRepository = programYearRepository;
    }

    @Override
    public List<ProgramYear> getAllProgramYears() {
        return programYearRepository.findAll();
    }

    @Override
    public Optional<ProgramYear> getProgramYearById(Long programYearId) {
        return programYearRepository.findById(programYearId);
    }

    @Override
    public List<ProgramYear> getProgramYearsByProgram(Long programId) {
        return programYearRepository.findByProgramId(programId);
    }

    @Override
    public Optional<ProgramYear> getProgramYearByProgramAndYear(
            Long programId,
            Integer yearNumber) {

        return programYearRepository.findByProgramIdAndYearNumber(
                programId,
                yearNumber
        );
    }

    @Override
    public ProgramYear saveProgramYear(ProgramYear programYear) {
        return programYearRepository.save(programYear);
    }

    @Override
    public void deleteProgramYear(Long programYearId) {
        programYearRepository.deleteById(programYearId);
    }
}