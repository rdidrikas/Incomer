package com.incomer.budget.services.category;

import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategorizationServiceImpl implements CategorizationService {

    private final CategoryRuleRepository ruleRepository;

    public CategorizationServiceImpl(CategoryRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    @Override
    public String determineCategory(Long userId, String bankDescription, String defaultCategory) {
        if (bankDescription == null || bankDescription.isBlank()) return defaultCategory;

        // Fetch user rules in 1 DB query
        List<CategoryRule> rules = ruleRepository.findByUserId(userId);
        String upperDescription = bankDescription.toUpperCase();

        // Loop through rules to find a keyword substring match
        for (CategoryRule rule : rules) {
            if (upperDescription.contains(rule.getKeyword().toUpperCase())) {
                return rule.getCategory();
            }
        }

        return defaultCategory.toUpperCase();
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

    @Override
    public List<CategoryRule> getAllRules(Long userId) {
        return ruleRepository.findByUserId(userId);
    }
}
