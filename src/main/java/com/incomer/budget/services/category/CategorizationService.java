package com.incomer.budget.services.category;

import com.incomer.budget.models.CategoryRule;

import java.util.List;

public interface CategorizationService {

    String determineCategory(Long accountId, String bankDescription, String defaultCategory);
    void createRuleIfNotExist(Long userId, String rawKeyword, String assignedCategory, String type);
    List<CategoryRule> getAllRules(Long userId);

}
