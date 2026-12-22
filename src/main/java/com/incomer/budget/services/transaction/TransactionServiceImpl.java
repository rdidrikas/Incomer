package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.BankStatementRow;
import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.repositories.transactions.TransactionRepository;
import com.incomer.budget.services.category.CategorizationService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final BankStatementParser bankStatementParser;
    private final CategorizationService categorizationService;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  BankStatementParser bankStatementParser,
                                  CategorizationService categorizationService) {
        this.transactionRepository = transactionRepository;
        this.bankStatementParser = bankStatementParser;
        this.categorizationService = categorizationService;
    }

    // The userId in the DTO is ignored, so that a client cannot save transactions for another user
    @Override
    public TransactionResponseDto addTransaction(Long userId, TransactionResponseDto transactionResponseDto) {
        TransactionType type = TransactionType.parse(transactionResponseDto.type());
        Transaction transaction = new Transaction(
                userId,
                type,
                transactionResponseDto.amount(),
                transactionResponseDto.date(),
                type.parseCategory(transactionResponseDto.category()),
                transactionResponseDto.description()
        );
        return toDto(transactionRepository.save(transaction));
    }

    @Transactional
    @Override
    public void deleteTransaction(Long userId, Long transactionId) {
        // Another user's transaction gets the same 404 as a missing one, so its id is not revealed
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new AppException(
                        "Transaction with ID: " + transactionId + " not found",
                        HttpStatus.NOT_FOUND,
                        4045
                ));
        transactionRepository.delete(transaction);
    }

    @Override
    public List<TransactionResponseDto> getAllTransactionsByUserId(Long userId) {
        return transactionRepository.findByUserIdOrderByDateDescIdAsc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<CsvTransactionDto> previewCsv(MultipartFile file, Long userId) throws IOException {
        List<BankStatementRow> rows = bankStatementParser.parse(file);
        List<CategoryRule> rules = categorizationService.getAllRules(userId);
        return rows.stream()
                .map(row -> categorize(row, rules, userId))
                .toList();
    }

    @Override
    public void importCsv(MultipartFile file, Long userId) throws IOException {
        for (CsvTransactionDto transaction : previewCsv(file, userId)) {
            addTransaction(userId, transaction.trDto());
        }
    }

    private CsvTransactionDto categorize(BankStatementRow row, List<CategoryRule> rules, Long userId) {
        Optional<CategoryRule> matchingRule = categorizationService.findMatchingRule(rules, row.merchant(), row.type());
        String defaultCategory = row.type() == TransactionType.EXPENSE ? ExpenseCategories.MISCELLANEOUS.name() : IncomeCategories.OTHER.name();
        String category = matchingRule.map(CategoryRule::getCategory).orElse(defaultCategory);

        // The id is a placeholder, because the transaction is not saved yet
        TransactionResponseDto transaction = new TransactionResponseDto(
                0L, userId, row.type().lowercaseName(), row.amount(), category, row.description(), row.date());
        return new CsvTransactionDto(transaction, matchingRule.isEmpty(), row.merchant());
    }

    private TransactionResponseDto toDto(Transaction transaction) {
        return new TransactionResponseDto(
                transaction.getId(), transaction.getUserId(), transaction.getType().lowercaseName(),
                transaction.getAmount(), transaction.getCategory(),
                transaction.getDescription(), transaction.getDate()
        );
    }
}
