package com.classroom.management.service;

import com.classroom.management.entity.Semester;

import java.util.List;
import java.util.Optional;

public interface SemesterService {

    List<Semester> getAllSemesters();

    Optional<Semester> getSemesterById(Long semesterId);

    List<Semester> getSemestersByAcademicYear(Long academicYearId);

    Optional<Semester> getSemesterByAcademicYearAndNumber(
            Long academicYearId,
            Integer semesterNo
    );

    Semester saveSemester(Semester semester);

    void deleteSemester(Long semesterId);
}