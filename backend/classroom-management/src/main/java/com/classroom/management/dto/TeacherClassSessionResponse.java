package com.classroom.management.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.classroom.management.entity.ClassSession;

public record TeacherClassSessionResponse(
        Long sessionId,
        Long scheduleId,
        LocalDate sessionDate,
        LocalTime startTime,
        LocalTime endTime,
        Long classroomId,
        String roomNo,
        String buildingName,
        Integer floorNo,
        String courseCode,
        String courseName,
        String streamName,
        String studyYearName,
        ClassSession.Status status) {
}
