package com.classroom.management.service;

import com.classroom.management.entity.ProgramYear;

import java.util.List;
import java.util.Optional;

public interface ProgramYearService {

    List<ProgramYear> getAllProgramYears();

    Optional<ProgramYear> getProgramYearById(Long programYearId);

    List<ProgramYear> getProgramYearsByProgram(Long programId);

    Optional<ProgramYear> getProgramYearByProgramAndYear(
            Long programId,
            Integer yearNumber
    );

    ProgramYear saveProgramYear(ProgramYear programYear);

    void deleteProgramYear(Long programYearId);
}