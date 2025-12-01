package com.incomer.budget.repositories.user;

import java.util.Optional;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Repository;

import com.incomer.budget.models.User;

@Scope("singleton")
@Repository
public class UserRepositoryImpl{
    public Optional<User> findByEmail(String email) {
        // Implementation here
        return null;
    }

}
