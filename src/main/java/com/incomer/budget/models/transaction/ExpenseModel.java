package com.incomer.budget.models.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.incomer.budget.enums.ExpenseCategories;

import jakarta.persistence.Entity;

@Entity
public class ExpenseModel extends Transaction<ExpenseCategories> {

    public ExpenseModel(Long userId, BigDecimal amount, LocalDate date, ExpenseCategories category, String description) {
        super(userId, amount, date, category, description);
    }

    protected ExpenseModel(){}
}
