package com.classroom.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.classroom.management.dto.TeacherClassSessionResponse;
import com.classroom.management.entity.ClassSession;
import com.classroom.management.entity.Classroom;
import com.classroom.management.entity.Course;
import com.classroom.management.entity.Program;
import com.classroom.management.entity.ProgramYear;
import com.classroom.management.entity.Staff;
import com.classroom.management.entity.TeachingAssignment;
import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.repository.ClassroomRepository;
import com.classroom.management.repository.CourseRepository;
import com.classroom.management.repository.ProgramRepository;
import com.classroom.management.repository.ProgramYearRepository;
import com.classroom.management.repository.TeachingAssignmentRepository;
import com.classroom.management.repository.WeeklyScheduleRepository;

class TeacherScheduleServiceTest {

    @Test
    void dailyLecturesIncludeReleasedSessionsAndClassroomAndSubjectDetails() {
        LocalDate date = LocalDate.of(2027, 7, 19);
        CurrentStaffService currentStaff = mock(CurrentStaffService.class);
        ClassSessionService classSessions = mock(ClassSessionService.class);
        WeeklyScheduleRepository schedules =
                mock(WeeklyScheduleRepository.class);
        TeachingAssignmentRepository assignments =
                mock(TeachingAssignmentRepository.class);
        CourseRepository courses = mock(CourseRepository.class);
        ProgramYearRepository studyYears =
                mock(ProgramYearRepository.class);
        ProgramRepository streams = mock(ProgramRepository.class);
        ClassroomRepository classrooms = mock(ClassroomRepository.class);
        List<ClassSession> dailySessions = new ArrayList<>();

        when(currentStaff.requireActiveStaff()).thenReturn(
                Staff.builder()
                        .staffId(1L)
                        .role(Staff.Role.TEACHING)
                        .status(Staff.Status.ACTIVE)
                        .build());
        when(classSessions.getClassSessionsByDate(date))
                .thenReturn(dailySessions);
        when(courses.findById(20L)).thenReturn(Optional.of(
                Course.builder()
                        .courseId(20L)
                        .courseCode("CS101")
                        .courseName("Programming")
                        .build()));
        when(studyYears.findById(30L)).thenReturn(Optional.of(
                ProgramYear.builder()
                        .programYearId(30L)
                        .programId(40L)
                        .yearName("FY")
                        .build()));
        when(streams.findById(40L)).thenReturn(Optional.of(
                Program.builder()
                        .programId(40L)
                        .programName("BSC")
                        .build()));
        when(classrooms.findById(50L)).thenReturn(Optional.of(
                Classroom.builder()
                        .classroomId(50L)
                        .roomNo("A-101")
                        .buildingName("Main Block")
                        .floorNo(1)
                        .build()));

        for (long index = 1; index <= 5; index++) {
            long scheduleId = 100L + index;
            long assignmentId = 200L + index;
            dailySessions.add(ClassSession.builder()
                    .sessionId(index)
                    .scheduleId(scheduleId)
                    .sessionDate(date)
                    .startTime(LocalTime.of(9, 0).plusHours(index - 1))
                    .endTime(LocalTime.of(10, 0).plusHours(index - 1))
                    .classroomId(50L)
                    .status(index <= 2
                            ? ClassSession.Status.RELEASED
                            : ClassSession.Status.SCHEDULED)
                    .build());
            when(schedules.findById(scheduleId)).thenReturn(Optional.of(
                    WeeklySchedule.builder()
                            .scheduleId(scheduleId)
                            .assignmentId(assignmentId)
                            .build()));
            when(assignments.findById(assignmentId)).thenReturn(Optional.of(
                    TeachingAssignment.builder()
                            .assignmentId(assignmentId)
                            .courseId(20L)
                            .programYearId(30L)
                            .build()));
        }

        TeacherScheduleService service = new TeacherScheduleService(
                currentStaff,
                classSessions,
                schedules,
                assignments,
                courses,
                studyYears,
                streams,
                classrooms
        );

        List<TeacherClassSessionResponse> result =
                service.getLecturesForDate(date);

        assertEquals(5, result.size());
        assertEquals(2, result.stream()
                .filter(session ->
                        session.status() == ClassSession.Status.RELEASED)
                .count());
        assertEquals("A-101", result.get(0).roomNo());
        assertEquals("Main Block", result.get(0).buildingName());
        assertEquals(1, result.get(0).floorNo());
        assertEquals("Programming", result.get(0).courseName());
        assertEquals("BSC", result.get(0).streamName());
        assertEquals("FY", result.get(0).studyYearName());
    }
}
