package com.incomer.budget.repositories.account;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incomer.budget.models.AccountModel;

public interface AccountRepository extends JpaRepository<AccountModel, Long> {
    public boolean existsById(Long id);
}
