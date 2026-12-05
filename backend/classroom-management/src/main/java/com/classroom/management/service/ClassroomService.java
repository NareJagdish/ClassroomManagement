package com.classroom.management.service;

import com.classroom.management.entity.Classroom;

import java.util.List;
import java.util.Optional;

public interface ClassroomService {

    List<Classroom> getAllClassrooms();

    Optional<Classroom> getClassroomById(Long classroomId);

    Optional<Classroom> getClassroomByRoomNo(String roomNo);

    Classroom saveClassroom(Classroom classroom);

    void deleteClassroom(Long classroomId);
}