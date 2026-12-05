package com.classroom.management.repository;

import com.classroom.management.entity.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SemesterRepository extends JpaRepository<Semester, Long> {

    List<Semester> findByAcademicYearId(Long academicYearId);

    Optional<Semester> findByAcademicYearIdAndSemesterNo(
            Long academicYearId,
            Integer semesterNo
    );

    boolean existsByAcademicYearIdAndSemesterNo(
            Long academicYearId,
            Integer semesterNo
    );
}