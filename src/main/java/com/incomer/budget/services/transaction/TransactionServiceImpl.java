package com.incomer.budget.services.transaction;

import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.repositories.transactions.ExpenseRepository;
import com.incomer.budget.repositories.transactions.IncomeRepository;

import org.springframework.stereotype.Service;

import com.incomer.budget.enums.ExpenseCategories;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;

    public TransactionServiceImpl(IncomeRepository incomeRepository, ExpenseRepository expenseRepository) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
    }

    @Override
    public void changeIncomeCategory(Long transactionId, IncomeCategories newCategory) {
       
        if(transactionId == null) throw new IllegalArgumentException("Transaction ID is null");
        if(newCategory == null) throw new IllegalArgumentException("New category is null");

        var income = incomeRepository.findById(transactionId)
            .orElseThrow(() -> new IllegalArgumentException("Income transaction not found with ID: " + transactionId));
        income.setCategory(newCategory);
        incomeRepository.save(income);
    }

    @Override
    public void changeExpenseCategory(Long transactionId, ExpenseCategories newCategory) {

        if(transactionId == null) throw new IllegalArgumentException("Transaction ID is null");
        if(newCategory == null) throw new IllegalArgumentException("New category is null");

        var expense = expenseRepository.findById(transactionId)
            .orElseThrow(() -> new IllegalArgumentException("Expense transaction not found with ID: " + transactionId));
        expense.setCategory(newCategory);
        expenseRepository.save(expense);
    }
}
