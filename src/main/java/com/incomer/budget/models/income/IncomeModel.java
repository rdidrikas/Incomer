package com.incomer.budget.models.income;

import java.time.LocalDate;

import com.incomer.budget.enums.IncomeCategories;

public class IncomeModel {
    private double amount;
    private LocalDate date;
    private IncomeCategories category;

    public IncomeModel(double amount, LocalDate date, IncomeCategories category) {
        this.amount = amount;
        this.date = date;
        this.category = category;
    }
}
