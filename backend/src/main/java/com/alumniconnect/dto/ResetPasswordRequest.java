package com.alumniconnect.dto;

import lombok.Data;

/**
 * DTO for password reset requests.
 * User must verify email and name to reset password.
 */
@Data
public class ResetPasswordRequest {

    private String email;
    private String name;
    private String newPassword;

}
