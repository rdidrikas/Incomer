package com.incomer.budget.repositories.account;

import org.springframework.data.repository.CrudRepository;
import com.incomer.budget.models.AccountModel;

public interface AccountRepository extends CrudRepository<AccountModel, Long> {
    
}
