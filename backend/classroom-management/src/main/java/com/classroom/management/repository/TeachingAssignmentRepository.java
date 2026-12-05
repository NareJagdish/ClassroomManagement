package com.classroom.management.repository;

import com.classroom.management.entity.TeachingAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeachingAssignmentRepository
        extends JpaRepository<TeachingAssignment, Long> {

    List<TeachingAssignment> findByStaffId(Long staffId);

    List<TeachingAssignment> findBySemesterId(Long semesterId);

    Optional<TeachingAssignment> findByStaffIdAndProgramYearIdAndCourseIdAndSemesterId(
            Long staffId,
            Long programYearId,
            Long courseId,
            Long semesterId
    );

    boolean existsByStaffIdAndProgramYearIdAndCourseIdAndSemesterId(
            Long staffId,
            Long programYearId,
            Long courseId,
            Long semesterId
    );
}