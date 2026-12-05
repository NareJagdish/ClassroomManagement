package com.classroom.management.service;

import com.classroom.management.entity.Classroom;
import com.classroom.management.repository.ClassroomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomRepository classroomRepository;

    public ClassroomServiceImpl(ClassroomRepository classroomRepository) {
        this.classroomRepository = classroomRepository;
    }

    @Override
    public List<Classroom> getAllClassrooms() {
        return classroomRepository.findAll();
    }

    @Override
    public Optional<Classroom> getClassroomById(Long classroomId) {
        return classroomRepository.findById(classroomId);
    }

    @Override
    public Optional<Classroom> getClassroomByRoomNo(String roomNo) {
        return classroomRepository.findByRoomNo(roomNo);
    }

    @Override
    public Classroom saveClassroom(Classroom classroom) {
        return classroomRepository.save(classroom);
    }

    @Override
    public void deleteClassroom(Long classroomId) {
        classroomRepository.deleteById(classroomId);
    }
}