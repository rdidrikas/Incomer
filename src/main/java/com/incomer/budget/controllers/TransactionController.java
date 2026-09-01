package com.incomer.budget.controllers;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.services.transaction.ImportService;
import com.incomer.budget.services.transaction.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<TransactionResponseDto> addTransaction(@Valid @RequestBody TransactionResponseDto dto) {
        TransactionResponseDto savedTransaction = transactionService.addTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTransaction);
    }

    @GetMapping("/getTransactions")
    public @ResponseBody List<TransactionResponseDto> getTransactions(@RequestParam Long accountId) {
        return transactionService.getAllTransactionsByAccountId(accountId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTransaction(@PathVariable Long id, @RequestParam String dbType) {
        transactionService.deleteTransaction(id, dbType);
        return ResponseEntity.ok("Transaction deleted successfully");
    }

    @PostMapping("/uploadCsv")
    public ResponseEntity<?> handleCsvUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }

        try {
            transactionService.processCsv(file, userId, false);
            return ResponseEntity.ok(Map.of("message", "File processed successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error parsing CSV file: " + e.getMessage()));
        }
    }

    @PostMapping("/previewCsv")
    public ResponseEntity<?> previewCsvUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Long userId) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }

        try {
            List<CsvTransactionDto> transactions = transactionService.processCsv(file, userId, true);
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error parsing CSV file: " + e.getMessage()));
        }
    }

}
