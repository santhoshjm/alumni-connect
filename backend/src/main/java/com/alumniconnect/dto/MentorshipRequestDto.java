package com.alumniconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Mentorship Request creation.
 * Student provides their ID and the alumni's ID to send a request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MentorshipRequestDto {

    // ID of the student sending the request
    private Long studentId;

    // ID of the alumni receiving the request
    private Long alumniId;

}
