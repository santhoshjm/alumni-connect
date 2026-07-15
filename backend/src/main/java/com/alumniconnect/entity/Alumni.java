package com.alumniconnect.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Alumni Entity - represents an alumni user in the system.
 */
@Entity
@Table(name = "alumni")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alumni {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String department;

    private String batch; // year of graduation

    private String company;

    private String designation; // current role

    private String experience;

    private String phone;

    private String avatar; // path to stored profile picture

    private String linkedin;

    @Column(columnDefinition = "TEXT")
    private String achievements;

    // Admin Verification status: PENDING, APPROVED, REJECTED
    @Column(nullable = false)
    private String status = "APPROVED";

    private String skills;

    @Column(columnDefinition = "TEXT")
    private String about;
}
