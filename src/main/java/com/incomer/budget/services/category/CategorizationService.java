package com.incomer.budget.services.category;

import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.CategoryRuleDto;

import java.util.List;
import java.util.Optional;

public interface CategorizationService {

    void saveRuleBatch(Long userId, List<CategoryRuleDto> dtos);
    void createOrUpdateRule(Long userId, String rawKeyword, String assignedCategory, String type);
    List<CategoryRule> getAllRules(Long userId);
    Optional<CategoryRule> findMatchingRule(List<CategoryRule> rules, String merchant, TransactionType type);

}
