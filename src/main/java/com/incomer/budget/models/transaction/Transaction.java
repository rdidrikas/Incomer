package com.incomer.budget.models.transaction;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Abstract base class representing a financial transaction.
 * <p>
 * This class provides common fields and validation for all transaction types,
 * such as account ID, amount, date, and category. It is intended to be extended
 * by concrete transaction classes (e.g., IncomeTransaction, ExpenseTransaction)
 * that specify the type of category and may add additional fields or behavior.
 * </p>
 *
 * param <T> the type of the category associated with the transaction. Subclasses
 *            should specify a concrete type for T, such as an enum or class representing
 *            transaction categories.
 *
 * <h2>How to extend</h2>
 * <ul>
 *   <li>Create a subclass specifying the category type parameter.</li>
 *   <li>Add any additional fields or methods specific to the transaction type.</li>
 *   <li>Optionally, add further validation or business logic as needed.</li>
 * </ul>
 */

@MappedSuperclass
public abstract class Transaction<T> {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Account ID is required.")
    protected Long accountId;

    @Min(value = 0, message = "Amount must be non-negative.")
    protected double amount;

    @NotNull(message = "Transaction date is required.")
    @PastOrPresent(message = "Transaction date cannot be in the future.")
    protected LocalDate date;

    @NotNull(message = "Category is required.")
    protected T category;

    public Transaction(Long accountId, double amount, LocalDate date, T category) {
        this.accountId = accountId;
        this.amount = amount;
        this.date = date;
        this.category = category;
    }

    protected Transaction(){}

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

    public T getCategory() {
        return category;
    }

    public void setCategory(T category) {
        this.category = category;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
