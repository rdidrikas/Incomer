package com.incomer.budget.services.category;

import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.CategoryRuleDto;

import java.util.List;

public interface CategorizationService {

    void saveRuleBatch(Long userId, List<CategoryRuleDto> dtos);
    void createOrUpdateRule(Long userId, String rawKeyword, String assignedCategory, String type);
    List<CategoryRule> getAllRules(Long userId);

}
