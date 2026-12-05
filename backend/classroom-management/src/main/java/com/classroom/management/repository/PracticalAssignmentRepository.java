package com.classroom.management.repository;

import com.classroom.management.entity.PracticalAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PracticalAssignmentRepository
        extends JpaRepository<PracticalAssignment, Long> {

    List<PracticalAssignment> findByStaffId(Long staffId);

    List<PracticalAssignment> findByProgramYearId(Long programYearId);

    List<PracticalAssignment> findByCourseId(Long courseId);

    List<PracticalAssignment> findBySemesterId(Long semesterId);
}