package com.incomer.budget.dto.exception;

import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;

public record ExceptionDto(
    LocalDateTime timestamp,
    HttpStatus status,
    String message,
    int errorCode
) {}
