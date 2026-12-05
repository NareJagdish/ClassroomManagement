package com.classroom.management.service;

import com.classroom.management.entity.Program;
import com.classroom.management.repository.ProgramRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProgramServiceImpl implements ProgramService {

    private final ProgramRepository programRepository;

    public ProgramServiceImpl(ProgramRepository programRepository) {
        this.programRepository = programRepository;
    }

    @Override
    public List<Program> getAllPrograms() {
        return programRepository.findAll();
    }

    @Override
    public Optional<Program> getProgramById(Long programId) {
        return programRepository.findById(programId);
    }

    @Override
    public Optional<Program> getProgramByCode(String programCode) {
        return programRepository.findByProgramCode(programCode);
    }

    @Override
    public List<Program> getProgramsByDepartment(Long departmentId) {
        return programRepository.findByDepartmentId(departmentId);
    }

    @Override
    public Program saveProgram(Program program) {
        return programRepository.save(program);
    }

    @Override
    public void deleteProgram(Long programId) {
        programRepository.deleteById(programId);
    }
}