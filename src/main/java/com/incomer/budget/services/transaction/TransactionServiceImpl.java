package com.incomer.budget.services.transaction;

import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.repositories.transactions.ExpenseRepository;
import com.incomer.budget.repositories.transactions.IncomeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.incomer.budget.enums.ExpenseCategories;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    public TransactionServiceImpl(IncomeRepository incomeRepository, ExpenseRepository expenseRepository) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
    }

    // the nullness of category and transaction id should be checked before, not here

    @Override
    public void changeIncomeCategory(Long transactionId, IncomeCategories newCategory) {
        var income = incomeRepository.findById(transactionId)
            .orElseThrow(() -> new AppException(
                "Income transaction with ID: " + transactionId + " not found",
                HttpStatus.NOT_FOUND,
                4043
            ));
        income.setCategory(newCategory);
        incomeRepository.save(income);
    }

    @Override
    public void changeExpenseCategory(Long transactionId, ExpenseCategories newCategory) {
        var expense = expenseRepository.findById(transactionId)
            .orElseThrow(() -> new AppException(
                "Expense transaction with ID: " + transactionId + " not found",
                HttpStatus.NOT_FOUND,
                4044
            ));
        expense.setCategory(newCategory);
        expenseRepository.save(expense);
    }
}
