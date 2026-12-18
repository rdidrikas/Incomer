package com.incomer.budget.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.incomer.budget.dto.exception.ExceptionDto;

import java.time.LocalDateTime;

@RestControllerAdvice
public class AppExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ExceptionDto> handleAppException(AppException ex) {
        return error(ex.getStatus(), ex.getMessage(), ex.getErrorCode());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDto> handleAll(Exception ex) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), 0);
    }
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<ExceptionDto> handleValidation(jakarta.validation.ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().iterator().next().getMessage();
        return error(HttpStatus.BAD_REQUEST, message, 1008);
    }

    private ResponseEntity<ExceptionDto> error(HttpStatus status, String message, int errorCode) {
        ExceptionDto body = new ExceptionDto(LocalDateTime.now(), status, message, errorCode);
        return new ResponseEntity<>(body, status);
    }
}
