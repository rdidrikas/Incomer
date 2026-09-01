package com.incomer.budget.services.category;

import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.CategoryRuleDto;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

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

    @Transactional
    @Override
    public void saveRuleBatch(List<CategoryRuleDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return;
        }

        List<CategoryRule> entities = dtos.stream()
                .map(dto -> {
                    String resolvedType = (dto.getType() != null && !dto.getType().isBlank())
                            ? dto.getType().toUpperCase()
                            : "EXPENSE";

                    return new CategoryRule(
                            dto.getUserId(),
                            dto.getKeyword(),
                            dto.getCategory(),
                            resolvedType
                    );
                })
                .collect(Collectors.toList());

        ruleRepository.saveAll(entities);
    }

    @Override
    public List<CategoryRule> getAllRules(Long userId) {
        return ruleRepository.findByUserId(userId);
    }
}
