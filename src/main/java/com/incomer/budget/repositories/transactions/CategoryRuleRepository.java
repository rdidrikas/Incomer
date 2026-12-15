package com.incomer.budget.repositories.transactions;

import com.incomer.budget.models.CategoryRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRuleRepository extends JpaRepository<CategoryRule, Long> {
    // 1. Fetch all rules belonging to a specific user/account
    List<CategoryRule> findByUserId(Long userId);

    // 2. Find rules by keyword for a specific user. MySQL also returns keywords that differ only in accents (S and Š)
    List<CategoryRule> findByUserIdAndKeywordIgnoreCase(Long userId, String keyword);
}
