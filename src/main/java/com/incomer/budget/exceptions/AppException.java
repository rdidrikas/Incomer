package com.incomer.budget.exceptions;

import org.springframework.http.HttpStatus;

public class AppException extends RuntimeException {
    private final HttpStatus status;
    private final int errorCode;

    public AppException(String message, HttpStatus status, int errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() { return status; }
    public int getErrorCode() { return errorCode; }
}