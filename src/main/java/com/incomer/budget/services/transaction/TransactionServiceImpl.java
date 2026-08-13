package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.repositories.transactions.ExpenseRepository;
import com.incomer.budget.repositories.transactions.IncomeRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.incomer.budget.enums.ExpenseCategories;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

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

    @Override
    public List<TransactionResponseDto> getAllTransactionsByAccountId(Long accountId) {
        var incomes = incomeRepository.findByAccountId(accountId).stream()
                .map(i -> new TransactionResponseDto(i.getId(), accountId, "income", i.getAmount(), i.getCategory().name(), i.getDescription(), i.getDate()));

        var expenses = expenseRepository.findByAccountId(accountId).stream()
                .map(e -> new TransactionResponseDto(e.getId(), accountId, "expense", e.getAmount(), e.getCategory().name(), e.getDescription(), e.getDate()));

        return Stream.concat(incomes, expenses)
                .sorted(Comparator.comparing(TransactionResponseDto::getDate).reversed())
                .toList();
    }
}
