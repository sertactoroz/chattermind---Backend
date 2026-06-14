package com.chattermind.exception;

public class UnauthorizedException extends AppException {
    public UnauthorizedException() {
        super(401, "Unauthorized");
    }

    public UnauthorizedException(String message) {
        super(401, message);
    }
}
