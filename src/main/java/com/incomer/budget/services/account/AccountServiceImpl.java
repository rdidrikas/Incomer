package com.incomer.budget.services.account;

import com.incomer.budget.models.AccountModel;
import com.incomer.budget.repositories.account.AccountRepository;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.enums.ExpenseCategories;

public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public void saveAccount(AccountModel account) {
        if (account == null) {
            throw new IllegalArgumentException("Account cannot be null.");
        }
        if (account.getId() != null) {
            throw new IllegalArgumentException("Account ID must be null for new accounts.");
        }
        accountRepository.save(account);
    }

    public void updateAccountIncome(Transaction<IncomeCategories> transaction) {
        double amount = transaction.getAmount();
        Long accountId = transaction.getAccountId();

    }

    public void updateAccountExpense(Transaction<ExpenseCategories> transaction) {

    }
}
