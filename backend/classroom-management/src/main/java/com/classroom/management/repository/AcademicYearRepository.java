package com.classroom.management.repository;

import com.classroom.management.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, Long> {

    Optional<AcademicYear> findByAcademicYear(String academicYear);

    boolean existsByAcademicYear(String academicYear);
}