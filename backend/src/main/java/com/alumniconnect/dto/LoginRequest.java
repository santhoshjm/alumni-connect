package com.alumniconnect.dto;

import lombok.Data;

/**
 * DTO for Login requests (both Student and Alumni).
 * Only email and password needed for login.
 */
@Data
public class LoginRequest {

    private String email;
    private String password;

}
