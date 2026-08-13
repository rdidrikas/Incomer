package com.incomer.budget.controllers;

import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @GetMapping("/income")
    public List<IncomeCategories> getIncomeCategories() {
        return Arrays.asList(IncomeCategories.values());
    }

    @GetMapping("/expense")
    public List<ExpenseCategories> getExpenseCategories() {
        return Arrays.asList(ExpenseCategories.values());
    }
}