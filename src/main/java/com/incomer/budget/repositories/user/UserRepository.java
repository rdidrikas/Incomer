package com.incomer.budget.repositories.user;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import com.incomer.budget.models.User;

public interface UserRepository extends CrudRepository<User, Long>{
    public Optional<User> findByEmail(String email);
}
