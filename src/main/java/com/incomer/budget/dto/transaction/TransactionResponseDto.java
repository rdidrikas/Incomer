package com.incomer.budget.dto.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponseDto(
        Long id,
        Long userId,                  // Ignored in requests: the server uses the logged-in user
        @NotBlank(message = "Type is required") String type,        // "income" or "expense"
        @NotNull(message = "Amount is required") BigDecimal amount,
        @NotBlank(message = "Category is required") String category,    // Enum converted to String (e.g. "SALARY", "GROCERIES")
        String description,           // Optional (can be null or blank)
        @NotNull(message = "Date is required") LocalDate date
) {
}
