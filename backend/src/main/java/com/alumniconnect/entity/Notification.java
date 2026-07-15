package com.alumniconnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String userRole; // STUDENT, ALUMNI, ADMIN

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    private String type; // FOLLOW_REQUEST, FOLLOW_ACCEPT, NEW_POST, NEW_JOB, EVENT, ANNOUNCEMENT

    private boolean isRead = false;

    private LocalDateTime createdAt = LocalDateTime.now();
}
