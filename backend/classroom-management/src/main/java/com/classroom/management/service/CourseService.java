package com.classroom.management.service;

import com.classroom.management.entity.Course;

import java.util.List;
import java.util.Optional;

public interface CourseService {

    List<Course> getAllCourses();

    Optional<Course> getCourseById(Long courseId);

    Optional<Course> getCourseByCode(String courseCode);

    Course saveCourse(Course course);

    void deleteCourse(Long courseId);
}