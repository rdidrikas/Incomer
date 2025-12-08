package com.incomer.budget.repositories.transactions;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incomer.budget.models.transaction.ExpenseModel;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<ExpenseModel, Long> {
    List<ExpenseModel> findByAccountId(Long accountId);
}