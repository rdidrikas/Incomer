package com.incomer.budget.services.transaction;

public interface ImportService {
    void parseCsv();
    void createRuleIfNotExist(Long accountId, String rawKeyword, String assignedCategory, String type);
}
