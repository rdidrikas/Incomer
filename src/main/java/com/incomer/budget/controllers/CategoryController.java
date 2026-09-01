package com.incomer.budget.controllers;

import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import org.springframework.http.ResponseEntity;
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

    private final CategoryRuleRepository ruleRepository;

    public CategoryController(CategoryRuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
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
    public ResponseEntity<?> saveRuleBatch(@RequestBody List<CategoryRule> rules) {
        ruleRepository.saveAll(rules);
        return ResponseEntity.ok(Map.of("message", "Rules updated successfully"));
    }
}