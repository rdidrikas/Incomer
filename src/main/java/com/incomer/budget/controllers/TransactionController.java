package com.incomer.budget.controllers;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.exceptions.AppException;
import com.incomer.budget.services.transaction.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/api/transaction")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/addTransaction")
    public ResponseEntity<TransactionResponseDto> addTransaction(@AuthenticationPrincipal Long userId,
                                                                 @Valid @RequestBody TransactionResponseDto dto) {
        TransactionResponseDto savedTransaction = transactionService.addTransaction(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
    }

    @GetMapping("/getTransactions")
    public @ResponseBody List<TransactionResponseDto> getTransactions(@AuthenticationPrincipal Long userId) {
        return transactionService.getAllTransactionsByUserId(userId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTransaction(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        transactionService.deleteTransaction(userId, id);
        return ResponseEntity.ok("Transaction deleted successfully");
    }

    @PostMapping("/uploadCsv")
    public ResponseEntity<?> handleCsvUpload(
            @AuthenticationPrincipal Long userId,
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }

        try {
            transactionService.processCsv(file, userId, false);
            return ResponseEntity.ok(Map.of("message", "File processed successfully"));
        } catch (IllegalArgumentException | DateTimeParseException | UncheckedIOException e) {
            throw unreadableCsv();
        }
    }

    @PostMapping("/previewCsv")
    public ResponseEntity<?> previewCsvUpload(
            @AuthenticationPrincipal Long userId,
            @RequestParam("file") MultipartFile file) throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }

        try {
            List<CsvTransactionDto> transactions = transactionService.processCsv(file, userId, true);
            return ResponseEntity.ok(transactions);
        } catch (IllegalArgumentException | DateTimeParseException | UncheckedIOException e) {
            throw unreadableCsv();
        }
    }

    // What Commons CSV and the date and number parsers throw for a file in another format.
    // Their messages quote cells from the file, so they are not passed on.
    private AppException unreadableCsv() {
        return new AppException(
                "Could not read the CSV file. Upload a SEB bank statement export without changes.",
                HttpStatus.BAD_REQUEST,
                4005
        );
    }

}
