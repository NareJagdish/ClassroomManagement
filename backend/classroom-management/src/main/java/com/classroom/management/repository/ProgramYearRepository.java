package com.classroom.management.repository;

import com.classroom.management.entity.ProgramYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgramYearRepository extends JpaRepository<ProgramYear, Long> {

    List<ProgramYear> findByProgramId(Long programId);

    Optional<ProgramYear> findByProgramIdAndYearNumber(
            Long programId,
            Integer yearNumber
    );

    boolean existsByProgramIdAndYearNumber(
            Long programId,
            Integer yearNumber
    );
}