package com.incomer.budget.services.account;

import com.incomer.budget.models.AccountModel;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.enums.ExpenseCategories;

public interface AccountService {
    double getAccountBalance(Long accountId);
    void deleteAccount(Long accountId);
    void saveAccount(AccountModel account);
    void updateAccountIncome(Transaction<IncomeCategories> transaction);
    void updateAccountExpense(Transaction<ExpenseCategories> transaction);
}
