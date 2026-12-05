package com.classroom.management.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "session_release")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionRelease {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "release_id")
    private Long releaseId;

    @Column(name = "class_session_id")
    private Long classSessionId;

    @Column(name = "practical_session_id")
    private Long practicalSessionId;

    @Column(name = "released_by", nullable = false)
    private Long releasedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false, length = 40)
    private Reason reason;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "released_at", nullable = false)
    private LocalDateTime releasedAt;

    public enum Reason {
        LECTURE_PRACTICAL_CANCELLED,
        MOVED_ONLINE,
        MOVED_TO_ANOTHER_ROOM_LAB,
        OTHER
    }

    @PrePersist
    protected void onCreate() {
        releasedAt = LocalDateTime.now();
    }
}