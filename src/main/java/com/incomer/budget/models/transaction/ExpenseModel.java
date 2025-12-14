package com.incomer.budget.models.transaction;

import java.time.LocalDate; 
import com.incomer.budget.enums.ExpenseCategories;

import jakarta.persistence.Entity;

@Entity
public class ExpenseModel extends Transaction<ExpenseCategories> {

    public ExpenseModel(Long accountId, double amount, LocalDate date, ExpenseCategories category) {
        super(accountId, amount, date, category);
    }

    protected ExpenseModel(){}
}
