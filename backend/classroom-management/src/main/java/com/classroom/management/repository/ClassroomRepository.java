package com.classroom.management.repository;

import com.classroom.management.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {

    Optional<Classroom> findByRoomNo(String roomNo);

    boolean existsByRoomNo(String roomNo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Classroom c WHERE c.classroomId = :classroomId")
    Optional<Classroom> findByIdForUpdate(
            @Param("classroomId") Long classroomId);
}