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

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public IncomeCategories getCategory() {
        return category;
    }

    public void setCategory(IncomeCategories category) {
        this.category = category;
    }
}
