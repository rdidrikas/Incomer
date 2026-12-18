package com.incomer.budget.models.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.incomer.budget.enums.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions") // TRANSACTION is an SQL keyword
public class Transaction {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Account ID is required.")
    private Long userId;

    @NotNull(message = "Type is required.")
    @Enumerated(EnumType.STRING)
    // Not a MySQL ENUM, because ddl-auto=update would not add new values to it
    @Column(columnDefinition = "varchar(20)")
    private TransactionType type;

    @Min(value = 0, message = "Amount must be non-negative.")
    private BigDecimal amount;

    @NotNull(message = "Transaction date is required.")
    @PastOrPresent(message = "Transaction date cannot be in the future.")
    private LocalDate date;

    @NotNull(message = "Category is required.")
    private String category; // A name from IncomeCategories or ExpenseCategories, depending on the type

    @Column(length = 1000)
    private String description;

    public Transaction(Long userId, TransactionType type, BigDecimal amount, LocalDate date, String category, String description) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
    }

    protected Transaction(){}

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
