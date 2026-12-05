package com.classroom.management.service;

import com.classroom.management.entity.AcademicYear;

import java.util.List;
import java.util.Optional;

public interface AcademicYearService {

    List<AcademicYear> getAllAcademicYears();

    Optional<AcademicYear> getAcademicYearById(Long academicYearId);

    Optional<AcademicYear> getAcademicYearByName(String academicYear);

    AcademicYear saveAcademicYear(AcademicYear academicYear);

    void deleteAcademicYear(Long academicYearId);
}