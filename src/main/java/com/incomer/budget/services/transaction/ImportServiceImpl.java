package com.incomer.budget.services.transaction;

import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;

public class ImportServiceImpl implements ImportService {

    private final CategoryRuleRepository ruleRepository;
    private final TransactionService transactionService;

    public ImportServiceImpl(CategoryRuleRepository ruleRepository, TransactionService transactionService) {
        this.ruleRepository = ruleRepository;
        this.transactionService = transactionService;
    }
    @Override
    public void parseCsv() {

    }
}
