package com.classroom.management.service;

import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.repository.PracticalScheduleRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PracticalScheduleServiceImpl
        implements PracticalScheduleService {

    private final PracticalScheduleRepository
            practicalScheduleRepository;

    public PracticalScheduleServiceImpl(
            PracticalScheduleRepository practicalScheduleRepository) {

        this.practicalScheduleRepository =
                practicalScheduleRepository;
    }

    @Override
    public List<PracticalSchedule> getAllPracticalSchedules() {
        return practicalScheduleRepository.findAll();
    }

    @Override
    public Optional<PracticalSchedule> getPracticalScheduleById(
            Long practicalScheduleId) {

        return practicalScheduleRepository
                .findById(practicalScheduleId);
    }

    @Override
    public List<PracticalSchedule> getByPracticalAssignment(
            Long practicalAssignmentId) {

        return practicalScheduleRepository
                .findByPracticalAssignmentId(
                        practicalAssignmentId
                );
    }

    @Override
    public List<PracticalSchedule> getByLab(Long labId) {
        return practicalScheduleRepository.findByLabId(labId);
    }

    @Override
    public List<PracticalSchedule> getByDayOfWeek(
            Integer dayOfWeek) {

        return practicalScheduleRepository
                .findByDayOfWeek(dayOfWeek);
    }

    @Override
    public PracticalSchedule savePracticalSchedule(
            PracticalSchedule practicalSchedule) {

        return practicalScheduleRepository.save(
                practicalSchedule
        );
    }

    @Override
    public void deletePracticalSchedule(
            Long practicalScheduleId) {

        practicalScheduleRepository.deleteById(
                practicalScheduleId
        );
    }
}