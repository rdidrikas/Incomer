package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.dto.transaction.TransactionResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface TransactionService {
    TransactionResponseDto addTransaction(Long userId, TransactionResponseDto transactionResponseDto);
    void deleteTransaction(Long userId, Long transactionId);
    List<TransactionResponseDto> getAllTransactionsByUserId(Long userId);
    List<CsvTransactionDto> previewCsv(MultipartFile file, Long userId) throws IOException;
    void importCsv(MultipartFile file, Long userId) throws IOException;
}
