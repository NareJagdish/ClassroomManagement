package com.classroom.management.repository;

import com.classroom.management.entity.PracticalLab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface PracticalLabRepository extends JpaRepository<PracticalLab, Long> {

    Optional<PracticalLab> findByLabCode(String labCode);

    boolean existsByLabCode(String labCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM PracticalLab l WHERE l.labId = :labId")
    Optional<PracticalLab> findByIdForUpdate(@Param("labId") Long labId);
}