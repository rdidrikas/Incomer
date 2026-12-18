package com.incomer.budget.controllers;

import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.CategoryRuleDto;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import com.incomer.budget.services.category.CategorizationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategorizationService categorizationService;

    public CategoryController(CategorizationService categorizationService) {
        this.categorizationService = categorizationService;
    }
    @GetMapping("/income")
    public List<IncomeCategories> getIncomeCategories() {
        return Arrays.asList(IncomeCategories.values());
    }

    @GetMapping("/expense")
    public List<ExpenseCategories> getExpenseCategories() {
        return Arrays.asList(ExpenseCategories.values());
    }

    @PostMapping("/rules/batch")
    public ResponseEntity<?> saveRuleBatch(@AuthenticationPrincipal Long userId, @RequestBody List<CategoryRuleDto> rules) {
        categorizationService.saveRuleBatch(userId, rules);
        return ResponseEntity.ok(Map.of("message", "Rules updated successfully"));
    }
}