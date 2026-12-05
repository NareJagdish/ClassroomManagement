package com.classroom.management.service;

import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.repository.TeachingAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TeachingAssignmentServiceImpl implements TeachingAssignmentService {

    private final TeachingAssignmentRepository teachingAssignmentRepository;

    public TeachingAssignmentServiceImpl(
            TeachingAssignmentRepository teachingAssignmentRepository) {
        this.teachingAssignmentRepository = teachingAssignmentRepository;
    }

    @Override
    public List<TeachingAssignment> getAllTeachingAssignments() {
        return teachingAssignmentRepository.findAll();
    }

    @Override
    public Optional<TeachingAssignment> getTeachingAssignmentById(
            Long assignmentId) {

        return teachingAssignmentRepository.findById(assignmentId);
    }

    @Override
    public List<TeachingAssignment> getTeachingAssignmentsByStaff(
            Long staffId) {

        return teachingAssignmentRepository.findByStaffId(staffId);
    }

    @Override
    public List<TeachingAssignment> getTeachingAssignmentsBySemester(
            Long semesterId) {

        return teachingAssignmentRepository.findBySemesterId(semesterId);
    }

    @Override
    public Optional<TeachingAssignment> getTeachingAssignment(
            Long staffId,
            Long programYearId,
            Long courseId,
            Long semesterId) {

        return teachingAssignmentRepository
                .findByStaffIdAndProgramYearIdAndCourseIdAndSemesterId(
                        staffId,
                        programYearId,
                        courseId,
                        semesterId
                );
    }

    @Override
    public TeachingAssignment saveTeachingAssignment(
            TeachingAssignment teachingAssignment) {

        return teachingAssignmentRepository.save(teachingAssignment);
    }

    @Override
    public void deleteTeachingAssignment(Long assignmentId) {
        teachingAssignmentRepository.deleteById(assignmentId);
    }
}