package com.alumniconnect.dto;

import lombok.Data;

/**
 * DTO for Student Registration and Profile updates.
 */
@Data
public class StudentRequest {
    private String name;
    private String email;
    private String password;
    private String department;
    private String year;
    private String phone;
    private String avatar;
    private String skills;
    private String about;
}
