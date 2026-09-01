package com.incomer.budget.repositories.transactions;

import com.incomer.budget.models.CategoryRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRuleRepository extends JpaRepository<CategoryRule, Long> {
    // 1. Fetch all rules belonging to a specific user/account
    List<CategoryRule> findByUserId(Long userId);

    // 2. Check if a rule already exists (prevents duplicate auto-rule creation)
    boolean existsByUserIdAndKeywordIgnoreCase(Long userId, String keyword);

    // 3. (Optional) Find exact rule by keyword for a specific user
    Optional<CategoryRule> findByUserIdAndKeywordIgnoreCase(Long userId, String keyword);

    // 4. (Advanced DB-level matching) Search for any rule whose keyword exists inside the raw description
    @Query("SELECT r FROM CategoryRule r WHERE r.userId = :userId AND LOWER(:description) LIKE CONCAT('%', LOWER(r.keyword), '%')")
    List<CategoryRule> findMatchingRulesForDescription(
            @Param("userId") Long userId,
            @Param("description") String description
    );
}
