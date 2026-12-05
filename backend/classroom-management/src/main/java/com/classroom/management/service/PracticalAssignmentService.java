package com.classroom.management.service;

import com.classroom.management.entity.PracticalAssignment;

import java.util.List;
import java.util.Optional;

public interface PracticalAssignmentService {

    List<PracticalAssignment> getAllPracticalAssignments();

    Optional<PracticalAssignment> getPracticalAssignmentById(
            Long practicalAssignmentId
    );

    List<PracticalAssignment> getByStaff(Long staffId);

    List<PracticalAssignment> getByProgramYear(Long programYearId);

    List<PracticalAssignment> getByCourse(Long courseId);

    List<PracticalAssignment> getBySemester(Long semesterId);

    PracticalAssignment savePracticalAssignment(
            PracticalAssignment practicalAssignment
    );

    void deletePracticalAssignment(Long practicalAssignmentId);
}