package com.rihlavolt.userservice.exception;

public class AuthServiceIntegrationException extends RuntimeException {
    public AuthServiceIntegrationException(String message) {
        super(message);
    }

    public AuthServiceIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
