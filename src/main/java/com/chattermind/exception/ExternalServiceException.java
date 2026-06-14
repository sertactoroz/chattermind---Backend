package com.chattermind.exception;

public class ExternalServiceException extends AppException {
    public ExternalServiceException(String service, String details) {
        super(502, "External service error: " + service + " - " + details);
    }
}
