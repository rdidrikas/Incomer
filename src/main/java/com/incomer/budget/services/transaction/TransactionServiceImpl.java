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

    @Override
    public TransactionResponseDto addTransaction(TransactionResponseDto transactionResponseDto) {
        TransactionType type = TransactionType.parse(transactionResponseDto.type());
        Transaction transaction = new Transaction(
                transactionResponseDto.userId(),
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
    public void deleteTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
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
                addTransaction(ct.trDto());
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
