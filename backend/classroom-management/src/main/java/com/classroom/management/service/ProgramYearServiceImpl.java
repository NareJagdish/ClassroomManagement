package com.classroom.management.service;

import com.classroom.management.entity.Program;
import com.classroom.management.entity.ProgramYear;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.ProgramRepository;
import com.classroom.management.repository.ProgramYearRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Service
public class ProgramYearServiceImpl implements ProgramYearService {

    private final ProgramYearRepository programYearRepository;
    private final ProgramRepository programRepository;

    public ProgramYearServiceImpl(
            ProgramYearRepository programYearRepository,
            ProgramRepository programRepository) {
        this.programYearRepository = programYearRepository;
        this.programRepository = programRepository;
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
        if (programYear == null
                || programYear.getProgramId() == null
                || programYear.getYearNumber() == null
                || programYear.getYearName() == null
                || programYear.getStatus() == null) {
            throw new BadRequestException(
                    "Stream, study year name, year number and status are required");
        }

        Program program = programRepository.findById(programYear.getProgramId())
                .orElseThrow(() ->
                        new BadRequestException("Stream not found"));
        Integer durationYears = program.getDurationYears();
        if (durationYears == null || durationYears < 1) {
            throw new BadRequestException(
                    "Stream duration must be configured before adding study years");
        }

        Integer yearNumber = programYear.getYearNumber();
        if (yearNumber < 1 || yearNumber > durationYears) {
            throw new BadRequestException(
                    "Study year number must be between 1 and the stream duration of "
                            + durationYears);
        }

        String yearName = programYear.getYearName().trim();
        if (yearName.isEmpty()) {
            throw new BadRequestException("Study year name is required");
        }
        Integer nameNumber = getStandardYearNumber(yearName);
        if (nameNumber != null && !nameNumber.equals(yearNumber)) {
            throw new BadRequestException(
                    yearName + " must use study year number " + nameNumber);
        }
        programYear.setYearName(yearName);

        Optional<ProgramYear> existing =
                programYearRepository.findByProgramIdAndYearNumber(
                        programYear.getProgramId(),
                        yearNumber);
        if (existing.isPresent()
                && !Objects.equals(
                        existing.get().getProgramYearId(),
                        programYear.getProgramYearId())) {
            throw new BadRequestException(
                    "Study year number " + yearNumber
                            + " already exists for this stream");
        }

        return programYearRepository.save(programYear);
    }

    private Integer getStandardYearNumber(String yearName) {
        String normalized = yearName.trim()
                .replaceAll("\\s+", " ")
                .toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "FY", "FIRST", "FIRST YEAR", "1ST YEAR" -> 1;
            case "SY", "SECOND", "SECOND YEAR", "2ND YEAR" -> 2;
            case "TY", "THIRD", "THIRD YEAR", "3RD YEAR" -> 3;
            default -> null;
        };
    }

    @Override
    public void deleteProgramYear(Long programYearId) {
        programYearRepository.deleteById(programYearId);
    }
}