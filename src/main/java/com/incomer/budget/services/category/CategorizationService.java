package com.incomer.budget.services.category;

public interface CategorizationService {

    String determineCategory(Long accountId, String bankDescription, String defaultCategory);
    void createRuleIfNotExist(Long userId, String rawKeyword, String assignedCategory, String type);

}
