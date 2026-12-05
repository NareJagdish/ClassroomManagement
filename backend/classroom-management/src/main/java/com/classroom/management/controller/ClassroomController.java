package com.classroom.management.controller;

import com.classroom.management.entity.Classroom;
import com.classroom.management.service.ClassroomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classrooms")
public class ClassroomController {

    private final ClassroomService classroomService;

    public ClassroomController(ClassroomService classroomService) {
        this.classroomService = classroomService;
    }

    @GetMapping
    public ResponseEntity<List<Classroom>> getAllClassrooms() {
        return ResponseEntity.ok(
                classroomService.getAllClassrooms()
        );
    }

    @GetMapping("/{classroomId}")
    public ResponseEntity<Classroom> getClassroomById(
            @PathVariable Long classroomId) {

        return classroomService
                .getClassroomById(classroomId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Classroom> createClassroom(
            @RequestBody Classroom classroom) {

        Classroom savedClassroom =
                classroomService.saveClassroom(classroom);

        return ResponseEntity.ok(savedClassroom);
    }

    @PutMapping("/{classroomId}")
    public ResponseEntity<Classroom> updateClassroom(
            @PathVariable Long classroomId,
            @RequestBody Classroom classroom) {

        return classroomService
                .getClassroomById(classroomId)
                .map(existingClassroom -> {

                    existingClassroom.setRoomNo(
                            classroom.getRoomNo()
                    );

                    existingClassroom.setBuildingName(
                            classroom.getBuildingName()
                    );

                    existingClassroom.setFloorNo(
                            classroom.getFloorNo()
                    );

                    existingClassroom.setCapacity(
                            classroom.getCapacity()
                    );

                    existingClassroom.setStatus(
                            classroom.getStatus()
                    );

                    return ResponseEntity.ok(
                            classroomService.saveClassroom(
                                    existingClassroom
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{classroomId}")
    public ResponseEntity<Void> deleteClassroom(
            @PathVariable Long classroomId) {

        if (classroomService
                .getClassroomById(classroomId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        classroomService.deleteClassroom(classroomId);

        return ResponseEntity.noContent().build();
    }
}