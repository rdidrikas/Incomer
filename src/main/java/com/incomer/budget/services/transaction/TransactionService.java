package com.incomer.budget.services.transaction;

import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;

public interface TransactionService {
    void changeIncomeCategory(Long transactionId, IncomeCategories newCategory);
    void changeExpenseCategory(Long transactionId, ExpenseCategories newCategory);
    List<TransactionResponseDTO>
}
