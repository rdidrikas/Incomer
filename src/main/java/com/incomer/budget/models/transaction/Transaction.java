package com.incomer.budget.models.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Transaction<T> {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Account ID is required.")
    protected Long userId;

    @Min(value = 0, message = "Amount must be non-negative.")
    protected BigDecimal amount;

    @NotNull(message = "Transaction date is required.")
    @PastOrPresent(message = "Transaction date cannot be in the future.")
    protected LocalDate date;

    @NotNull(message = "Category is required.")
    @Enumerated(EnumType.STRING)
    protected T category;

    @Column(length = 1000)
    protected String description;

    public Transaction(Long userId, BigDecimal amount, LocalDate date, T category, String description) {
        this.userId = userId;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
    }

    protected Transaction(){}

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

    public T getCategory() {
        return category;
    }

    public void setCategory(T category) {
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
