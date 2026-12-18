package com.incomer.budget.repositories.transactions;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incomer.budget.models.transaction.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserIdOrderByDateDescIdAsc(Long userId);
    Optional<Transaction> findByIdAndUserId(Long id, Long userId);
}
