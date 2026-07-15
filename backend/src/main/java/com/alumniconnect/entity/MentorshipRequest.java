package com.alumniconnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * MentorshipRequest Entity - links a Student to an Alumni.
 * JPA will automatically create the 'mentorship_requests' table in MySQL.
 *
 * Relationships:
 *   - ManyToOne with Student (many requests can belong to one student)
 *   - ManyToOne with Alumni  (many requests can be sent to one alumni)
 */
@Entity
@Table(name = "mentorship_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MentorshipRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The student who sent this request
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    // The alumni who received this request
    @ManyToOne
    @JoinColumn(name = "alumni_id", nullable = false)
    private Alumni alumni;

    // Current status of the request (PENDING, ACCEPTED, REJECTED, CANCELLED)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    // Date when the student sent the request
    private LocalDate requestDate;

    // Date when the alumni responded (accepted or rejected)
    private LocalDate responseDate;

}
