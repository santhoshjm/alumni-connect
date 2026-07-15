package com.alumniconnect.exception;

/**
 * Thrown when login credentials are wrong.
 * Example: Email not found or password does not match.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }

}
