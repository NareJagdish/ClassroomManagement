package com.classroom.management.service;

import com.classroom.management.entity.AcademicYear;
import com.classroom.management.repository.AcademicYearRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AcademicYearServiceImpl implements AcademicYearService {

    private final AcademicYearRepository academicYearRepository;

    public AcademicYearServiceImpl(AcademicYearRepository academicYearRepository) {
        this.academicYearRepository = academicYearRepository;
    }

    @Override
    public List<AcademicYear> getAllAcademicYears() {
        return academicYearRepository.findAll();
    }

    @Override
    public Optional<AcademicYear> getAcademicYearById(Long academicYearId) {
        return academicYearRepository.findById(academicYearId);
    }

    @Override
    public Optional<AcademicYear> getAcademicYearByName(String academicYear) {
        return academicYearRepository.findByAcademicYear(academicYear);
    }

    @Override
    public AcademicYear saveAcademicYear(AcademicYear academicYear) {
        return academicYearRepository.save(academicYear);
    }

    @Override
    public void deleteAcademicYear(Long academicYearId) {
        academicYearRepository.deleteById(academicYearId);
    }
}