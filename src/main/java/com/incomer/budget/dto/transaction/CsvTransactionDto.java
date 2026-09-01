package com.incomer.budget.dto.transaction;

public record CsvTransactionDto(
        TransactionResponseDto trDto,
        boolean isUncategorized,
        String rawKeyword
) {
}
