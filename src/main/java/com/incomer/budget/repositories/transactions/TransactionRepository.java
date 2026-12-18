package com.incomer.budget.repositories.transactions;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incomer.budget.models.transaction.Transaction;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByDateDescIdAsc(Long userId);
}
