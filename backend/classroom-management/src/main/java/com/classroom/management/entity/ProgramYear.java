package com.classroom.management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "program_year",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_program_year_number",
            columnNames = {"program_id", "year_number"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgramYear {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "program_year_id")
    private Long programYearId;

    @Column(name = "program_id", nullable = false)
    private Long programId;

    @Column(name = "year_name", nullable = false, length = 20)
    private String yearName;

    @Column(name = "year_number", nullable = false)
    private Integer yearNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum Status {
        ACTIVE,
        NON_ACTIVE
    }
}