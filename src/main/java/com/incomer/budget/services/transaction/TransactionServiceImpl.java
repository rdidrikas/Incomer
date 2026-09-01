package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.models.transaction.ExpenseModel;
import com.incomer.budget.models.transaction.IncomeModel;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.repositories.transactions.ExpenseRepository;
import com.incomer.budget.repositories.transactions.IncomeRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.incomer.budget.enums.ExpenseCategories;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final ImportService importService;

    public TransactionServiceImpl(IncomeRepository incomeRepository, ExpenseRepository expenseRepository, ImportService importService) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
        this.importService = importService;
    }

    @Override
    public TransactionResponseDto addTransaction(TransactionResponseDto transactionResponseDto) {
        if("expense".equalsIgnoreCase(transactionResponseDto.type())) {
            ExpenseCategories category = ExpenseCategories.valueOf(transactionResponseDto.category().toUpperCase());
            ExpenseModel eModel = new ExpenseModel(
                    transactionResponseDto.accountId(),
                    transactionResponseDto.amount(),
                    transactionResponseDto.date(),
                    category,
                    transactionResponseDto.description()
            );
            ExpenseModel saved = expenseRepository.save(eModel);
            return new TransactionResponseDto(
                    saved.getId(), saved.getAccountId(), "expense",
                    saved.getAmount(), saved.getCategory().name(),
                    saved.getDescription(), saved.getDate()
            );
        } else {
            IncomeCategories category = IncomeCategories.valueOf(transactionResponseDto.category().toUpperCase());
            IncomeModel iModel = new IncomeModel(
                    transactionResponseDto.accountId(),
                    transactionResponseDto.amount(),
                    transactionResponseDto.date(),
                    category,
                    transactionResponseDto.description()
            );
            IncomeModel saved = incomeRepository.save(iModel);
            return new TransactionResponseDto(
                    saved.getId(), saved.getAccountId(), "income",
                    saved.getAmount(), saved.getCategory().name(),
                    saved.getDescription(), saved.getDate()
            );
        }
    }

    @Transactional
    @Override
    public void deleteTransaction(Long transactionId, String type) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null");
        }

        if ("income".equalsIgnoreCase(type)) {
            IncomeModel income = incomeRepository.findById(transactionId)
                    .orElseThrow(() -> new EntityNotFoundException("Income transaction not found with id: " + transactionId));
            incomeRepository.delete(income);

        } else if ("expense".equalsIgnoreCase(type)) {
            ExpenseModel expense = expenseRepository.findById(transactionId)
                    .orElseThrow(() -> new EntityNotFoundException("Expense transaction not found with id: " + transactionId));
            expenseRepository.delete(expense);

        } else {
            throw new IllegalArgumentException("Invalid transaction type: " + type);
        }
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

    public List<CsvTransactionDto> processCsv(MultipartFile file, Long userId, boolean autoUpdateRules) throws IOException {
        List<CsvTransactionDto> transactions = importService.parseCsv(file, userId);
        if (autoUpdateRules) {
            return transactions;
        } else {
            for (CsvTransactionDto ct : transactions) {
                addTransaction(ct.trDto());
            }
            return null;
        }
    }
}
