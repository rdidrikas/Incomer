package com.incomer.budget.services.account;

import com.incomer.budget.models.AccountModel;
import com.incomer.budget.repositories.account.AccountRepository;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.exceptions.AppException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.incomer.budget.enums.ExpenseCategories;

import java.math.BigDecimal;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public BigDecimal getAccountBalance(Long accountId) {
        AccountModel account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AppException(
                    "Account with ID: " + accountId + " not found",
                    HttpStatus.NOT_FOUND,
                    4042
                ));
        return account.getBalance();
    }

    @Override
    public void deleteAccount(Long accountId) {
        if(!accountRepository.existsById(accountId)) {
            throw new AppException(
                    "Account with ID: " + accountId + " not found",
                    HttpStatus.NOT_FOUND,
                    4042
                );
        }
        accountRepository.deleteById(accountId);
    }

    @Override
    public void saveAccount(AccountModel account) {
        // dont know what to validate for now
        // TODO
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updateAccountIncome(Transaction<IncomeCategories> transaction) {
        AccountModel account = accountRepository.findById(transaction.getAccountId())
                .orElseThrow(() -> new AppException(
                    "Account with ID: " + transaction.getAccountId() + " not found",
                    HttpStatus.NOT_FOUND,
                    4042
                ));
        account.setBalance(account.getBalance().add(transaction.getAmount()));
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updateAccountExpense(Transaction<ExpenseCategories> transaction) {
        AccountModel account = accountRepository.findById(transaction.getAccountId())
            .orElseThrow(() -> new AppException(
                "Account with ID: " + transaction.getAccountId() + " not found",
                HttpStatus.NOT_FOUND,
                4042
            ));
        account.setBalance(account.getBalance().subtract(transaction.getAmount()));
        accountRepository.save(account);
    }
}
