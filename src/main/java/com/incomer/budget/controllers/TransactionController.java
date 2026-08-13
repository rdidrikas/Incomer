package com.incomer.budget.controllers;

import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.services.transaction.TransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "api/transaction")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/getTransactions")
    public @ResponseBody List<TransactionResponseDto> getTransactions(@RequestParam Long accountId) {
        return transactionService.getAllTransactionsByAccountId(accountId);
    }

}
