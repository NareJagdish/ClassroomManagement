package com.classroom.management.controller;

import com.classroom.management.entity.WeeklySchedule;
import com.classroom.management.entity.ClassSession;
import com.classroom.management.service.WeeklyScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weekly-schedules")
public class WeeklyScheduleController {

    private final WeeklyScheduleService weeklyScheduleService;

    public WeeklyScheduleController(
            WeeklyScheduleService weeklyScheduleService) {
        this.weeklyScheduleService = weeklyScheduleService;
    }

    @GetMapping
    public ResponseEntity<List<WeeklySchedule>> getAllWeeklySchedules() {
        return ResponseEntity.ok(
                weeklyScheduleService.getAllWeeklySchedules()
        );
    }

    @GetMapping("/{scheduleId}")
    public ResponseEntity<WeeklySchedule> getWeeklyScheduleById(
            @PathVariable Long scheduleId) {

        return weeklyScheduleService
                .getWeeklyScheduleById(scheduleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WeeklySchedule> createWeeklySchedule(
            @RequestBody WeeklySchedule weeklySchedule) {

        WeeklySchedule savedSchedule =
                weeklyScheduleService
                        .saveWeeklySchedule(weeklySchedule);

        return ResponseEntity.ok(savedSchedule);
    }

    @PostMapping("/{scheduleId}/generate-sessions")
    public ResponseEntity<List<ClassSession>> generateSessions(
            @PathVariable Long scheduleId) {

        return ResponseEntity.ok(
                weeklyScheduleService.generateSessions(scheduleId));
    }

    @PutMapping("/{scheduleId}")
    public ResponseEntity<WeeklySchedule> updateWeeklySchedule(
            @PathVariable Long scheduleId,
            @RequestBody WeeklySchedule weeklySchedule) {

        return weeklyScheduleService
                .getWeeklyScheduleById(scheduleId)
                .map(existingSchedule -> {

                    existingSchedule.setAssignmentId(
                            weeklySchedule.getAssignmentId()
                    );

                    existingSchedule.setDayOfWeek(
                            weeklySchedule.getDayOfWeek()
                    );

                    existingSchedule.setStartTime(
                            weeklySchedule.getStartTime()
                    );

                    existingSchedule.setEndTime(
                            weeklySchedule.getEndTime()
                    );

                    existingSchedule.setClassroomId(
                            weeklySchedule.getClassroomId()
                    );

                    return ResponseEntity.ok(
                            weeklyScheduleService
                                    .saveWeeklySchedule(
                                            existingSchedule
                                    )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{scheduleId}")
    public ResponseEntity<Void> deleteWeeklySchedule(
            @PathVariable Long scheduleId) {

        if (weeklyScheduleService
                .getWeeklyScheduleById(scheduleId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        weeklyScheduleService
                .deleteWeeklySchedule(scheduleId);

        return ResponseEntity.noContent().build();
    }
}