package com.alumniconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String role; // ADMIN, ALUMNI, STUDENT
    private Long id;
    private String name;
    private String email;
    private String extra; // company for alumni, year for student
    private String department;
    private String status; // verification status for alumni
}
