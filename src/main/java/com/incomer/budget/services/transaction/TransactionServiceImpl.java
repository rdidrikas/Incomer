package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.repositories.transactions.TransactionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final ImportService importService;

    public TransactionServiceImpl(TransactionRepository transactionRepository, ImportService importService) {
        this.transactionRepository = transactionRepository;
        this.importService = importService;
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

    public List<CsvTransactionDto> processCsv(MultipartFile file, Long userId, boolean autoUpdateRules) throws IOException {
        List<CsvTransactionDto> transactions = importService.parseCsv(file, userId);
        if (autoUpdateRules) {
            return transactions;
        } else {
            for (CsvTransactionDto ct : transactions) {
                addTransaction(userId, ct.trDto());
            }
            return null;
        }
    }

    private TransactionResponseDto toDto(Transaction transaction) {
        return new TransactionResponseDto(
                transaction.getId(), transaction.getUserId(), transaction.getType().lowercaseName(),
                transaction.getAmount(), transaction.getCategory(),
                transaction.getDescription(), transaction.getDate()
        );
    }
}
