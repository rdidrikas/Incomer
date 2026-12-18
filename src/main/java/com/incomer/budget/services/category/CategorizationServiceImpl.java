package com.incomer.budget.services.category;

import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.CategoryRuleDto;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Slf4j
@Service
public class CategorizationServiceImpl implements CategorizationService {

    private final CategoryRuleRepository ruleRepository;

    public CategorizationServiceImpl(CategoryRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
    }

    @Override
    public void createOrUpdateRule(Long userId, String rawKeyword, String assignedCategory, String type) {
        TransactionType transactionType = TransactionType.parse(type);
        String category = transactionType.parseCategory(assignedCategory);
        String cleanKeyword = rawKeyword.trim().toUpperCase(Locale.ROOT);

        // Compared again here because the database may treat S and Š as the same letter
        List<CategoryRule> existingRules = ruleRepository.findByUserIdAndKeywordIgnoreCase(userId, cleanKeyword).stream()
                .filter(rule -> rule.getKeyword().equalsIgnoreCase(cleanKeyword))
                .filter(rule -> rule.getType() == transactionType)
                .toList();

        if (existingRules.isEmpty()) {
            ruleRepository.save(new CategoryRule(userId, cleanKeyword, category, transactionType));
        } else {
            // Update every duplicate, so that none of them keeps the old category
            existingRules.forEach(rule -> rule.setCategory(category));
            ruleRepository.saveAll(existingRules);
        }
    }

    @Transactional
    @Override
    public void saveRuleBatch(Long userId, List<CategoryRuleDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return;
        }
        for (CategoryRuleDto dto : dtos) {
            createOrUpdateRule(userId, dto.getKeyword(), dto.getCategory(), dto.getType());
        }
    }

    @Override
    public List<CategoryRule> getAllRules(Long userId) {
        return ruleRepository.findByUserId(userId);
    }
}
