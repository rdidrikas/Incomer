package com.incomer.budget.models;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Entity
public class AccountModel {
    
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User ID is required.")
    private Long userId;

    @NotNull(message = "Account name is required.")
    private String accountName;
    
    @NotNull(message = "Balance is required.")
    private BigDecimal balance;

    public AccountModel(Long userId,String accountName, BigDecimal balance) {
        this.userId = userId;
        this.accountName = accountName;
        this.balance = balance;
    }

    protected AccountModel() {}

    public Long getId() {
        return id;
    }
    
    public String getAccountName() {
        return accountName;
    }
    
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

}
