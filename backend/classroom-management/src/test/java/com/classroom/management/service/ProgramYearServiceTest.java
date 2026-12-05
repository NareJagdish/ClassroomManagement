package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.entity.Program;
import com.classroom.management.entity.ProgramYear;
import com.classroom.management.exception.BadRequestException;
import com.classroom.management.repository.ProgramRepository;
import com.classroom.management.repository.ProgramYearRepository;

class ProgramYearServiceTest {

    @Test
    void createsSecondStudyYearForExistingStream() {
        ProgramYearRepository programYears =
                mock(ProgramYearRepository.class);
        ProgramRepository programs = mock(ProgramRepository.class);
        Program stream = Program.builder()
                .programId(1L)
                .durationYears(3)
                .build();
        ProgramYear studyYear = ProgramYear.builder()
                .programId(1L)
                .yearName("SY")
                .yearNumber(2)
                .status(ProgramYear.Status.ACTIVE)
                .build();

        when(programs.findById(1L)).thenReturn(Optional.of(stream));
        when(programYears.findByProgramIdAndYearNumber(1L, 2))
                .thenReturn(Optional.empty());
        when(programYears.save(any(ProgramYear.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProgramYear saved = new ProgramYearServiceImpl(
                programYears,
                programs
        ).saveProgramYear(studyYear);

        assertEquals(2, saved.getYearNumber());
        assertEquals("SY", saved.getYearName());
        verify(programYears).save(studyYear);
    }

    @Test
    void createsThirdStudyYearForThreeYearStream() {
        ProgramYearRepository programYears =
                mock(ProgramYearRepository.class);
        ProgramRepository programs = mock(ProgramRepository.class);
        ProgramYear thirdYear = ProgramYear.builder()
                .programId(1L)
                .yearName("TY")
                .yearNumber(3)
                .status(ProgramYear.Status.ACTIVE)
                .build();

        when(programs.findById(1L)).thenReturn(Optional.of(
                Program.builder().programId(1L).durationYears(3).build()));
        when(programYears.findByProgramIdAndYearNumber(1L, 3))
                .thenReturn(Optional.empty());
        when(programYears.save(any(ProgramYear.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProgramYear saved = new ProgramYearServiceImpl(
                programYears,
                programs
        ).saveProgramYear(thirdYear);

        assertEquals(3, saved.getYearNumber());
        assertEquals("TY", saved.getYearName());
        verify(programYears).save(thirdYear);
    }

    @Test
    void reportsDuplicateStudyYearNumberInsteadOfDatabaseError() {
        ProgramYearRepository programYears =
                mock(ProgramYearRepository.class);
        ProgramRepository programs = mock(ProgramRepository.class);
        ProgramYear existing = ProgramYear.builder()
                .programYearId(10L)
                .programId(1L)
                .yearName("SY")
                .yearNumber(2)
                .status(ProgramYear.Status.ACTIVE)
                .build();
        ProgramYear duplicate = ProgramYear.builder()
                .programId(1L)
                .yearName("Second Year")
                .yearNumber(2)
                .status(ProgramYear.Status.ACTIVE)
                .build();

        when(programs.findById(1L)).thenReturn(Optional.of(
                Program.builder().programId(1L).durationYears(3).build()));
        when(programYears.findByProgramIdAndYearNumber(1L, 2))
                .thenReturn(Optional.of(existing));

        BadRequestException error = assertThrows(
                BadRequestException.class,
                () -> new ProgramYearServiceImpl(
                        programYears,
                        programs
                ).saveProgramYear(duplicate)
        );

        assertEquals(
                "Study year number 2 already exists for this stream",
                error.getMessage()
        );
        verify(programYears, never()).save(any(ProgramYear.class));
    }

    @Test
    void rejectsStudyYearNameAndNumberMismatch() {
        ProgramYearRepository programYears =
                mock(ProgramYearRepository.class);
        ProgramRepository programs = mock(ProgramRepository.class);
        when(programs.findById(1L)).thenReturn(Optional.of(
                Program.builder().programId(1L).durationYears(3).build()));
        ProgramYear invalid = ProgramYear.builder()
                .programId(1L)
                .yearName("SY")
                .yearNumber(1)
                .status(ProgramYear.Status.ACTIVE)
                .build();

        BadRequestException error = assertThrows(
                BadRequestException.class,
                () -> new ProgramYearServiceImpl(
                        programYears,
                        programs
                ).saveProgramYear(invalid)
        );

        assertEquals("SY must use study year number 2", error.getMessage());
        verify(programYears, never()).save(any(ProgramYear.class));
    }
}
