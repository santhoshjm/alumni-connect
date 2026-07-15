package com.alumniconnect.exception;

/**
 * Thrown when a duplicate record is detected.
 * Example: Email already registered, or student already sent request to same alumni.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

}
