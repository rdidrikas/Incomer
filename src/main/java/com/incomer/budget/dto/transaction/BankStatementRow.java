package com.incomer.budget.dto.transaction;

import com.incomer.budget.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BankStatementRow(
        LocalDate date,
        BigDecimal amount,
        TransactionType type,
        String merchant,              // The text that category rules are matched against
        String description
) {
}
