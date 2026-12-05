package com.classroom.management.repository;

import com.classroom.management.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgramRepository extends JpaRepository<Program, Long> {

    Optional<Program> findByProgramCode(String programCode);

    List<Program> findByDepartmentId(Long departmentId);

    boolean existsByProgramCode(String programCode);
}