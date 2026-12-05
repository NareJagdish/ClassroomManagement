package com.classroom.management.service;

import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.repository.PracticalAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PracticalAssignmentServiceImpl
        implements PracticalAssignmentService {

    private final PracticalAssignmentRepository
            practicalAssignmentRepository;

    public PracticalAssignmentServiceImpl(
            PracticalAssignmentRepository practicalAssignmentRepository) {

        this.practicalAssignmentRepository =
                practicalAssignmentRepository;
    }

    @Override
    public List<PracticalAssignment> getAllPracticalAssignments() {
        return practicalAssignmentRepository.findAll();
    }

    @Override
    public Optional<PracticalAssignment> getPracticalAssignmentById(
            Long practicalAssignmentId) {

        return practicalAssignmentRepository
                .findById(practicalAssignmentId);
    }

    @Override
    public List<PracticalAssignment> getByStaff(Long staffId) {
        return practicalAssignmentRepository.findByStaffId(staffId);
    }

    @Override
    public List<PracticalAssignment> getByProgramYear(
            Long programYearId) {

        return practicalAssignmentRepository
                .findByProgramYearId(programYearId);
    }

    @Override
    public List<PracticalAssignment> getByCourse(Long courseId) {
        return practicalAssignmentRepository.findByCourseId(courseId);
    }

    @Override
    public List<PracticalAssignment> getBySemester(Long semesterId) {
        return practicalAssignmentRepository.findBySemesterId(semesterId);
    }

    @Override
    public PracticalAssignment savePracticalAssignment(
            PracticalAssignment practicalAssignment) {

        return practicalAssignmentRepository.save(
                practicalAssignment
        );
    }

    @Override
    public void deletePracticalAssignment(
            Long practicalAssignmentId) {

        practicalAssignmentRepository.deleteById(
                practicalAssignmentId
        );
    }
}