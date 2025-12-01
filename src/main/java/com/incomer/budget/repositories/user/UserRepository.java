package com.incomer.budget.repositories.user;

import org.springframework.data.repository.CrudRepository;
import com.incomer.budget.models.User;

public interface UserRepository extends CrudRepository<User, Long>{
    public User findByEmail(String email);
}
