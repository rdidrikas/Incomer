package com.incomer.budget.services.account;

import com.incomer.budget.models.AccountModel;
import com.incomer.budget.repositories.account.AccountRepository;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.enums.IncomeCategories;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.incomer.budget.enums.ExpenseCategories;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public double getAccountBalance(Long accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID cannot be null.");
        }
        AccountModel account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with ID: " + accountId));
        return account.getBalance();
    }

    @Override
    public void deleteAccount(Long accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID cannot be null.");
        }
        accountRepository.deleteById(accountId);
    }

    @Override
    public void saveAccount(AccountModel account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }
        if (account.getId() != null) {
            throw new IllegalArgumentException("Account ID must be null for new accounts.");
        }
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updateAccountIncome(Transaction<IncomeCategories> transaction) {
        if(transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }
        double amount = transaction.getAmount();
        Long accountId = transaction.getAccountId();

        if(accountId == null) {
            throw new IllegalArgumentException("Account ID in transaction cannot be null.");
        }

        AccountModel account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with ID: " + accountId));

        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updateAccountExpense(Transaction<ExpenseCategories> transaction) {
        if(transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }
        double amount = transaction.getAmount();
        Long accountId = transaction.getAccountId();
        
        if(accountId == null) {
            throw new IllegalArgumentException("Account ID in transaction cannot be null.");
        }

        AccountModel account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with ID: " + accountId));

        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);
    }
}
