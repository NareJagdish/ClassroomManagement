package com.classroom.management.controller;

import com.classroom.management.entity.Course;
import com.classroom.management.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(
                courseService.getAllCourses()
        );
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<Course> getCourseById(
            @PathVariable Long courseId) {

        return courseService
                .getCourseById(courseId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(
            @RequestBody Course course) {

        Course savedCourse =
                courseService.saveCourse(course);

        return ResponseEntity.ok(savedCourse);
    }

    @PutMapping("/{courseId}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long courseId,
            @RequestBody Course course) {

        return courseService
                .getCourseById(courseId)
                .map(existingCourse -> {

                    existingCourse.setCourseCode(
                            course.getCourseCode()
                    );

                    existingCourse.setCourseName(
                            course.getCourseName()
                    );

                    existingCourse.setCourseType(
                            course.getCourseType()
                    );

                    existingCourse.setCredits(
                            course.getCredits()
                    );

                    existingCourse.setStatus(
                            course.getStatus()
                    );

                    return ResponseEntity.ok(
                            courseService.saveCourse(
                                    existingCourse
                            )
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable Long courseId) {

        if (courseService
                .getCourseById(courseId)
                .isEmpty()) {

            return ResponseEntity.notFound().build();
        }

        courseService.deleteCourse(courseId);

        return ResponseEntity.noContent().build();
    }
}