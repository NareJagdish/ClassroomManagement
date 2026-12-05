package com.classroom.management.service;

import com.classroom.management.entity.TeachingAssignment;

import java.util.List;
import java.util.Optional;

public interface TeachingAssignmentService {

    List<TeachingAssignment> getAllTeachingAssignments();

    Optional<TeachingAssignment> getTeachingAssignmentById(Long assignmentId);

    List<TeachingAssignment> getTeachingAssignmentsByStaff(Long staffId);

    List<TeachingAssignment> getTeachingAssignmentsBySemester(Long semesterId);

    Optional<TeachingAssignment> getTeachingAssignment(
            Long staffId,
            Long programYearId,
            Long courseId,
            Long semesterId
    );

    TeachingAssignment saveTeachingAssignment(
            TeachingAssignment teachingAssignment
    );

    void deleteTeachingAssignment(Long assignmentId);
}