package com.incomer.budget.dto.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponseDto(
        @NotNull Long id,
        @NotNull Long accountId,
        @NotBlank String type,        // "income" or "expense"
        @NotNull BigDecimal amount,
        @NotBlank String category,    // Enum converted to String (e.g. "SALARY", "GROCERIES")
        String description,           // Optional (can be null or blank)
        @NotNull LocalDate date
) {
    public LocalDate getDate() {return date;}
}