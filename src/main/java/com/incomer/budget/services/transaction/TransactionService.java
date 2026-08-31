package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;

import java.util.List;

public interface TransactionService {
    TransactionResponseDto addTransaction(TransactionResponseDto transactionResponseDto);
    void deleteTransaction(Long transactionId, String type);
    void changeIncomeCategory(Long transactionId, IncomeCategories newCategory);
    void changeExpenseCategory(Long transactionId, ExpenseCategories newCategory);
    List<TransactionResponseDto> getAllTransactionsByAccountId(Long accountId);
}
