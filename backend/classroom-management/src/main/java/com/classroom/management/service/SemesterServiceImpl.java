package com.classroom.management.service;

import com.classroom.management.entity.Semester;
import com.classroom.management.repository.SemesterRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SemesterServiceImpl implements SemesterService {

    private final SemesterRepository semesterRepository;

    public SemesterServiceImpl(SemesterRepository semesterRepository) {
        this.semesterRepository = semesterRepository;
    }

    @Override
    public List<Semester> getAllSemesters() {
        return semesterRepository.findAll();
    }

    @Override
    public Optional<Semester> getSemesterById(Long semesterId) {
        return semesterRepository.findById(semesterId);
    }

    @Override
    public List<Semester> getSemestersByAcademicYear(Long academicYearId) {
        return semesterRepository.findByAcademicYearId(academicYearId);
    }

    @Override
    public Optional<Semester> getSemesterByAcademicYearAndNumber(
            Long academicYearId,
            Integer semesterNo) {

        return semesterRepository.findByAcademicYearIdAndSemesterNo(
                academicYearId,
                semesterNo
        );
    }

    @Override
    public Semester saveSemester(Semester semester) {
        return semesterRepository.save(semester);
    }

    @Override
    public void deleteSemester(Long semesterId) {
        semesterRepository.deleteById(semesterId);
    }
}