package com.alumniconnect.exception;

/**
 * Thrown when a requested resource (Student, Alumni, Request) is not found in the database.
 * Example: Student with ID 5 does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

}
