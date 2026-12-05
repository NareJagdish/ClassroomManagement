package com.classroom.management.service;

import com.classroom.management.entity.Program;

import java.util.List;
import java.util.Optional;

public interface ProgramService {

    List<Program> getAllPrograms();

    Optional<Program> getProgramById(Long programId);

    Optional<Program> getProgramByCode(String programCode);

    List<Program> getProgramsByDepartment(Long departmentId);

    Program saveProgram(Program program);

    void deleteProgram(Long programId);
}