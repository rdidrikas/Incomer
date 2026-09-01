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

    @Override
    public void createRuleIfNotExist(Long userId, String rawKeyword, String assignedCategory, String type) {
        String cleanKeyword = rawKeyword.trim();

        boolean exists = ruleRepository.existsByUserIdAndKeywordIgnoreCase(userId, cleanKeyword);
        if (!exists) {
            CategoryRule rule = new CategoryRule();
            rule.setUserId(userId);
            rule.setKeyword(cleanKeyword.toUpperCase());
            rule.setCategory(assignedCategory);
            rule.setType(type);

            ruleRepository.save(rule);
        }
    }
}
