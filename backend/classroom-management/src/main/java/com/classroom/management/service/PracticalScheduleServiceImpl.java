package com.classroom.management.service;

import com.classroom.management.entity.PracticalAssignment;
import com.classroom.management.entity.PracticalSchedule;
import com.classroom.management.entity.PracticalSession;
import com.classroom.management.entity.Semester;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.PracticalAssignmentRepository;
import com.classroom.management.repository.PracticalScheduleRepository;
import com.classroom.management.repository.PracticalSessionRepository;
import com.classroom.management.repository.SemesterRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

@Service
public class PracticalScheduleServiceImpl
        implements PracticalScheduleService {

    private final PracticalScheduleRepository
            practicalScheduleRepository;
    private final PracticalAssignmentRepository
            practicalAssignmentRepository;
    private final SemesterRepository semesterRepository;
    private final PracticalSessionRepository practicalSessionRepository;
    private final PracticalSessionService practicalSessionService;

    public PracticalScheduleServiceImpl(
            PracticalScheduleRepository practicalScheduleRepository,
            PracticalAssignmentRepository practicalAssignmentRepository,
            SemesterRepository semesterRepository,
            PracticalSessionRepository practicalSessionRepository,
            PracticalSessionService practicalSessionService) {

        this.practicalScheduleRepository =
                practicalScheduleRepository;
        this.practicalAssignmentRepository =
                practicalAssignmentRepository;
        this.semesterRepository = semesterRepository;
        this.practicalSessionRepository = practicalSessionRepository;
        this.practicalSessionService = practicalSessionService;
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
    @Transactional
    public List<PracticalSession> generateSessions(
            Long practicalScheduleId) {

        PracticalSchedule schedule = practicalScheduleRepository
                .findById(practicalScheduleId)
                .orElseThrow(() ->
                        new BadRequestException("Practical schedule not found"));

        if (schedule.getDayOfWeek() == null
                || schedule.getDayOfWeek() < 1
                || schedule.getDayOfWeek() > 7) {
            throw new BadRequestException(
                    "Practical schedule day must be between 1 and 7");
        }

        if (schedule.getStartTime() == null
                || schedule.getEndTime() == null
                || !schedule.getEndTime().isAfter(schedule.getStartTime())
                || schedule.getLabId() == null) {
            throw new BadRequestException(
                    "Practical schedule requires a valid time range and lab");
        }

        PracticalAssignment assignment =
                practicalAssignmentRepository.findById(
                        schedule.getPracticalAssignmentId())
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Practical assignment not found"));
        Semester semester = semesterRepository.findById(assignment.getSemesterId())
                .orElseThrow(() ->
                        new BadRequestException("Semester not found"));

        if (semester.getStartDate() == null
                || semester.getEndDate() == null
                || semester.getStartDate().isAfter(semester.getEndDate())) {
            throw new BadRequestException(
                    "Semester date range is invalid");
        }

        List<PracticalSession> generatedSessions = new ArrayList<>();
        for (LocalDate date = semester.getStartDate();
                !date.isAfter(semester.getEndDate());
                date = date.plusDays(1)) {

            if (date.getDayOfWeek().getValue() != schedule.getDayOfWeek()
                    || practicalSessionRepository
                            .existsByPracticalScheduleIdAndSessionDate(
                                    practicalScheduleId, date)) {
                continue;
            }

            PracticalSession session = PracticalSession.builder()
                    .practicalScheduleId(practicalScheduleId)
                    .sessionDate(date)
                    .startTime(schedule.getStartTime())
                    .endTime(schedule.getEndTime())
                    .labId(schedule.getLabId())
                    .status(PracticalSession.Status.SCHEDULED)
                    .build();
            generatedSessions.add(
                    practicalSessionService.savePracticalSession(session));
        }

        return generatedSessions;
    }

    @Override
    public void deletePracticalSchedule(
            Long practicalScheduleId) {

        practicalScheduleRepository.deleteById(
                practicalScheduleId
        );
    }
}