package com.classroom.management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "practical_assignment",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_practical_assignment",
            columnNames = {
                "staff_id",
                "program_year_id",
                "course_id",
                "semester_id"
            }
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PracticalAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "practical_assignment_id")
    private Long practicalAssignmentId;

    @Column(name = "staff_id", nullable = false)
    private Long staffId;

    @Column(name = "program_year_id", nullable = false)
    private Long programYearId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(name = "semester_id", nullable = false)
    private Long semesterId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}