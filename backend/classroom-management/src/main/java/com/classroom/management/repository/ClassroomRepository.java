package com.classroom.management.repository;

import com.classroom.management.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    Optional<Classroom> findByRoomNo(String roomNo);

    boolean existsByRoomNo(String roomNo);
}