package com.incomer.budget.models.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.incomer.budget.enums.IncomeCategories;

import jakarta.persistence.Entity;

@Entity
public class IncomeModel extends Transaction<IncomeCategories> {

    public IncomeModel(Long accountId, BigDecimal amount, LocalDate date, IncomeCategories category) {
        super(accountId, amount, date, category);
    }

    protected IncomeModel() {}
}
