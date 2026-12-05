package com.classroom.management.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.classroom.management.dto.TeacherClassSessionResponse;
import com.classroom.management.service.TeacherScheduleService;

@RestController
@RequestMapping("/api/teacher/daily-schedule")
public class TeacherScheduleController {

    private final TeacherScheduleService teacherScheduleService;

    public TeacherScheduleController(
            TeacherScheduleService teacherScheduleService) {
        this.teacherScheduleService = teacherScheduleService;
    }

    @GetMapping("/lectures")
    public ResponseEntity<List<TeacherClassSessionResponse>> getLectures(
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(
                teacherScheduleService.getLecturesForDate(date));
    }
}
