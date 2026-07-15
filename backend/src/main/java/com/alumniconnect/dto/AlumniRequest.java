package com.alumniconnect.dto;

import lombok.Data;

/**
 * DTO for Alumni Registration and Update requests.
 */
@Data
public class AlumniRequest {
    private String name;
    private String email;
    private String password;
    private String department;
    private String batch;
    private String company;
    private String designation;
    private String experience;
    private String phone;
    private String avatar;
    private String linkedin;
    private String achievements;
    private String skills;
    private String about;
}
