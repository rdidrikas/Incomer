package com.incomer.budget.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.incomer.budget.dto.exception.ExceptionDto;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class AppExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ExceptionDto> handleAppException(AppException ex) {
        return error(ex.getStatus(), ex.getMessage(), ex.getErrorCode());
    }

    // The exception text can hold internal details, so the client gets a fixed message
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDto> handleAll(Exception ex) {
        log.error("Unexpected error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on our side. Please try again later.", 0);
    }
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public ResponseEntity<ExceptionDto> handleValidation(jakarta.validation.ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().iterator().next().getMessage();
        return error(HttpStatus.BAD_REQUEST, message, 1008);
    }

    // Each constraint on a request body record names its field in the message
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDto> handleInvalidBody(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return error(HttpStatus.BAD_REQUEST, message, 1008);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionDto> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return error(HttpStatus.BAD_REQUEST,
                "The request body could not be read. Check that it is valid JSON and that each value has the right type.",
                4003);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ExceptionDto> handleMissingParameter(MissingServletRequestParameterException ex) {
        return error(HttpStatus.BAD_REQUEST, "Required parameter '" + ex.getParameterName() + "' is missing", 4004);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ExceptionDto> handleMissingFile(MissingServletRequestPartException ex) {
        return error(HttpStatus.BAD_REQUEST, "Required file '" + ex.getRequestPartName() + "' is missing", 4004);
    }

    // The value is left out, because it is whatever the client sent
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ExceptionDto> handleWrongParameterType(MethodArgumentTypeMismatchException ex) {
        return error(HttpStatus.BAD_REQUEST, "Parameter '" + ex.getName() + "' has an invalid value", 4004);
    }

    private ResponseEntity<ExceptionDto> error(HttpStatus status, String message, int errorCode) {
        ExceptionDto body = new ExceptionDto(LocalDateTime.now(), status, message, errorCode);
        return new ResponseEntity<>(body, status);
    }
}
