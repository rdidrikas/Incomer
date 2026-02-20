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
        ExceptionDto body = new ExceptionDto(
                LocalDateTime.now(),
                ex.getStatus(),
                ex.getMessage(),
                ex.getErrorCode()
        );

        return new ResponseEntity<>(body, ex.getStatus());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDto> handleAll(Exception ex) {
        ExceptionDto body = new ExceptionDto(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                0
        );

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<ExceptionDto> handleValidation(jakarta.validation.ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().iterator().next().getMessage();
        ExceptionDto body = new ExceptionDto(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST,
            message,
            1008
        );
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
}
