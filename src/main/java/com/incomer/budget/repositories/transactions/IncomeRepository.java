package com.incomer.budget.repositories.transactions;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incomer.budget.models.transaction.IncomeModel;
import java.util.List;

public interface IncomeRepository extends JpaRepository<IncomeModel, Long> {
    List<IncomeModel> findByAccountId(Long accountId);
}
