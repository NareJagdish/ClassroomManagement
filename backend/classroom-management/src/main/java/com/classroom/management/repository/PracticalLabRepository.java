package com.classroom.management.repository;

import com.classroom.management.entity.PracticalLab;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PracticalLabRepository extends JpaRepository<PracticalLab, Long> {

    Optional<PracticalLab> findByLabCode(String labCode);

    boolean existsByLabCode(String labCode);
}